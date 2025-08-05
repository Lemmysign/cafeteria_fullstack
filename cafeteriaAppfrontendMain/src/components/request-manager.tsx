/**
 * Request Deduplication Manager
 * 
 * This utility prevents duplicate API requests by tracking in-flight requests
 * and returning the existing Promise for identical requests.
 */

export class RequestManager {
    private inFlightRequests: Map<string, Promise<any>> = new Map();
    
    /**
     * Execute a request or return an existing promise for identical requests
     * @param key - Unique identifier for the request
     * @param requestFn - Function that returns a Promise
     * @returns Promise with the result of the request
     */
    async execute<T>(key: string, requestFn: () => Promise<T>): Promise<T> {
      // Check if this request is already in flight
      if (this.inFlightRequests.has(key)) {
        console.log(`Request '${key}' already in flight, reusing promise`);
        return this.inFlightRequests.get(key) as Promise<T>;
      }
      
      console.log(`Executing new request: ${key}`);
      
      // Create and store the promise
      const promise = requestFn().finally(() => {
        // Remove from in-flight requests when done
        console.log(`Request complete: ${key}`);
        this.inFlightRequests.delete(key);
      });
      
      this.inFlightRequests.set(key, promise);
      return promise;
    }
    
    /**
     * Check if a request is currently in flight
     * @param key - Request identifier
     * @returns boolean indicating if request is in flight
     */
    isInFlight(key: string): boolean {
      return this.inFlightRequests.has(key);
    }
    
    /**
     * Get the number of requests currently in flight
     * @returns Number of in-flight requests
     */
    get pendingRequestsCount(): number {
      return this.inFlightRequests.size;
    }
  }
  
  // Create a singleton instance
  export const requestManager = new RequestManager();