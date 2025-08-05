import axios from 'axios';
import { apiCache } from './api-cache-utility';
import { requestManager } from './request-manager';
import { perfTracker } from './performance-tracker';
import { config } from "../config/config"; 

// Set base URL for order API calls
const API_BASE_URL = config.orderUrl;

// Create axios instance
const apiClient = axios.create({
  baseURL: API_BASE_URL,
  withCredentials: true,
});

// Types for order-related operations
export interface CreateOrderRequest {
  orderItems: OrderItemRequest[];
}

export interface OrderItemRequest {
  menuItemId: number;
  quantity: number;
}

export interface OrderDTO {
  servedAt: boolean;
  orderId: number;
  orderDate: string;
  status: string;
  totalAmount: number;
  cancelledAt?: string;
  orderItems: OrderItemDTO[];
}

export interface OrderItemDTO {
  id: number;
  menuItemId: number;
  menuItemName: string;
  quantity: number;
  unitPrice: number;
  subtotal: number;
  time: string;
}

// Cache TTL constants
const CACHE_TTL = {
  ORDERS: 30 * 1000, // 30 seconds for orders - relatively short as they change frequently
};

// Optimized Order API Service
const OrderApiService = {
  /**
   * Create a new order
   * This clears the orders cache as it modifies the order list
   */
  createOrder: async (orderItems: OrderItemRequest[]): Promise<any> => {
    return perfTracker.track('createOrder', async () => {
      try {
        const request: CreateOrderRequest = { orderItems };
        const response = await apiClient.post(config.createOrderUrl, request);
        
        // Invalidate orders cache after placing a new order
        apiCache.invalidateByPrefix('orders_');
        
        return response.data;
      } catch (error) {
        console.error('Error creating order:', error);
        throw error;
      }
    });
  },

  /**
   * Cancel an order
   * This clears the orders cache as it modifies the order list
   */
  cancelOrder: async (orderId: number): Promise<any> => {
    return perfTracker.track('cancelOrder', async () => {
      try {
        const response = await apiClient.post(`/${orderId}/cancel`);
        
        // Invalidate orders cache after canceling an order
        apiCache.invalidateByPrefix('orders_');
        
        return response.data;
      } catch (error) {
        console.error(`Error canceling order with ID ${orderId}:`, error);
        throw error;
      }
    });
  },

  /**
   * Get all orders for the logged-in customer with caching
   */
  getMyOrders: async (): Promise<OrderDTO[]> => {
    const key = 'orders_my_orders';
    
    return perfTracker.track('getMyOrders', () => {
      return requestManager.execute(key, () => {
        return apiCache.get(key, async () => {
          const response = await apiClient.get(config.getOrdersUrl);
          return response.data;
        }, CACHE_TTL.ORDERS);
      });
    });
  },

  /**
   * Convert items to order request format - pure function, no need for optimization
   */
  convertToOrderRequest: (items: any[]): OrderItemRequest[] => {
    return items.map(item => ({
      menuItemId: item.menuItemId,
      quantity: item.quantity
    }));
  },
  
  /**
   * Manually refresh orders from server (bypassing cache)
   * Useful when user explicitly refreshes or when needing fresh data
   */
  refreshOrders: async (): Promise<OrderDTO[]> => {
    // Invalidate cache first
    apiCache.invalidate('orders_my_orders');
    
    // Then fetch fresh data
    return OrderApiService.getMyOrders();
  }
};

export default OrderApiService;