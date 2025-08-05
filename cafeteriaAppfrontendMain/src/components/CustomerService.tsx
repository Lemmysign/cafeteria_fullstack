import axios from 'axios';
import { apiCache } from './api-cache-utility';
import { requestManager } from './request-manager';
import { perfTracker } from './performance-tracker';

// Set base URL for customer API calls
const API_BASE_URL = 'http://10.20.20.55:7098/api/customers';

// Create axios instance
const apiClient = axios.create({
  baseURL: API_BASE_URL,
  withCredentials: true,
});

// Customer data interface
export interface CustomerData {
  id: number;
  name: string;
  email: string;
  balance: number;
  locked?: boolean;
  sessionToken?: string;
}

// Cache TTL constants
const CACHE_TTL = {
  CUSTOMER_DATA: 60 * 1000, // 1 minute
  LOCK_STATUS: 30 * 1000,   // 30 seconds
};

// Customer API Service
const CustomerService = {
  /**
   * Get current customer data with caching
   */
  getCurrentCustomer: async (): Promise<CustomerData> => {
    const key = 'customer_me';
    
    return perfTracker.track('getCurrentCustomer', () => {
      return requestManager.execute(key, () => {
        return apiCache.get(key, async () => {
          const response = await apiClient.get('/me');
          
          // Store essential customer data in localStorage for offline access
          localStorage.setItem('customerName', response.data.name);
          localStorage.setItem('customerId', response.data.id.toString());
          localStorage.setItem('customerBalance', response.data.balance.toString());
          localStorage.setItem('isAccountLocked', response.data.locked ? 'true' : 'false');
          
          return response.data;
        }, CACHE_TTL.CUSTOMER_DATA);
      });
    });
  },
  
  /**
   * Get account lock status with shorter cache duration
   * as this might change frequently
   */
  getAccountLockStatus: async (): Promise<boolean> => {
    const key = 'customer_lock_status';
    
    return perfTracker.track('getAccountLockStatus', () => {
      return requestManager.execute(key, () => {
        return apiCache.get(key, async () => {
          const response = await apiClient.get('/lock-status');
          return response.data.locked;
        }, CACHE_TTL.LOCK_STATUS);
      });
    });
  },
  
  /**
   * Force refresh of customer data from server
   * Useful after operations that modify balance or status
   */
  refreshCustomerData: async (): Promise<CustomerData> => {
    // Invalidate cache
    apiCache.invalidate('customer_me');
    apiCache.invalidate('customer_lock_status');
    
    // Fetch fresh data
    return CustomerService.getCurrentCustomer();
  },
  
  /**
   * Logout and clear local data
   */
  logout: async (): Promise<void> => {
    try {
      await apiClient.post('/logout');
    } catch (error) {
      console.error('Error during logout:', error);
    } finally {
      // Clear cache and local storage regardless of API success
      apiCache.clear();
      localStorage.removeItem('customerName');
      localStorage.removeItem('customerId');
      localStorage.removeItem('customerBalance');
      localStorage.removeItem('isAccountLocked');
      localStorage.removeItem('sessionToken');
    }
  }
};

export default CustomerService;