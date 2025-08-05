package Evercare_CafeteriaApp.ServiceImplementation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import Evercare_CafeteriaApp.Config.PaystackConfig;
import Evercare_CafeteriaApp.DTO.PaymentDtoPackage.PaystackDTO;
import Evercare_CafeteriaApp.Model.Customer;
import Evercare_CafeteriaApp.Model.PaymentMethod;
import Evercare_CafeteriaApp.Model.PaymentTransaction;
import Evercare_CafeteriaApp.Model.PaymentStatus; // ADD THIS IMPORT
import Evercare_CafeteriaApp.Model.Transaction;
import Evercare_CafeteriaApp.Model.TransactionStatus;
import Evercare_CafeteriaApp.Model.TransactionType;
import Evercare_CafeteriaApp.Repository.CustomerRepoPackage.CustomerRepository;
import Evercare_CafeteriaApp.Repository.PaymentRepoPackage.PaymentTransactionRepository;
import Evercare_CafeteriaApp.Services.EmailService;
import Evercare_CafeteriaApp.Services.PaystackService;
import Evercare_CafeteriaApp.Services.TransactionService;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;


import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class PaystackServiceImpl implements PaystackService {

    private static final Logger logger = (Logger) LoggerFactory.getLogger(PaystackServiceImpl.class);

    @PersistenceContext
    private EntityManager entityManager;

    @Autowired
    private RestTemplate paystackRestTemplate;

    @Autowired
    private PaystackConfig paystackConfig;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private PaymentTransactionRepository paymentTransactionRepository;

    @Autowired
    private EmailService emailService;

    @Autowired
    private TransactionService transactionService;

    private static final BigDecimal FEE_DIVISOR_BELOW_THRESHOLD = new BigDecimal("0.985");
    private static final BigDecimal FEE_DIVISOR_ABOVE_THRESHOLD = new BigDecimal("0.983");
    private static final BigDecimal THRESHOLD_AMOUNT = new BigDecimal("15000");

    @Value("${backend.callback.url:http://10.20.20.55:7098/api/payments/callback}")
    private String backendCallbackUrl;

    // Add connection timeout and read timeout for RestTemplate
    @Value("${paystack.api.timeout:10000}")
    private int paystackApiTimeout;

    // Cache for recent verifications to avoid duplicate API calls
    private final Cache<String, Boolean> verificationCache = Caffeine.newBuilder()
            .maximumSize(1000)
            .expireAfterWrite(5, TimeUnit.MINUTES)
            .build();

    @Transactional
    public PaystackDTO.InitializeTransactionResponse initializeTransaction(PaystackDTO.PaymentRequest paymentRequest, Long customerId) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new IllegalArgumentException("Customer not found"));

        String reference = "EVC_" + UUID.randomUUID().toString().substring(0, 8);
        BigDecimal originalAmount = paymentRequest.getAmount();
        BigDecimal paymentAmountWithFees = calculateAmountWithFees(originalAmount);

        PaymentTransaction paymentTransaction = new PaymentTransaction();
        paymentTransaction.setReference(reference);
        paymentTransaction.setAmount(originalAmount);
        paymentTransaction.setEmail(customer.getEmail());
        paymentTransaction.setStatus(PaymentStatus.PENDING);
        paymentTransaction.setCustomer(customer);
        paymentTransaction.setFeeAmount(paymentAmountWithFees.subtract(originalAmount));
        paymentTransaction.setTotalAmount(paymentAmountWithFees);
        paymentTransactionRepository.save(paymentTransaction);

        PaystackDTO.InitializeTransactionRequest request = new PaystackDTO.InitializeTransactionRequest();
        request.setAmount(paymentAmountWithFees.multiply(new BigDecimal("100")));
        request.setEmail(customer.getEmail());
        request.setReference(reference);
        request.setCallbackUrl(backendCallbackUrl);
        request.setCurrency("NGN");

        if (paymentRequest.getPaymentChannel() != null && !paymentRequest.getPaymentChannel().isEmpty()) {
            request.setChannels(paymentRequest.getPaymentChannel());
        }

        try {
            String url = paystackConfig.getPaystackBaseUrl() + "/transaction/initialize";
            HttpEntity<PaystackDTO.InitializeTransactionRequest> entity = new HttpEntity<>(request);

            ResponseEntity<PaystackDTO.InitializeTransactionResponse> response =
                    paystackRestTemplate.exchange(url, HttpMethod.POST, entity, PaystackDTO.InitializeTransactionResponse.class);

            return response.getBody();
        } catch (Exception e) {
            logger.error("Failed to initialize Paystack transaction for reference {}: {}", reference, e.getMessage(), e);
            throw new RuntimeException("Failed to initialize Paystack transaction: " + e.getMessage(), e);
        }
    }

    private BigDecimal calculateAmountWithFees(BigDecimal originalAmount) {
        BigDecimal divisor = originalAmount.compareTo(THRESHOLD_AMOUNT) < 0
                ? FEE_DIVISOR_BELOW_THRESHOLD : FEE_DIVISOR_ABOVE_THRESHOLD;
        return originalAmount.divide(divisor, 2, RoundingMode.HALF_UP);
    }

    @Transactional
    public boolean verifyTransaction(String reference) {
        try {
            // Check cache first to avoid duplicate API calls
            Boolean cachedResult = verificationCache.getIfPresent(reference);
            if (cachedResult != null) {
                logger.debug("Using cached verification result for reference: {}", reference);
                return cachedResult;
            }

            String url = paystackConfig.getPaystackBaseUrl() + "/transaction/verify/" + reference;

            ResponseEntity<PaystackDTO.VerifyTransactionResponse> responseEntity =
                    paystackRestTemplate.exchange(url, HttpMethod.GET, HttpEntity.EMPTY, PaystackDTO.VerifyTransactionResponse.class);

            PaystackDTO.VerifyTransactionResponse response = responseEntity.getBody();

            if (response == null || !response.isStatus()) {
                verificationCache.put(reference, false);
                return false;
            }

            String transactionStatus = response.getData().getStatus();
            if ("success".equalsIgnoreCase(transactionStatus)) {
                boolean result = updateCustomerBalanceAndTransaction(reference, response);
                verificationCache.put(reference, result);
                return result;
            }

            verificationCache.put(reference, false);
            return false;
        } catch (Exception e) {
            logger.error("Error verifying transaction for reference {}: {}", reference, e.getMessage(), e);
            return false;
        }
    }

    @Transactional
    public boolean processWebhookEvent(PaystackDTO.WebhookEventData webhookEvent) {
        if (webhookEvent == null || !"charge.success".equals(webhookEvent.getEvent())) {
            return false;
        }

        String reference = webhookEvent.getData().getReference();

        try {
            // CRITICAL OPTIMIZATION: Check if already processed BEFORE API call
            if (isTransactionAlreadyCompleted(reference)) {
                logger.info("Webhook for reference {} already processed, skipping API verification", reference);
                return true; // Already processed successfully
            }

            // Check cache first to avoid duplicate API calls
            Boolean cachedResult = verificationCache.getIfPresent(reference);
            if (Boolean.TRUE.equals(cachedResult)) {
                logger.debug("Using cached verification result for webhook reference: {}", reference);
                return true;
            }

            String url = paystackConfig.getPaystackBaseUrl() + "/transaction/verify/" + reference;

            ResponseEntity<PaystackDTO.VerifyTransactionResponse> responseEntity =
                    paystackRestTemplate.exchange(url, HttpMethod.GET, HttpEntity.EMPTY, PaystackDTO.VerifyTransactionResponse.class);

            PaystackDTO.VerifyTransactionResponse response = responseEntity.getBody();

            if (response == null || !response.isStatus() || !"success".equalsIgnoreCase(response.getData().getStatus())) {
                verificationCache.put(reference, false);
                return false;
            }

            boolean result = updateCustomerBalanceAndTransaction(reference, response);
            verificationCache.put(reference, result);
            return result;

        } catch (Exception e) {
            logger.error("Error processing webhook event for reference {}: {}", reference, e.getMessage(), e);
            return false;
        }
    }

    // OPTIMIZED METHOD: Fast check without locks
    private boolean isTransactionAlreadyCompleted(String reference) {
        try {
            // Use the optimized repository method we added
            Long count = paymentTransactionRepository.countByReferenceAndStatus(reference, PaymentStatus.COMPLETED);
            return count > 0;
        } catch (Exception e) {
            logger.error("Error checking transaction completion status for reference {}: {}", reference, e.getMessage());
            return false;
        }
    }

    @Transactional
    @Retryable(value = {OptimisticLockingFailureException.class}, maxAttempts = 3, backoff = @Backoff(delay = 100L, multiplier = 1.5))
    public boolean updateCustomerBalanceAndTransaction(String reference, PaystackDTO.VerifyTransactionResponse response) {
        try {
            // Use more efficient query with EXISTS check
            Optional<PaymentTransaction> optionalPaymentTx = paymentTransactionRepository.findByReference(reference);

            if (optionalPaymentTx.isEmpty()) {
                logger.warn("Payment transaction not found for reference: {}", reference);
                return false;
            }

            PaymentTransaction paymentTx = optionalPaymentTx.get();

            // Quick check without locking first
            if (PaymentStatus.COMPLETED.equals(paymentTx.getStatus())) {
                logger.debug("Transaction {} already completed, skipping update", reference);
                return true;
            }

            // Now acquire locks only if needed
            paymentTx = entityManager.find(PaymentTransaction.class, paymentTx.getId(), LockModeType.PESSIMISTIC_WRITE);

            // Double-check after acquiring lock
            if (PaymentStatus.COMPLETED.equals(paymentTx.getStatus())) {
                logger.debug("Transaction {} completed by another thread, skipping", reference);
                return true;
            }

            Customer customer = entityManager.find(Customer.class, paymentTx.getCustomer().getId(), LockModeType.PESSIMISTIC_WRITE);
            if (customer == null) {
                logger.error("Customer not found for payment transaction: {}", reference);
                return false;
            }

            String paymentMethodStr = Optional.ofNullable(response.getData().getPaymentMethod()).orElse("unknown");
            TransactionType paymentTransactionType = resolveTransactionType(paymentMethodStr);

            // Update payment transaction
            paymentTx.setStatus(PaymentStatus.COMPLETED);
            paymentTx.setCompletedAt(LocalDateTime.now());
            paymentTx.setTransactionType(paymentTransactionType);
            entityManager.merge(paymentTx);

            // Update customer balance
            BigDecimal originalAmount = paymentTx.getAmount();
            BigDecimal currentBalance = Optional.ofNullable(customer.getBalance()).orElse(BigDecimal.ZERO);
            customer.setBalance(currentBalance.add(originalAmount));
            entityManager.merge(customer);

            // Create transaction record
            Transaction transaction = new Transaction();
            transaction.setTransactionType(TransactionType.DEPOSIT);
            transaction.setAmount(originalAmount);
            transaction.setTransactionDate(LocalDateTime.now());
            transaction.setRefundStatus(false);
            transaction.setDescription("Fund wallet via Paystack - Ref: " + reference);
            transaction.setTransactionStatus(TransactionStatus.COMPLETED);
            transaction.setCustomer(customer);
            transaction.setBalanceUpdated(true);
            transaction.setPaymentMethod(PaymentMethod.PAYSTACK);
            transactionService.saveTransaction(transaction);

            // Force flush to ensure data consistency
            entityManager.flush();

            // Send email asynchronously to avoid blocking
            CompletableFuture.runAsync(() -> {
                try {
                    emailService.sendTransactionSuccessEmail(customer.getEmail(), reference, originalAmount.toString());
                } catch (Exception e) {
                    logger.error("Failed to send success email for reference {}: {}", reference, e.getMessage());
                }
            });

            logger.info("Successfully updated customer balance and transaction for reference: {}", reference);
            return true;

        } catch (OptimisticLockingFailureException e) {
            logger.warn("Optimistic locking failure for reference {}, will retry", reference);
            throw e; // Let @Retryable handle this
        } catch (Exception e) {
            logger.error("Error updating customer balance and transaction for reference {}: {}", reference, e.getMessage(), e);
            return false;
        }
    }

    private TransactionType resolveTransactionType(String paymentMethodStr) {
        String method = paymentMethodStr.toLowerCase();
        if (method.contains("card")) return TransactionType.CARD;
        if (method.contains("transfer") || method.contains("bank") || method.contains("ussd")) return TransactionType.TRANSFER;
        return TransactionType.DEPOSIT;
    }
}