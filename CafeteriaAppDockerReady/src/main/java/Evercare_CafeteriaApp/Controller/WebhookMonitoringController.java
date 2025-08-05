package Evercare_CafeteriaApp.Controller;

import Evercare_CafeteriaApp.Services.PaystackService;
import Evercare_CafeteriaApp.WebhookQueueProcessor.WebhookQueueProcessor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import java.util.concurrent.atomic.AtomicLong;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@RestController
@RequestMapping("/webhooks")
public class WebhookMonitoringController {

    @Autowired
    private WebhookQueueProcessor webhookQueueProcessor;

    @Autowired
    private PaystackService paystackService;

    // Metrics tracking
    private final AtomicLong totalReceived = new AtomicLong(0);
    private final AtomicLong totalProcessed = new AtomicLong(0);
    private final AtomicLong totalFailed = new AtomicLong(0);
    private final Map<String, AtomicLong> errorCounts = new ConcurrentHashMap<>();
    private final Map<String, LocalDateTime> lastProcessingTimes = new ConcurrentHashMap<>();

    /**
     * Comprehensive webhook monitoring dashboard
     */
    @GetMapping("/monitor")
    public ResponseEntity<Map<String, Object>> getWebhookMonitoring() {
        Map<String, Object> monitoring = new HashMap<>();

        // Queue Statistics
        Map<String, Object> queueStats = new HashMap<>();
        queueStats.put("currentSize", webhookQueueProcessor.getQueueSize());
        queueStats.put("deadLetterSize", webhookQueueProcessor.getDeadLetterQueueSize());
        queueStats.put("capacity", 1000); // From your configuration
        queueStats.put("utilizationPercent", (webhookQueueProcessor.getQueueSize() / 10.0)); // 1000 * 0.01

        // Processing Statistics
        Map<String, Object> processingStats = new HashMap<>();
        processingStats.put("totalReceived", totalReceived.get());
        processingStats.put("totalProcessed", webhookQueueProcessor.getProcessedCount());
        processingStats.put("totalRejected", webhookQueueProcessor.getRejectedCount());
        processingStats.put("totalFailed", totalFailed.get());
        processingStats.put("successRate", calculateSuccessRate());

        // Performance Metrics
        Map<String, Object> performance = new HashMap<>();
        performance.put("avgProcessingTime", calculateAverageProcessingTime());
        performance.put("peakHourlyRate", calculatePeakHourlyRate());
        performance.put("currentThroughput", calculateCurrentThroughput());

        // Health Status
        Map<String, Object> health = new HashMap<>();
        health.put("queueHealthy", isQueueHealthy());
        health.put("processingHealthy", isProcessingHealthy());
        health.put("overallStatus", getOverallHealthStatus());
        health.put("lastHealthCheck", LocalDateTime.now());

        // Error Analysis
        Map<String, Object> errors = new HashMap<>();
        errors.put("errorBreakdown", getErrorBreakdown());
        errors.put("recentErrors", getRecentErrors());

        // Worker Thread Status
        Map<String, Object> workers = new HashMap<>();
        workers.put("activeWorkers", 50); // From your configuration
        workers.put("apiWorkers", 20);
        workers.put("estimatedLoad", calculateWorkerLoad());

        monitoring.put("queue", queueStats);
        monitoring.put("processing", processingStats);
        monitoring.put("performance", performance);
        monitoring.put("health", health);
        monitoring.put("errors", errors);
        monitoring.put("workers", workers);
        monitoring.put("timestamp", LocalDateTime.now());

        return ResponseEntity.ok(monitoring);
    }

    /**
     * Real-time webhook statistics
     */
    @GetMapping("/stats/realtime")
    public ResponseEntity<Map<String, Object>> getRealtimeStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("queueSize", webhookQueueProcessor.getQueueSize());
        stats.put("processing", webhookQueueProcessor.getProcessedCount());
        stats.put("rejected", webhookQueueProcessor.getRejectedCount());
        stats.put("deadLetter", webhookQueueProcessor.getDeadLetterQueueSize());
        stats.put("timestamp", System.currentTimeMillis());
        stats.put("healthy", isSystemHealthy());

        return ResponseEntity.ok(stats);
    }

    /**
     * Webhook performance analytics
     */
    @GetMapping("/analytics")
    public ResponseEntity<Map<String, Object>> getWebhookAnalytics() {
        Map<String, Object> analytics = new HashMap<>();

        // Throughput analysis
        analytics.put("currentTPS", calculateTransactionsPerSecond());
        analytics.put("peakTPS", calculatePeakTPS());
        analytics.put("averageTPS", calculateAverageTPS());

        // Latency analysis
        analytics.put("averageLatency", calculateAverageLatency());
        analytics.put("p95Latency", calculateP95Latency());
        analytics.put("p99Latency", calculateP99Latency());

        // Capacity analysis
        analytics.put("currentCapacityUsage", (double) webhookQueueProcessor.getQueueSize() / 1000 * 100);
        analytics.put("recommendedCapacity", recommendCapacity());
        analytics.put("scalingRecommendation", getScalingRecommendation());

        return ResponseEntity.ok(analytics);
    }

    /**
     * Dead letter queue management
     */
    @GetMapping("/deadletter")
    public ResponseEntity<Map<String, Object>> getDeadLetterQueue() {
        Map<String, Object> deadLetterInfo = new HashMap<>();
        deadLetterInfo.put("size", webhookQueueProcessor.getDeadLetterQueueSize());
        deadLetterInfo.put("items", getDeadLetterItems());
        deadLetterInfo.put("lastUpdated", LocalDateTime.now());

        return ResponseEntity.ok(deadLetterInfo);
    }

    /**
     * Retry failed webhook
     */
    @PostMapping("/retry/{taskId}")
    public ResponseEntity<String> retryFailedWebhook(@PathVariable String taskId) {
        try {
            WebhookQueueProcessor.WebhookTask task = webhookQueueProcessor.pollDeadLetterQueue();
            if (task != null) {
                webhookQueueProcessor.retryFailedWebhook(task);
                return ResponseEntity.ok("Webhook retry initiated");
            }
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Retry failed: " + e.getMessage());
        }
    }

    /**
     * System health check
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> healthCheck() {
        Map<String, Object> health = new HashMap<>();

        boolean queueHealthy = webhookQueueProcessor.getQueueSize() < 800;
        boolean deadLetterHealthy = webhookQueueProcessor.getDeadLetterQueueSize() < 100;
        boolean processingHealthy = calculateSuccessRate() > 0.95; // 95% success rate

        health.put("queue", queueHealthy ? "HEALTHY" : "DEGRADED");
        health.put("deadLetter", deadLetterHealthy ? "HEALTHY" : "WARNING");
        health.put("processing", processingHealthy ? "HEALTHY" : "DEGRADED");
        health.put("overall", (queueHealthy && deadLetterHealthy && processingHealthy) ? "HEALTHY" : "DEGRADED");
        health.put("timestamp", LocalDateTime.now());

        return ResponseEntity.ok(health);
    }

    /**
     * Webhook configuration and limits
     */
    @GetMapping("/config")
    public ResponseEntity<Map<String, Object>> getWebhookConfig() {
        Map<String, Object> config = new HashMap<>();
        config.put("maxWorkerThreads", 50);
        config.put("maxApiThreads", 20);
        config.put("queueCapacity", 1000);
        config.put("maxWebhooksPerMinute", 200);
        config.put("maxRetryAttempts", 3);
        config.put("processingTimeout", "30 seconds");
        config.put("shutdownTimeout", "30 seconds");

        return ResponseEntity.ok(config);
    }

    // Helper methods for calculations
    private double calculateSuccessRate() {
        long processed = webhookQueueProcessor.getProcessedCount();
        long rejected = webhookQueueProcessor.getRejectedCount();
        long total = processed + rejected;
        return total > 0 ? (double) processed / total : 1.0;
    }

    private boolean isQueueHealthy() {
        return webhookQueueProcessor.getQueueSize() < 800 &&
                webhookQueueProcessor.getDeadLetterQueueSize() < 100;
    }

    private boolean isProcessingHealthy() {
        return calculateSuccessRate() > 0.95;
    }

    private boolean isSystemHealthy() {
        return isQueueHealthy() && isProcessingHealthy();
    }

    private String getOverallHealthStatus() {
        if (isSystemHealthy()) return "HEALTHY";
        if (calculateSuccessRate() > 0.8) return "DEGRADED";
        return "CRITICAL";
    }

    private Map<String, Long> getErrorBreakdown() {
        Map<String, Long> breakdown = new HashMap<>();
        errorCounts.forEach((error, count) -> breakdown.put(error, count.get()));
        return breakdown;
    }

    private List<String> getRecentErrors() {
        // Return last 10 error messages (implement based on your error tracking)
        return Arrays.asList("Sample recent errors would go here");
    }

    private double calculateWorkerLoad() {
        // Estimate based on queue size and processing rate
        int queueSize = webhookQueueProcessor.getQueueSize();
        return Math.min(100.0, (double) queueSize / 10); // Rough estimate
    }

    private double calculateAverageProcessingTime() {
        // Implementation depends on how you track processing times
        return 150.0; // milliseconds - placeholder
    }

    private double calculatePeakHourlyRate() {
        // Track peak processing rate
        return 3600.0; // webhooks per hour - placeholder
    }

    private double calculateCurrentThroughput() {
        // Current webhooks processed per minute
        return 60.0; // placeholder
    }

    private double calculateTransactionsPerSecond() {
        // Current TPS calculation
        return 5.0; // placeholder
    }

    private double calculatePeakTPS() {
        return 15.0; // placeholder
    }

    private double calculateAverageTPS() {
        return 8.0; // placeholder
    }

    private double calculateAverageLatency() {
        return 120.0; // milliseconds
    }

    private double calculateP95Latency() {
        return 250.0; // milliseconds
    }

    private double calculateP99Latency() {
        return 500.0; // milliseconds
    }

    private int recommendCapacity() {
        // Recommend capacity based on usage patterns
        int currentMax = webhookQueueProcessor.getQueueSize();
        return Math.max(1000, (int) (currentMax * 1.5)); // 50% buffer
    }

    private String getScalingRecommendation() {
        double utilization = (double) webhookQueueProcessor.getQueueSize() / 1000 * 100;

        if (utilization > 80) return "SCALE_UP";
        if (utilization < 20) return "SCALE_DOWN";
        return "OPTIMAL";
    }

    private List<Map<String, Object>> getDeadLetterItems() {
        List<Map<String, Object>> items = new ArrayList<>();
        // Poll a few items for inspection without removing them
        // Implementation would depend on your dead letter queue structure
        return items;
    }
}