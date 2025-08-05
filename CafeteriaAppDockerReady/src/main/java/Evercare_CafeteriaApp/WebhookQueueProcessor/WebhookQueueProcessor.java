package Evercare_CafeteriaApp.WebhookQueueProcessor;

import Evercare_CafeteriaApp.DTO.PaymentDtoPackage.PaystackDTO;
import Evercare_CafeteriaApp.Model.PaymentStatus;
import Evercare_CafeteriaApp.Model.PaymentTransaction;
import Evercare_CafeteriaApp.Repository.PaymentRepoPackage.PaymentTransactionRepository;
import Evercare_CafeteriaApp.Services.PaystackService;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Optional;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;

import jakarta.annotation.PreDestroy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Component;

@Component
public class WebhookQueueProcessor {

    private static final Logger logger = LoggerFactory.getLogger(WebhookQueueProcessor.class);
    private static final int MAX_RETRY_ATTEMPTS = 3;
    private static final int WORKER_THREADS = 50; // INCREASED for concurrency
    private static final int QUEUE_CAPACITY = 1000; // Bounded queue

    // Use bounded queue to prevent memory issues
    private final BlockingQueue<WebhookTask> queue = new LinkedBlockingQueue<>(QUEUE_CAPACITY);
    private final PaystackService paystackService;
    private final PaymentTransactionRepository paymentTransactionRepository;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final ExecutorService executorService;
    private final AtomicBoolean shutdown = new AtomicBoolean(false);

    // Separate thread pool for external API calls to prevent blocking
    private final ExecutorService apiCallExecutor;

    // Dead letter queue for failed webhooks
    private final BlockingQueue<WebhookTask> deadLetterQueue = new LinkedBlockingQueue<>();

    // Metrics for monitoring
    private final AtomicLong processedCount = new AtomicLong(0);
    private final AtomicLong rejectedCount = new AtomicLong(0);

    @Autowired
    public WebhookQueueProcessor(PaystackService paystackService,
                                 PaymentTransactionRepository paymentTransactionRepository) {
        this.paystackService = paystackService;
        this.paymentTransactionRepository = paymentTransactionRepository;

        // Main processing thread pool
        this.executorService = Executors.newFixedThreadPool(WORKER_THREADS,
                r -> {
                    Thread t = new Thread(r, "webhook-worker");
                    t.setDaemon(false);
                    return t;
                });

        // Separate pool for API calls (non-blocking)
        this.apiCallExecutor = Executors.newFixedThreadPool(20,
                r -> {
                    Thread t = new Thread(r, "webhook-api");
                    t.setDaemon(false);
                    return t;
                });

        startWorkers();
    }

    public boolean enqueue(String rawBody) {
        if (shutdown.get()) {
            logger.warn("WebhookQueueProcessor is shutting down, rejecting new webhook");
            rejectedCount.incrementAndGet();
            return false;
        }

        WebhookTask task = new WebhookTask(rawBody, 0);
        boolean offered = queue.offer(task);
        if (!offered) {
            logger.error("Failed to enqueue webhook task - queue is full ({})", QUEUE_CAPACITY);
            rejectedCount.incrementAndGet();
            return false;
        } else {
            logger.debug("Webhook task enqueued successfully. Queue size: {}", queue.size());
            return true;
        }
    }

    private void startWorkers() {
        for (int i = 0; i < WORKER_THREADS; i++) {
            final int workerId = i + 1;
            executorService.submit(() -> {
                logger.info("Webhook worker {} started", workerId);
                while (!shutdown.get() || !queue.isEmpty()) {
                    try {
                        WebhookTask task = queue.poll(1, TimeUnit.SECONDS);
                        if (task != null) {
                            processWebhookTaskAsync(task, workerId);
                        }
                    } catch (InterruptedException e) {
                        logger.info("Webhook worker {} interrupted", workerId);
                        Thread.currentThread().interrupt();
                        break;
                    } catch (Exception e) {
                        logger.error("Unexpected error in webhook worker {}: {}", workerId, e.getMessage(), e);
                    }
                }
                logger.info("Webhook worker {} stopped", workerId);
            });
        }
    }

    private void processWebhookTaskAsync(WebhookTask task, int workerId) {
        try {
            logger.debug("Worker {} processing webhook task (attempt {})", workerId, task.attempts + 1);

            PaystackDTO.WebhookEventData webhookEvent = objectMapper.readValue(task.rawBody, PaystackDTO.WebhookEventData.class);
            String reference = webhookEvent.getData().getReference();

            // Quick duplicate check (optimized)
            if (isAlreadyProcessedOptimized(reference)) {
                logger.info("Webhook for reference {} already processed, skipping", reference);
                processedCount.incrementAndGet();
                return;
            }

            // Validate webhook event type
            if (!"charge.success".equals(webhookEvent.getEvent())) {
                logger.debug("Ignoring webhook event type: {}", webhookEvent.getEvent());
                processedCount.incrementAndGet();
                return;
            }

            // Process asynchronously to prevent blocking
            CompletableFuture<Boolean> processingFuture = CompletableFuture.supplyAsync(() -> {
                try {
                    return paystackService.processWebhookEvent(webhookEvent);
                } catch (Exception e) {
                    logger.error("Error in async processing for reference {}: {}", reference, e.getMessage());
                    return false;
                }
            }, apiCallExecutor);

            // Handle result with timeout
            try {
                boolean processed = processingFuture.get(30, TimeUnit.SECONDS);
                if (processed) {
                    logger.info("Successfully processed webhook for reference: {}", reference);
                    processedCount.incrementAndGet();
                } else {
                    handleFailedWebhook(task, reference, workerId);
                }
            } catch (TimeoutException e) {
                logger.error("Webhook processing timed out for reference: {}", reference);
                processingFuture.cancel(true);
                handleFailedWebhook(task, reference, workerId);
            }

        } catch (Exception e) {
            logger.error("Error processing webhook task in worker {}: {}", workerId, e.getMessage(), e);
            handleFailedWebhook(task, "unknown", workerId);
        }
    }

    // Optimized duplicate check - use EXISTS query instead of full object retrieval
    private boolean isAlreadyProcessedOptimized(String reference) {
        try {
            // More efficient query - just check existence
            Long count = paymentTransactionRepository.countByReferenceAndStatus(reference, PaymentStatus.COMPLETED);
            return count > 0;
        } catch (Exception e) {
            logger.error("Error checking if webhook already processed for reference {}: {}", reference, e.getMessage());
            return false; // Assume not processed if we can't check
        }
    }

    private void handleFailedWebhook(WebhookTask task, String reference, int workerId) {
        task.attempts++;

        if (task.attempts < MAX_RETRY_ATTEMPTS) {
            // Non-blocking retry with exponential backoff
            CompletableFuture.delayedExecutor((long) Math.pow(2, task.attempts), TimeUnit.SECONDS)
                    .execute(() -> {
                        boolean offered = queue.offer(task);
                        if (!offered) {
                            logger.error("Failed to re-enqueue webhook task for retry - adding to dead letter queue");
                            deadLetterQueue.offer(task);
                        } else {
                            logger.info("Re-enqueued webhook for reference {} (attempt {})", reference, task.attempts + 1);
                        }
                    });
        } else {
            // Max attempts reached, move to dead letter queue
            logger.error("Max retry attempts reached for webhook reference: {} - moving to dead letter queue", reference);
            deadLetterQueue.offer(task);
        }
    }

    // Monitoring methods
    public long getProcessedCount() {
        return processedCount.get();
    }

    public long getRejectedCount() {
        return rejectedCount.get();
    }

    public int getQueueSize() {
        return queue.size();
    }

    public int getDeadLetterQueueSize() {
        return deadLetterQueue.size();
    }

    public WebhookTask pollDeadLetterQueue() {
        return deadLetterQueue.poll();
    }

    public void retryFailedWebhook(WebhookTask task) {
        task.attempts = 0; // Reset attempts
        enqueue(task.rawBody);
    }

    @PreDestroy
    public void shutdown() {
        logger.info("Shutting down WebhookQueueProcessor...");
        shutdown.set(true);

        try {
            // Shutdown both thread pools
            executorService.shutdown();
            apiCallExecutor.shutdown();

            if (!executorService.awaitTermination(30, TimeUnit.SECONDS)) {
                logger.warn("Main webhook workers did not terminate gracefully, forcing shutdown");
                executorService.shutdownNow();
            }

            if (!apiCallExecutor.awaitTermination(30, TimeUnit.SECONDS)) {
                logger.warn("API call workers did not terminate gracefully, forcing shutdown");
                apiCallExecutor.shutdownNow();
            }

            // Log final statistics
            logger.info("Shutdown complete. Processed: {}, Rejected: {}, Remaining in queue: {}, Dead letter queue: {}",
                    processedCount.get(), rejectedCount.get(), queue.size(), deadLetterQueue.size());

        } catch (InterruptedException e) {
            logger.error("Interrupted while shutting down webhook processor");
            executorService.shutdownNow();
            apiCallExecutor.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }

    // Inner class remains the same
    public static class WebhookTask {
        public final String rawBody;
        public int attempts;

        public WebhookTask(String rawBody, int attempts) {
            this.rawBody = rawBody;
            this.attempts = attempts;
        }
    }
}