package Evercare_CafeteriaApp.Controller;

import Evercare_CafeteriaApp.Config.PaystackConfig;
import Evercare_CafeteriaApp.DTO.PaymentDtoPackage.PaystackDTO;
import Evercare_CafeteriaApp.Model.Customer;
import Evercare_CafeteriaApp.Model.PaymentTransaction;
import Evercare_CafeteriaApp.Repository.CustomerRepoPackage.CustomerRepository;
import Evercare_CafeteriaApp.Repository.PaymentRepoPackage.PaymentTransactionRepository; // Corrected import
import Evercare_CafeteriaApp.Services.PaystackService;
import Evercare_CafeteriaApp.WebhookQueueProcessor.WebhookQueueProcessor;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest; // Corrected import for MessageDigest
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/payments")
public class PaymentController {

    private static final Logger logger = LoggerFactory.getLogger(PaymentController.class);

    @Autowired
    private PaystackService paystackService;

    @Autowired
    private PaystackConfig paystackConfig;

    @Autowired
    private WebhookQueueProcessor webhookQueueProcessor;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private PaymentTransactionRepository paymentTransactionRepository;

    // Cache for signature verification to reduce CPU overhead
    private final Cache<String, Boolean> signatureCache = Caffeine.newBuilder()
            .maximumSize(500)
            .expireAfterWrite(2, TimeUnit.MINUTES)
            .build();

    // Rate limiting for webhook endpoint (prevent abuse)
    private final Cache<String, AtomicInteger> rateLimitCache = Caffeine.newBuilder()
            .maximumSize(1000)
            .expireAfterWrite(1, TimeUnit.MINUTES)
            .build();

    private static final int MAX_WEBHOOKS_PER_MINUTE = 200; // Adjust based on your needs

    @GetMapping("/config")
    public ResponseEntity<Map<String, String>> getPaymentConfig() {
        Map<String, String> config = new HashMap<>();
        config.put("publicKey", this.paystackConfig.getPaystackPublicKey());
        return ResponseEntity.ok(config);
    }

    @PostMapping("/initialize")
    public ResponseEntity<?> initializePayment(@RequestBody PaystackDTO.PaymentRequest paymentRequest, HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("User not authenticated");
        }

        Long customerId = (Long) session.getAttribute("customerId");
        if (customerId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("User not authenticated");
        }

        try {
            PaystackDTO.InitializeTransactionResponse response = this.paystackService.initializeTransaction(paymentRequest, customerId);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Error initializing payment for customerId {}: {}", customerId, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error initializing payment: " + e.getMessage());
        }
    }

    @GetMapping("/verify/{reference}")
    public ResponseEntity<?> verifyPayment(@PathVariable String reference) {
        try {
            boolean verified = this.paystackService.verifyTransaction(reference);
            if (verified) {
                return ResponseEntity.ok("Payment verified successfully");
            }
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Payment verification failed");
        } catch (Exception e) {
            logger.error("Error verifying payment for reference {}: {}", reference, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Verification error occurred");
        }
    }

    /**
     * OPTIMIZED WEBHOOK HANDLER for high concurrency
     * Key improvements:
     * 1. Fast signature verification with caching
     * 2. Rate limiting to prevent abuse
     * 3. Quick validation before queueing
     * 4. Circuit breaker pattern for queue health
     */
    @PostMapping("/webhook")
    public ResponseEntity<String> handleWebhook(
            @RequestBody String rawBody,
            @RequestHeader(value = "X-Paystack-Signature", required = false) String paystackSignature,
            HttpServletRequest request) {

        long startTime = System.currentTimeMillis();
        String clientIp = getClientIp(request);

        try {
            // STEP 1: Quick validation checks
            if (paystackSignature == null || paystackSignature.isBlank()) {
                logger.warn("Webhook received without signature from IP: {}", clientIp);
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Signature missing");
            }

            if (rawBody == null || rawBody.trim().isEmpty()) {
                logger.warn("Webhook received with empty body from IP: {}", clientIp);
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Empty body");
            }

            // STEP 2: Rate limiting check
            if (!checkRateLimit(clientIp)) {
                logger.warn("Rate limit exceeded for IP: {}", clientIp);
                return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).body("Rate limit exceeded");
            }

            // STEP 3: Fast signature verification (with caching)
            if (!verifySignatureOptimized(rawBody, paystackSignature)) {
                logger.warn("Invalid webhook signature from IP: {} (took {}ms)",
                        clientIp, System.currentTimeMillis() - startTime);
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Invalid signature");
            }

            // STEP 4: Quick JSON validation before queueing
            if (!isValidWebhookPayload(rawBody)) {
                logger.warn("Invalid webhook JSON payload from IP: {}", clientIp);
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Invalid payload");
            }

            // STEP 5: Check queue health before accepting
            if (!isQueueHealthy()) {
                logger.error("Webhook queue is unhealthy, rejecting webhook from IP: {}", clientIp);
                return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body("Service temporarily unavailable");
            }

            // STEP 6: Enqueue for asynchronous processing
            boolean enqueued = this.webhookQueueProcessor.enqueue(rawBody);
            if (!enqueued) {
                logger.error("Failed to enqueue webhook from IP: {} - queue full", clientIp);
                return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body("Queue full, try again later");
            }

            long processingTime = System.currentTimeMillis() - startTime;
            logger.debug("Webhook accepted from IP: {} (processed in {}ms)", clientIp, processingTime);

            return ResponseEntity.ok("Webhook accepted");

        } catch (Exception e) {
            long processingTime = System.currentTimeMillis() - startTime;
            logger.error("Error processing webhook from IP: {} (took {}ms): {}",
                    clientIp, processingTime, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Processing error");
        }
    }

    // OPTIMIZED: Rate limiting to prevent webhook abuse
    private boolean checkRateLimit(String clientIp) {
        AtomicInteger count = rateLimitCache.get(clientIp, k -> new AtomicInteger(0));
        return count.incrementAndGet() <= MAX_WEBHOOKS_PER_MINUTE;
    }

    // OPTIMIZED: Fast signature verification with caching
    private boolean verifySignatureOptimized(String payload, String receivedSignature) {
        // Create cache key from payload hash (to avoid storing large payloads)
        String cacheKey = Integer.toString((payload + receivedSignature).hashCode());

        Boolean cachedResult = signatureCache.getIfPresent(cacheKey);
        if (cachedResult != null) {
            return cachedResult;
        }

        boolean isValid = verifySignature(payload, receivedSignature, this.paystackConfig.getPaystackSecretKey());
        signatureCache.put(cacheKey, isValid);
        return isValid;
    }

    // OPTIMIZED: Quick JSON validation without full parsing
    private boolean isValidWebhookPayload(String rawBody) {
        try {
            // Quick validation - check if it looks like a Paystack webhook
            return rawBody.contains("\"event\"") &&
                    rawBody.contains("\"data\"") &&
                    (rawBody.contains("charge.success") || rawBody.contains("\"reference\""));
        } catch (Exception e) {
            return false;
        }
    }

    // Circuit breaker pattern for queue health
    private boolean isQueueHealthy() {
        int queueSize = webhookQueueProcessor.getQueueSize();
        int deadLetterSize = webhookQueueProcessor.getDeadLetterQueueSize();

        // Reject if queue is too full or too many failures
        return queueSize < 800 && deadLetterSize < 100; // Adjust thresholds as needed
    }

    // Extract client IP (considering proxies)
    private String getClientIp(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
            return xForwardedFor.split(",")[0].trim();
        }

        String xRealIp = request.getHeader("X-Real-IP");
        if (xRealIp != null && !xRealIp.isEmpty()) {
            return xRealIp;
        }

        return request.getRemoteAddr();
    }

    @GetMapping("/history")
    public ResponseEntity<?> getPaymentHistory(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("User not authenticated");
        }

        Long customerId = (Long) session.getAttribute("customerId");
        if (customerId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("User not authenticated");
        }

        try {
            Optional<Customer> optionalCustomer = this.customerRepository.findById(customerId);
            if (optionalCustomer.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Customer not found");
            }

            List<PaymentTransaction> transactions = this.paymentTransactionRepository
                    .findByCustomerOrderByCreatedAtDesc(optionalCustomer.get());

            return ResponseEntity.ok(transactions);
        } catch (Exception e) {
            logger.error("Error fetching payment history for customer {}: {}", customerId, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error fetching history");
        }
    }

    @GetMapping("/callback")
    public ResponseEntity<?> handleCallback(@RequestParam String reference) {
        try {
            boolean verified = this.paystackService.verifyTransaction(reference);
            if (verified) {
                return ResponseEntity.ok("Payment successful and verified.");
            }
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Payment failed or could not be verified.");
        } catch (Exception e) {
            logger.error("Error in payment callback for reference {}: {}", reference, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Callback processing error");
        }
    }

    // ADD MONITORING ENDPOINT
    @GetMapping("/webhook/stats")
    public ResponseEntity<Map<String, Object>> getWebhookStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("queueSize", webhookQueueProcessor.getQueueSize());
        stats.put("deadLetterQueueSize", webhookQueueProcessor.getDeadLetterQueueSize());
        stats.put("processedCount", webhookQueueProcessor.getProcessedCount());
        stats.put("rejectedCount", webhookQueueProcessor.getRejectedCount());
        stats.put("queueHealthy", isQueueHealthy());
        return ResponseEntity.ok(stats);
    }

    /**
     * ORIGINAL signature verification method (optimized)
     */
    private boolean verifySignature(String payload, String receivedSignature, String secretKey) {
        try {
            Mac sha512_HMAC = Mac.getInstance("HmacSHA512");
            SecretKeySpec secretKeySpec = new SecretKeySpec(secretKey.getBytes(StandardCharsets.UTF_8), "HmacSHA512");
            sha512_HMAC.init(secretKeySpec);
            byte[] calculatedHash = sha512_HMAC.doFinal(payload.getBytes(StandardCharsets.UTF_8));
            String calculatedSignature = bytesToHex(calculatedHash);

            return MessageDigest.isEqual(
                    calculatedSignature.getBytes(StandardCharsets.UTF_8),
                    receivedSignature.getBytes(StandardCharsets.UTF_8)
            );
        } catch (Exception e) {
            logger.error("Signature verification error: {}", e.getMessage(), e);
            return false;
        }
    }

    private String bytesToHex(byte[] bytes) {
        StringBuilder hexString = new StringBuilder(2 * bytes.length);
        for (byte b : bytes) {
            String hex = Integer.toHexString(0xFF & b);
            if (hex.length() == 1) {
                hexString.append('0');
            }
            hexString.append(hex);
        }
        return hexString.toString();
    }
}