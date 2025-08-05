/**
 * API Cache Utility
 * 
 * This utility provides caching functionality for API responses to reduce
 * redundant network requests and improve application performance.
 */

// Cache entry interface
interface CacheEntry<T> {
    data: T;
    expiry: number;
  }
  
  // Cache utility class
  export class ApiCache {
    private cache: Map<string, CacheEntry<any>> = new Map();
    
    /**
     * Get data from cache or fetch it if not present or expired
     * @param key - Unique cache key
     * @param fetchFn - Function that returns a Promise resolving to the data
     * @param ttlMs - Time to live in milliseconds
     * @returns The cached or freshly fetched data
     */
    async get<T>(key: string, fetchFn: () => Promise<T>, ttlMs = 60000): Promise<T> {
      const cachedEntry = this.cache.get(key);
      const now = Date.now();
      
      // Return cached data if valid
      if (cachedEntry && cachedEntry.expiry > now) {
        console.log(`Cache hit for key: ${key}`);
        return cachedEntry.data;
      }
      
      console.log(`Cache miss for key: ${key}, fetching fresh data`);
      
      // Fetch fresh data
      const data = await fetchFn();
      
      // Store in cache
      this.cache.set(key, {
        data,
        expiry: now + ttlMs
      });
      
      return data;
    }
    
    /**
     * Invalidate a specific cache entry
     * @param key - Cache key to invalidate
     */
    invalidate(key: string): void {
      console.log(`Invalidating cache for key: ${key}`);
      this.cache.delete(key);
    }
    
    /**
     * Invalidate multiple cache entries by prefix
     * @param keyPrefix - Prefix to match keys against
     */
    invalidateByPrefix(keyPrefix: string): void {
      console.log(`Invalidating cache entries with prefix: ${keyPrefix}`);
      
      for (const key of this.cache.keys()) {
        if (key.startsWith(keyPrefix)) {
          this.cache.delete(key);
        }
      }
    }
    
    /**
     * Clear the entire cache
     */
    clear(): void {
      console.log('Clearing entire cache');
      this.cache.clear();
    }
  }
  
  // Create a singleton instance
  export const apiCache = new ApiCache();