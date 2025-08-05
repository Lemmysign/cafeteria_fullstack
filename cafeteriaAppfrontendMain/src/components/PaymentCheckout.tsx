import { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { X, AlertTriangle } from 'lucide-react';
import PaymentApiService from './PaymentApiService';
import './PaymentCheckout.css';

interface PaymentCheckoutProps {
  isOpen: boolean;
  onClose: () => void;
  onPaymentSuccess?: () => void;
  creditAmount: number;
}

const PaymentCheckout: React.FC<PaymentCheckoutProps> = ({
  isOpen,
  onClose,
  onPaymentSuccess,
  creditAmount,
}) => {
  const [isLoading, setIsLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [paystackKey, setPaystackKey] = useState<string | null>(null);
  const navigate = useNavigate();

  useEffect(() => {
    const fetchPaystackKey = async () => {
      try {
        const key = await PaymentApiService.getPaystackPublicKey();
        setPaystackKey(key);
      } catch (err) {
        setError('Failed to load payment configuration. Please try again later.');
      }
    };

    if (isOpen) {
      fetchPaystackKey();
    }
  }, [isOpen]);

  const initiatePayment = async () => {
    if (creditAmount < 100) {
      setError('Cannot process payment: Amount must be at least ₦100.');
      return;
    }

    setIsLoading(true);
    setError(null);

    try {
      const response = await PaymentApiService.initializeTransaction(creditAmount);
      
      if (response && response.status && response.data.authorization_url) {
        window.location.href = response.data.authorization_url;
      } else {
        setError('Failed to initialize payment. Please try again.');
      }
    } catch (err) {
      console.error('Payment initialization error:', err);
      setError('Payment service is currently unavailable. Logout and Login again.');
    } finally {
      setIsLoading(false);
    }
  };

  useEffect(() => {
    const url = new URL(window.location.href);
    const reference = url.searchParams.get('reference');

    if (reference) {
      const verifyPayment = async () => {
        setIsLoading(true);
        try {
          const verified = await PaymentApiService.verifyPayment(reference);
          
          if (verified) {
            if (onPaymentSuccess) {
              onPaymentSuccess();
            }
            navigate('/CustomerDashboard');
          } else {
            setError('Payment verification failed. Please contact support if funds were deducted.');
          }
        } catch (err) {
          setError('Failed to verify payment. Please check your transaction history.');
        } finally {
          setIsLoading(false);
        }
      };

      verifyPayment();
    }
  }, [navigate, onPaymentSuccess]);

  if (!isOpen) return null;

  return (
    <div className="payment-overlay">
      <div className="payment-modal">
        <div className="payment-header">
          <h2>Complete Your Payment</h2>
          <button className="close-button" onClick={onClose} disabled={isLoading}>
            <X size={24} />
          </button>
        </div>

        <div className="payment-content">
          <div className="order-summary">
            <h3>Wallet Credit Summary</h3>
            <div className="checkout-item">
              <div className="item-details">
                <span className="item-name">Wallet Credit</span>
              </div>
              <span className="item-price">₦{creditAmount.toFixed(2)}</span>
            </div>
            <div className="checkout-total">
              <span>Total Amount:</span>
              <span className="total-amount">₦{creditAmount.toFixed(2)}</span>
            </div>
          </div>

          {error && (
            <div className="payment-error">
              <AlertTriangle size={20} />
              <span>{error}</span>
            </div>
          )}

          <div className="payment-actions">
            <button 
              className="cancel-button" 
              onClick={onClose}
              disabled={isLoading}
            >
              Cancel
            </button>
            <button 
              className="pay-button" 
              onClick={initiatePayment}
              disabled={isLoading || creditAmount < 100 || !paystackKey}
            >
              {isLoading ? "Processing..." : `Pay ₦${creditAmount.toFixed(2)}`}
            </button>
          </div>
        </div>
      </div>
    </div>
  );
};

export default PaymentCheckout;