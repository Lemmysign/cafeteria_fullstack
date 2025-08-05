import { useState } from "react";
import { Eye, ChevronDown, ChevronUp, CreditCard } from "lucide-react";
import "./FoodTransactionTable.css";

// Define the data types
type PaymentType = 'Transfer' | 'Card';
type TransactionStatus = 'Success' | 'Failed' | 'Pending';

// Define the transaction data structure
export interface FoodTransaction {
  id: number;
  food: string;
  quantity: number;
  amount: number;
  date: Date;
  paymentType: PaymentType;
  status: TransactionStatus;
}

interface FoodTransactionTableProps {
  transactions?: FoodTransaction[];
  isLoading?: boolean;
  isDesktopView?: boolean;
}

// Format date helper function
const formatDate = (date: Date): { dateStr: string, timeStr: string } => {
  const dateStr = date.toLocaleDateString('en-US', { 
    year: 'numeric', 
    month: 'short', 
    day: 'numeric' 
  });
  
  const timeStr = date.toLocaleTimeString('en-US', { 
    hour: '2-digit', 
    minute: '2-digit' 
  });
  
  return { dateStr, timeStr };
};

// Sample data for testing
const sampleTransactions: FoodTransaction[] = [
  {
    id: 1,
    food: "Jollof Rice & Chicken",
    quantity: 2,
    amount: 3500,
    date: new Date('2025-04-05T12:30:00'),
    paymentType: "Transfer",
    status: "Success"
  },
  {
    id: 2,
    food: "Fried Rice & Fish",
    quantity: 1,
    amount: 2500,
    date: new Date('2025-04-04T13:45:00'),
    paymentType: "Card",
    status: "Success"
  },
  {
    id: 3,
    food: "Pasta & Beef",
    quantity: 2,
    amount: 3000,
    date: new Date('2025-04-03T18:20:00'),
    paymentType: "Transfer",
    status: "Failed"
  },
  {
    id: 4,
    food: "Plantain & Egg Sauce",
    quantity: 1,
    amount: 1800,
    date: new Date('2025-04-02T11:15:00'),
    paymentType: "Card",
    status: "Pending"
  },
  {
    id: 5,
    food: "Beans & Plantain",
    quantity: 1,
    amount: 1500,
    date: new Date('2025-04-01T14:10:00'),
    paymentType: "Transfer",
    status: "Success"
  },
  {
    id: 6,
    food: "Ice-cream & Plantain",
    quantity: 2,
    amount: 1500,
    date: new Date('2025-04-01T14:10:00'),
    paymentType: "Transfer",
    status: "Failed"
  },
  {
    id: 7,
    food: "Meat Pie and Donut",
    quantity: 3,
    amount: 2400,
    date: new Date('2025-04-01T14:10:00'),
    paymentType: "Transfer",
    status: "Success"
  },
  {
    id: 8,
    food: "Eba and stew",
    quantity: 1,
    amount: 2400,
    date: new Date('2025-04-01T14:10:00'),
    paymentType: "Transfer",
    status: "Pending"
  }
];

const FoodTransactionTable: React.FC<FoodTransactionTableProps> = ({ 
  transactions = sampleTransactions,
  isLoading = false,
  isDesktopView = false
}) => {
  const [expandedRow, setExpandedRow] = useState<number | null>(null);
  
  // Toggle row expansion for mobile view
  const toggleRow = (id: number) => {
    setExpandedRow(expandedRow === id ? null : id);
  };
  
  // Get appropriate status classes for badges
  const getStatusClasses = (status: TransactionStatus): string => {
    switch (status) {
      case 'Success':
        return 'status-success';
      case 'Failed':
        return 'status-failed';
      case 'Pending':
        return 'status-pending';
    }
  };
  
  // Handle view details action
  const handleViewDetails = (id: number) => {
    console.log(`View details for transaction #${id}`);
    // Implement view details logic - could open a modal with transaction details
  };

  if (isLoading) {
    return <div className="loading-spinner">Loading transactions...</div>;
  }

  return (
    <div className="transaction-history-container">
      <h2 className="history-title">Food Transaction History</h2>
      
      {/* Desktop view */}
      {isDesktopView && (
        <div className="desktop-transaction-table">
          <table>
            <thead>
              <tr>
                <th>No</th>
                <th>Food</th>
                <th>Quantity</th>
                <th>Amount</th>
                <th>Date</th>
                <th>Payment Type</th>
                <th>Status</th>
                <th>Action</th>
              </tr>
            </thead>
            <tbody>
              {transactions.map((transaction) => {
                const { dateStr, timeStr } = formatDate(transaction.date);
                return (
                  <tr key={transaction.id}>
                    <td>{transaction.id}</td>
                    <td>{transaction.food}</td>
                    <td>{transaction.quantity}</td>
                    <td>₦{transaction.amount.toFixed(2)}</td>
                    <td>
                      <div className="date-container">
                        <span className="date">{dateStr}</span>
                        <span className="time">{timeStr}</span>
                      </div>
                    </td>
                    <td className="payment-type">
                      {transaction.paymentType === "Card" ? (
                        <><CreditCard size={16} className="payment-icon" /> Card</>
                      ) : (
                        <><span className="transfer-icon">↗</span> Transfer</>
                      )}
                    </td>
                    <td>
                      <span className={`status-badge ${getStatusClasses(transaction.status)}`}>
                        {transaction.status}
                      </span>
                    </td>
                    <td>
                      <button
                        className="view-details-button"
                        onClick={() => handleViewDetails(transaction.id)}
                      >
                        <Eye size={16} className="view-icon" />
                        View Details
                      </button>
                    </td>
                  </tr>
                );
              })}
            </tbody>
          </table>
        </div>
      )}
      
      {/* Mobile view */}
      {!isDesktopView && (
        <div className="mobile-transaction-list">
          {transactions.map((transaction) => {
            const { dateStr, timeStr } = formatDate(transaction.date);
            const isExpanded = expandedRow === transaction.id;
            
            return (
              <div key={transaction.id} className="transaction-card">
                <div 
                  className="transaction-header"
                  onClick={() => toggleRow(transaction.id)}
                >
                  <div className="transaction-summary">
                    <div className="transaction-food">
                      <span className="transaction-id">#{transaction.id}:</span> {transaction.food}
                    </div>
                    <div className="transaction-date">{dateStr}</div>
                  </div>
                  <div className="transaction-indicators">
                    <span className={`status-badge ${getStatusClasses(transaction.status)}`}>
                      {transaction.status}
                    </span>
                    {isExpanded ? (
                      <ChevronUp size={20} className="expand-icon" />
                    ) : (
                      <ChevronDown size={20} className="expand-icon" />
                    )}
                  </div>
                </div>
                
                {isExpanded && (
                  <div className="transaction-details">
                    <div className="details-grid">
                      <div className="detail-item">
                        <span className="detail-label">Quantity</span>
                        <span className="detail-value">{transaction.quantity}</span>
                      </div>
                      <div className="detail-item">
                        <span className="detail-label">Amount</span>
                        <span className="detail-value">₦{transaction.amount.toFixed(2)}</span>
                      </div>
                      <div className="detail-item">
                        <span className="detail-label">Time</span>
                        <span className="detail-value">{timeStr}</span>
                      </div>
                      <div className="detail-item">
                        <span className="detail-label">Payment</span>
                        <span className="detail-value">
                          {transaction.paymentType === "Card" ? (
                            <><CreditCard size={16} className="payment-icon" /> Card</>
                          ) : (
                            <><span className="transfer-icon">↗</span> Transfer</>
                          )}
                        </span>
                      </div>
                    </div>
                    <button
                      className="view-details-button mobile"
                      onClick={(e) => {
                        e.stopPropagation();
                        handleViewDetails(transaction.id);
                      }}
                    >
                      <Eye size={16} className="view-icon" />
                      View Details
                    </button>
                  </div>
                )}
              </div>
            );
          })}
        </div>
      )}
      
      {transactions.length === 0 && (
        <div className="no-transactions">
          No transaction history found.
        </div>
      )}
    </div>
  );
};

export default FoodTransactionTable;