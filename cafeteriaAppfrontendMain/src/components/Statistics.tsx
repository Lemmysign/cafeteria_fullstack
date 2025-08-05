import React, { useState } from 'react';
import { Download, Filter, ChevronLeft, ChevronRight } from 'lucide-react';
import { config } from '../config/config';
import "./Statistics.css";
import { AxiosInstance } from 'axios';

interface Transaction {
  id: number | null;
  type: string | null;
  amount: number;
  transactionDate: string;
  description: string;
  transferToCustomerId: number | null;
  customerId: number;
}

interface StatisticsProps {
  resetInactivityTimer: () => void;
  apiInstance: AxiosInstance;
  showToast: (message: string) => void;
}

type PeriodType = 'daily' | 'weekly' | 'monthly' | 'yearly' | 'custom';

const Statistics: React.FC<StatisticsProps> = ({
  resetInactivityTimer,
  apiInstance,
  showToast
}) => {
  const [periodType, setPeriodType] = useState<PeriodType>('daily');
  const [selectedDate, setSelectedDate] = useState<string>(
    new Date().toISOString().split('T')[0]
  );
  const [customStartDate, setCustomStartDate] = useState<string>(
    new Date().toISOString().split('T')[0]
  );
  const [customEndDate, setCustomEndDate] = useState<string>(
    new Date().toISOString().split('T')[0]
  );
  const [selectedYear, setSelectedYear] = useState<number>(new Date().getFullYear());
  const [selectedMonth, setSelectedMonth] = useState<number>(new Date().getMonth() + 1);
  
  const [transactions, setTransactions] = useState<Transaction[]>([]);
  const [totalAmount, setTotalAmount] = useState<number>(0);
  const [loading, setLoading] = useState<boolean>(false);
  const [hasAppliedFilter, setHasAppliedFilter] = useState<boolean>(false);
  
  // Pagination states
  const [currentPage, setCurrentPage] = useState<number>(1);
  const [itemsPerPage] = useState<number>(10);

  // Calculate pagination
  const indexOfLastItem = currentPage * itemsPerPage;
  const indexOfFirstItem = indexOfLastItem - itemsPerPage;
  const currentTransactions = transactions.slice(indexOfFirstItem, indexOfLastItem);
  const totalPages = Math.ceil(transactions.length / itemsPerPage);

  const handleApplyFilter = async () => {
    setLoading(true);
    resetInactivityTimer();
    
    try {
      let endpoint = '';
      
      switch (periodType) {
        case 'daily':
          endpoint = selectedDate 
            ? config.dailyTransactionsByDateUrl(selectedDate).replace(config.apiUrl, '')
            : config.dailyTransactionsUrl.replace(config.apiUrl, '');
          break;
        case 'weekly':
          endpoint = selectedDate 
            ? config.weeklyTransactionsByDateUrl(selectedDate).replace(config.apiUrl, '')
            : config.weeklyTransactionsUrl.replace(config.apiUrl, '');
          break;
        case 'monthly':
          endpoint = config.monthlyTransactionsByYearMonthUrl(selectedYear, selectedMonth).replace(config.apiUrl, '');
          break;
        case 'yearly':
          endpoint = config.yearlyTransactionsByYearUrl(selectedYear).replace(config.apiUrl, '');
          break;
        case 'custom':
          endpoint = config.transactionRangeUrl.replace(config.apiUrl, '');
          break;
        default:
          endpoint = config.dailyTransactionsUrl.replace(config.apiUrl, '');
      }

      let response;
      if (periodType === 'custom') {
        response = await apiInstance.get(endpoint, {
          params: {
            startDate: customStartDate,
            endDate: customEndDate
          },
          withCredentials: true,
        });
      } else {
        response = await apiInstance.get(endpoint, {
          withCredentials: true,
        });
      }

      const transactionData = response.data || [];
      setTransactions(transactionData);
      
      // Calculate total amount
      const total = transactionData.reduce((sum: number, transaction: Transaction) => 
        sum + (transaction.amount || 0), 0
      );
      setTotalAmount(total);
      setHasAppliedFilter(true);
      setCurrentPage(1); // Reset to first page
      
      showToast(`Found ${transactionData.length} transactions`);
      
    } catch (error) {
      console.error('Error fetching transactions:', error);
      showToast('Failed to fetch transaction data. Please try again.');
      setTransactions([]);
      setTotalAmount(0);
    } finally {
      setLoading(false);
    }
  };

  const handleDownload = async () => {
    if (transactions.length === 0) {
      showToast('No data to download');
      return;
    }

    setLoading(true);
    resetInactivityTimer();
    
    try {
      // Create CSV content manually to ensure only specified columns
      const csvHeaders = ['Customer ID', 'Amount', 'Transaction Date', 'Description'];
      const csvRows = transactions.map(transaction => [
        transaction.customerId.toString(),
        transaction.amount.toString(),
        formatDate(transaction.transactionDate),
        `"${transaction.description.replace(/"/g, '""')}"` // Escape quotes in description
      ]);

      // Combine headers and rows
      const csvContent = [
        csvHeaders.join(','),
        ...csvRows.map(row => row.join(','))
      ].join('\n');

      // Create and download the CSV file
      const blob = new Blob([csvContent], { type: 'text/csv;charset=utf-8;' });
      const url = window.URL.createObjectURL(blob);
      const link = document.createElement('a');
      link.href = url;
      link.download = `transactions_${periodType}_${selectedDate || `${selectedYear}-${selectedMonth}`}.csv`;
      document.body.appendChild(link);
      link.click();
      document.body.removeChild(link);
      window.URL.revokeObjectURL(url);
      
      showToast('Transaction data downloaded successfully');
      
    } catch (error) {
      console.error('Error downloading transactions:', error);
      showToast('Failed to download transaction data. Please try again.');
    } finally {
      setLoading(false);
    }
  };

  const formatDate = (dateString: string) => {
    return new Date(dateString).toLocaleString('en-US', {
      year: 'numeric',
      month: 'short',
      day: 'numeric',
      hour: '2-digit',
      minute: '2-digit'
    });
  };

  const formatAmount = (amount: number) => {
    return new Intl.NumberFormat('en-NG', {
      style: 'currency',
      currency: 'NGN'
    }).format(amount);
  };

  const handlePageChange = (pageNumber: number) => {
    setCurrentPage(pageNumber);
    resetInactivityTimer();
  };

  const renderPaginationButtons = () => {
    const buttons = [];
    const maxVisiblePages = 5;
    const startPage = Math.max(1, currentPage - Math.floor(maxVisiblePages / 2));
    const endPage = Math.min(totalPages, startPage + maxVisiblePages - 1);

    // Previous button
    buttons.push(
      <button
        key="prev"
        onClick={() => handlePageChange(currentPage - 1)}
        disabled={currentPage === 1}
        className="stats-paginate-button"
      >
        <ChevronLeft size={16} />
      </button>
    );

    // Page numbers
    for (let i = startPage; i <= endPage; i++) {
      buttons.push(
        <button
          key={i}
          onClick={() => handlePageChange(i)}
          className={`stats-paginate-button ${currentPage === i ? 'active' : ''}`}
        >
          {i}
        </button>
      );
    }

    // Next button
    buttons.push(
      <button
        key="next"
        onClick={() => handlePageChange(currentPage + 1)}
        disabled={currentPage === totalPages}
        className="stats-paginate-button"
      >
        <ChevronRight size={16} />
      </button>
    );

    return buttons;
  };

  return (
    <div className="stats-main-container">
      <div className="stats-header">
        <h2>Transaction Statistics & Reports</h2>
        <p>View and download transaction reports by different time periods</p>
      </div>

      {/* Filter Section */}
      <div className="stats-filter-section">
        <div className="stats-filter-row">
          <div className="stats-filter-group">
            <label>Period Type</label>
            <select
              value={periodType}
              onChange={(e) => {
                setPeriodType(e.target.value as PeriodType);
                resetInactivityTimer();
              }}
              className="stats-filter-select"
            >
              <option value="daily">Daily</option>
              <option value="weekly">Weekly</option>
              <option value="monthly">Monthly</option>
              <option value="yearly">Yearly</option>
              <option value="custom">Custom Range</option>
            </select>
          </div>

          {/* Date filters based on period type */}
          {periodType === 'daily' && (
            <div className="stats-filter-group">
              <label>Select Date</label>
              <input
                type="date"
                value={selectedDate}
                onChange={(e) => {
                  setSelectedDate(e.target.value);
                  resetInactivityTimer();
                }}
                className="stats-filter-input"
              />
            </div>
          )}

          {periodType === 'weekly' && (
            <div className="stats-filter-group">
              <label>Select Week (any date in the week)</label>
              <input
                type="date"
                value={selectedDate}
                onChange={(e) => {
                  setSelectedDate(e.target.value);
                  resetInactivityTimer();
                }}
                className="stats-filter-input"
              />
            </div>
          )}

          {periodType === 'monthly' && (
            <>
              <div className="stats-filter-group">
                <label>Year</label>
                <input
                  type="number"
                  value={selectedYear}
                  onChange={(e) => {
                    setSelectedYear(parseInt(e.target.value));
                    resetInactivityTimer();
                  }}
                  min="2020"
                  max="2030"
                  className="stats-filter-input"
                />
              </div>
              <div className="stats-filter-group">
                <label>Month</label>
                <select
                  value={selectedMonth}
                  onChange={(e) => {
                    setSelectedMonth(parseInt(e.target.value));
                    resetInactivityTimer();
                  }}
                  className="stats-filter-select"
                >
                  {Array.from({ length: 12 }, (_, i) => (
                    <option key={i + 1} value={i + 1}>
                      {new Date(0, i).toLocaleString('en-US', { month: 'long' })}
                    </option>
                  ))}
                </select>
              </div>
            </>
          )}

          {periodType === 'yearly' && (
            <div className="stats-filter-group">
              <label>Year</label>
              <input
                type="number"
                value={selectedYear}
                onChange={(e) => {
                  setSelectedYear(parseInt(e.target.value));
                  resetInactivityTimer();
                }}
                min="2020"
                max="2030"
                className="stats-filter-input"
              />
            </div>
          )}

          {periodType === 'custom' && (
            <>
              <div className="stats-filter-group">
                <label>Start Date</label>
                <input
                  type="date"
                  value={customStartDate}
                  onChange={(e) => {
                    setCustomStartDate(e.target.value);
                    resetInactivityTimer();
                  }}
                  className="stats-filter-input"
                />
              </div>
              <div className="stats-filter-group">
                <label>End Date</label>
                <input
                  type="date"
                  value={customEndDate}
                  onChange={(e) => {
                    setCustomEndDate(e.target.value);
                    resetInactivityTimer();
                  }}
                  min={customStartDate}
                  className="stats-filter-input"
                />
              </div>
            </>
          )}

          <div className="stats-filter-group">
            <button
              onClick={handleApplyFilter}
              disabled={loading}
              className="stats-apply-button"
            >
              <Filter size={16} />
              {loading ? 'Loading...' : 'Apply Filter'}
            </button>
          </div>
        </div>
      </div>

      {/* Total Amount Display */}
      {hasAppliedFilter && (
        <div className="stats-summary-section">
          <div className="stats-summary-card">
            <h3>Total Transactions</h3>
            <p className="stats-summary-amount">{formatAmount(totalAmount)}</p>
            <span className="stats-summary-count">{transactions.length} transactions</span>
          </div>
        </div>
      )}

      {/* Data Table */}
      {hasAppliedFilter && (
        <div className="stats-table-container">
          <div className="stats-table-header">
            <h3>Transaction Details</h3>
            {transactions.length > 0 && (
              <button
                onClick={handleDownload}
                disabled={loading}
                className="stats-download-button"
              >
                <Download size={16} />
                {loading ? 'Downloading...' : 'Download CSV'}
              </button>
            )}
          </div>

          {transactions.length === 0 ? (
            <div className="stats-no-data">
              <p>No transactions found for the selected period.</p>
            </div>
          ) : (
            <>
              <div className="stats-table-responsive">
                <table className="stats-table">
                  <thead>
                    <tr>
                      <th>Customer ID</th>
                      <th>Amount</th>
                      <th>Transaction Date</th>
                      <th>Description</th>
                    </tr>
                  </thead>
                  <tbody>
                    {currentTransactions.map((transaction, index) => (
                      <tr key={`${transaction.customerId}-${index}`}>
                        <td>{transaction.customerId}</td>
                        <td className="stats-amount-cell">{formatAmount(transaction.amount)}</td>
                        <td>{formatDate(transaction.transactionDate)}</td>
                        <td className="stats-description-cell">{transaction.description}</td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>

              {/* Pagination */}
              {totalPages > 1 && (
                <div className="stats-paginate-container">
                  <div className="stats-paginate-info">
                    Showing {indexOfFirstItem + 1} to {Math.min(indexOfLastItem, transactions.length)} of {transactions.length} transactions
                  </div>
                  <div className="stats-paginate-buttons">
                    {renderPaginationButtons()}
                  </div>
                </div>
              )}
            </>
          )}
        </div>
      )}
    </div>
  );
};

export default Statistics;