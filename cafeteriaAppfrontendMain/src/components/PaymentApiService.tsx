import axios from 'axios';
import { config } from "../config/config"; 

// Configure API client
const apiClient = axios.create({
  baseURL:config.paymentsUrl,
  withCredentials: true,
});

// Types
export interface PaymentRequest {
  amount: number;
  paymentChannel?: string[];
}

export interface InitializeTransactionResponse {
  status: boolean;
  message: string;
  data: {
    authorization_url: string;
    access_code: string;
    reference: string;
  };
}

// Payment API Service
export const PaymentApiService = {
  // Get Paystack public key
  getPaystackPublicKey: async (): Promise<string> => {
    try {
      const response = await apiClient.get(config.paymentConfigUrl);
      return response.data.publicKey;
    } catch (error) {
      console.error('Error fetching Paystack public key:', error);
      throw error;
    }
  },

  // Initialize payment transaction
  initializeTransaction: async (amount: number, paymentChannel?: string[]): Promise<InitializeTransactionResponse> => {
    try {
      const response = await apiClient.post(config.initializePaymentUrl, {
        amount,
        paymentChannel,
      });
      return response.data;
    } catch (error) {
      console.error('Error initializing transaction:', error);
      throw error;
    }
  },

  // Verify payment using reference
  verifyPayment: async (reference: string): Promise<boolean> => {
    try {
      const response = await apiClient.get(`/verify/${reference}`);
      return response.status === 200;
    } catch (error) {
      console.error('Error verifying payment:', error);
      return false;
    }
  },

  // Get payment history
  getPaymentHistory: async () => {
    try {
      const response = await apiClient.get(config.getPaymentHistoryUrl);
      return response.data;
    } catch (error) {
      console.error('Error fetching payment history:', error);
      throw error;
    }
  }
};

export default PaymentApiService;