// React Component for Callback Page
import { useEffect } from 'react';
import { useLocation } from 'react-router-dom';
import PaymentApiService from '../components/PaymentApiService';  // Update the path to the correct location

const PaymentCallback = () => {
  const location = useLocation();
  const queryParams = new URLSearchParams(location.search);
  const reference = queryParams.get('reference');  // Get the reference from the URL

  useEffect(() => {
    const verifyPayment = async () => {
      try {
        const isVerified = await PaymentApiService.verifyPayment(reference!);
        if (isVerified) {
          // Handle success, e.g., show a success message
          alert('Payment successful!');
        } else {
          // Handle failure
          alert('Payment verification failed!');
        }
      } catch (error) {
        console.error('Error verifying payment:', error);
        alert('An error occurred during verification');
      }
    };

    if (reference !== null) {
      verifyPayment();
    }
  }, [reference]);

  return (
    <div>
      <h1>Processing Payment...</h1>
    </div>
  );
};

export default PaymentCallback;
