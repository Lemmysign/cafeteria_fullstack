/**
 * Performance Tracking Utility
 * 
 * This utility tracks and reports performance metrics for operations
 * to help identify and address bottlenecks.
 */

// Metric entry structure
interface PerformanceMetric {
    startTime: number;
    endTime: number | null;
    duration: number | null;
    operation: string;
  }
  
  export class PerformanceTracker {
    private metrics: Map<string, PerformanceMetric> = new Map();
    private history: PerformanceMetric[] = [];
    private enabled: boolean = true;
    
    // Keep history limited to avoid memory issues
    private readonly MAX_HISTORY = 100;
    
    /**
     * Enable or disable performance tracking
     */
    setEnabled(enabled: boolean): void {
      this.enabled = enabled;
    }
    
    /**
     * Start tracking a named operation
     */
    start(operation: string): void {
      if (!this.enabled) return;
      
      this.metrics.set(operation, {
        operation,
        startTime: performance.now(),
        endTime: null,
        duration: null
      });
    }
    
    /**
     * End tracking a named operation and record its duration
     */
    end(operation: string): PerformanceMetric | null {
      if (!this.enabled) return null;
      
      const metric = this.metrics.get(operation);
      if (!metric) return null;
      
      metric.endTime = performance.now();
      metric.duration = metric.endTime - metric.startTime;
      
      // Store in history
      this.history.push({...metric});
      
      // Limit history size
      if (this.history.length > this.MAX_HISTORY) {
        this.history.shift();
      }
      
      // Log to console in development
      if (process.env.NODE_ENV !== 'production') {
        console.log(`⏱️ ${operation}: ${metric.duration.toFixed(2)}ms`);
      }
      
      // Remove from active metrics
      this.metrics.delete(operation);
      
      return metric;
    }
    
    /**
     * Track the execution time of a function or promise
     */
    async track<T>(operation: string, fn: () => Promise<T> | T): Promise<T> {
      this.start(operation);
      try {
        return await Promise.resolve(fn());
      } finally {
        this.end(operation);
      }
    }
    
    /**
     * Get performance statistics for a specific operation
     */
    getStats(operation: string): { min: number, max: number, avg: number, count: number } {
      const relevantMetrics = this.history.filter(m => 
        m.operation === operation && m.duration !== null
      );
      
      if (relevantMetrics.length === 0) {
        return { min: 0, max: 0, avg: 0, count: 0 };
      }
      
      const durations = relevantMetrics.map(m => m.duration!);
      const min = Math.min(...durations);
      const max = Math.max(...durations);
      const avg = durations.reduce((sum, val) => sum + val, 0) / durations.length;
      
      return {
        min,
        max,
        avg,
        count: relevantMetrics.length
      };
    }
    
    /**
     * Get recent performance metrics
     */
    getRecentMetrics(limit: number = 10): PerformanceMetric[] {
      return this.history.slice(-limit);
    }
    
    /**
     * Clear all stored metrics
     */
    clearMetrics(): void {
      this.history = [];
    }
  }
  
  // Create a singleton instance
  export const perfTracker = new PerformanceTracker();