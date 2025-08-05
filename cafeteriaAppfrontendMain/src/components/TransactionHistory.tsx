import { X } from "lucide-react";
import FoodTransactionTable from "./FoodTransactionTable";

interface TransactionHistoryProps {
  isOpen: boolean;
  onClose: () => void;
  isDesktopView: boolean;
}

const TransactionHistory: React.FC<TransactionHistoryProps> = ({
  isOpen,
  onClose,
  isDesktopView,
}) => {
  if (!isOpen) return null;

  return (
    <div className="transaction-history-overlay">
      <div className="transaction-history-modal">
        <div className="transaction-modal-header">
          <h2>Transaction History</h2>
          <button className="close-button" onClick={onClose}>
            <X size={24} />
          </button>
        </div>
        <div className="transaction-modal-content">
          <FoodTransactionTable isDesktopView={isDesktopView} />
        </div>
      </div>
    </div>
  );
};

export default TransactionHistory;