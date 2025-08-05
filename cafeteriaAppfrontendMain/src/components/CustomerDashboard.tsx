import { useState, useRef, useEffect } from "react";
import { Menu, CreditCard, Lock, Send, Mail, X, CheckCircle } from "lucide-react";
import { useNavigate } from 'react-router-dom';
import axios from "axios";
import "./CustomerDashboard.css";
import ecfigmalogo from "./ecfigmalogo.png";
import Sidebar from "./Sidebar";
import "./Sidebar.css";
import ContactUs from "./ContactUs";
import TransactionHistory from "./TransactionHistory";
import CartService, { CartItem } from './CartService';
import "./PaymentApiService";
import PaymentCheckout from './PaymentCheckout';
import PreOrderPage from './PreOrderPage';
import { config } from "../config/config";

interface AvailableFood {
  foodId: number;
  foodName: string;
  menuItem: any;
  menuCategory: {
    id: number;
    name: string;
  };
  menuType: {
    id: number;
    menuType: string;
  };
  available: boolean;
}

const CustomerDashboard = () => {
  const navigate = useNavigate();

  const [showBalance, setShowBalance] = useState(true);
  const [activeTab] = useState("staff");
  const [isSidebarOpen, setIsSidebarOpen] = useState(false);
  const [, setCartItems] = useState<CartItem[]>([]);
  const [, setIndicatorStyle] = useState({});
  const staffTabRef = useRef<HTMLButtonElement>(null);
  const alacarteTabRef = useRef<HTMLButtonElement>(null);
  const [isDesktopView, setIsDesktopView] = useState(false);
  const [showEmbeddedPreOrder, setShowEmbeddedPreOrder] = useState(false);

  // Available food overlay states
  const [isAvailableFoodOpen, setIsAvailableFoodOpen] = useState(false);
  const [availableFoods, setAvailableFoods] = useState<AvailableFood[]>([]);
  const [currentMealPeriod, setCurrentMealPeriod] = useState("");
  const [isLoadingFoods, setIsLoadingFoods] = useState(false);

  // Customer details states
  const [customerName, setCustomerName] = useState("Guest");
  const [customerId, setCustomerId] = useState("N/A");
  const [customerBalance, setCustomerBalance] = useState("0.00");
  const [isAccountLocked, setIsAccountLocked] = useState(false);
  const [isLoading, setIsLoading] = useState(false);

  // Transfer overlay states
  const [isTransferOpen, setIsTransferOpen] = useState(false);
  const [cafeteriaId, setCafeteriaId] = useState("");
  const [transferAmount, setTransferAmount] = useState("");
  const [isValidated, setIsValidated] = useState(false);
  const [recipientInfo, setRecipientInfo] = useState({ id: "", name: "" });
  const [transferError, setTransferError] = useState("");
  const [isValidating, setIsValidating] = useState(false);
  const [isSending, setIsSending] = useState(false);

  // Toast notification states
  const [showToast, setShowToast] = useState(false);
  const [toastMessage, setToastMessage] = useState("");

  // Contact Us overlay state
  const [isContactOpen, setIsContactOpen] = useState(false);

  // Transaction History overlay state
  const [isTransactionHistoryOpen, setIsTransactionHistoryOpen] = useState(false);

  // Payment states
  const [isProcessingPayment] = useState(false);
  const [] = useState("");
  const [isPaymentCheckoutOpen, setIsPaymentCheckoutOpen] = useState(false);
  const [creditAmount, setCreditAmount] = useState("");
  const [creditError, setCreditError] = useState("");

  // Inactivity timeout tracking - 60 minutes in milliseconds
  const INACTIVITY_TIMEOUT = 60 * 60 * 1000;
  const inactivityTimerRef = useRef<number | null>(null);

  // Configure axios base URL and default settings
  const api = axios.create({
    baseURL: config.apiUrl,
    withCredentials: true,
  });

  // Function to get current meal period based on Lagos time
  const getCurrentMealPeriod = () => {
    const now = new Date();
    // Convert to Lagos time (UTC+1)
    const lagosTime = new Date(now.getTime() + (60 * 60 * 1000)); // Add 1 hour for UTC+1
    const hour = lagosTime.getHours();

    if (hour >= 5 && hour < 11) {
      return "Breakfast";
    } else if (hour >= 11 && hour < 17) {
      return "Lunch";
    } else {
      return "Dinner";
    }
  };

  // Function to handle opening available food overlay
  const handleOpenAvailableFood = async () => {
    setIsAvailableFoodOpen(true);
    setCurrentMealPeriod(getCurrentMealPeriod());
    setIsLoadingFoods(true);

    try {
      // Use the new API endpoint for available foods
      const response = await api.get(config.getAvailableFoodsUrl);
      
      // The response is already an array of available foods
      setAvailableFoods(response.data);
    } catch (error) {
      console.error("Failed to fetch available foods:", error);
      showSuccessToast("Failed to load available foods");
      setAvailableFoods([]);
    } finally {
      setIsLoadingFoods(false);
    }

    resetInactivityTimer();
  };

  // Function to close available food overlay
  const handleCloseAvailableFood = () => {
    setIsAvailableFoodOpen(false);
    resetInactivityTimer();
  };

  // Function to reset the inactivity timer
  const resetInactivityTimer = () => {
    if (inactivityTimerRef.current) {
      window.clearTimeout(inactivityTimerRef.current);
    }

    inactivityTimerRef.current = window.setTimeout(() => {
      console.log("User inactive for 60 minutes - logging out");
      handleLogout();
    }, INACTIVITY_TIMEOUT);
  };

  // Set up inactivity tracking
  useEffect(() => {
    if (customerId && customerId !== "N/A") {
      resetInactivityTimer();

      const activityEvents = [
        "mousedown", "mousemove", "keypress",
        "scroll", "touchstart", "click"
      ];

      const handleUserActivity = () => {
        resetInactivityTimer();
      };

      activityEvents.forEach(eventName => {
        document.addEventListener(eventName, handleUserActivity);
      });

      return () => {
        if (inactivityTimerRef.current) {
          window.clearTimeout(inactivityTimerRef.current);
        }

        activityEvents.forEach(eventName => {
          document.removeEventListener(eventName, handleUserActivity);
        });
      };
    }
  }, [customerId]);

  // Load cart items on component mount
  useEffect(() => {
    const savedCartItems = CartService.getCartItems();
    setCartItems(savedCartItems);
  }, []);

  const handlePreOrder = () => {
    if (isDesktopView) {
      setShowEmbeddedPreOrder(true);
    } else {
      navigate('/pre-order');
    }
  };

  const handleBackFromPreOrder = () => {
    setShowEmbeddedPreOrder(false);
  };

  const handleDashboardClick = () => {
    setShowEmbeddedPreOrder(false);

    // First navigate to CustomerDashboard if not already there
    if (window.location.pathname !== '/CustomerDashboard') {
      navigate('/CustomerDashboard');
      // Allow a small delay for navigation to complete before refreshing
      setTimeout(() => window.location.reload(), 100);
    } else {
      // If already on CustomerDashboard, just refresh
      window.location.reload();
    }
  };

  const handleCreditWallet = () => {
    const amount = parseFloat(creditAmount);
    if (isNaN(amount) || amount < 100) {
      setCreditError("Amount must be at least ₦100");
      return;
    }
    setCreditError("");
    setIsPaymentCheckoutOpen(true);
  };

  const handlePaymentSuccess = () => {
    CartService.clearCart();
    setCartItems([]);
    showSuccessToast(`Wallet credited successfully with ₦${creditAmount}!`);
    setCreditAmount("");
    fetchCustomerData();
  };

  const fetchCustomerData = async () => {
    if (isLoading) return; // Prevent concurrent requests
    setIsLoading(true);
    try {
      const response = await api.get(config.getUserDetailsUrl);

      if (response.data.sessionToken && response.data.sessionToken !== localStorage.getItem("sessionToken")) {
        alert("Your session has been invalidated by another login.");
        handleLogout();
        return;
      }

      setCustomerName(response.data.name);
      setCustomerId(response.data.id.toString());
      setCustomerBalance(response.data.balance.toString());
      setIsAccountLocked(Boolean(response.data.locked));

      localStorage.setItem("customerName", response.data.name);
      localStorage.setItem("customerId", response.data.id.toString());
      localStorage.setItem("customerBalance", response.data.balance.toString());
      localStorage.setItem("isAccountLocked", response.data.locked ? "true" : "false");

      resetInactivityTimer();
    } catch (error) {
      console.error("Failed to fetch customer data:", error);
      if (axios.isAxiosError(error) && error.response?.status === 401) {
        showSuccessToast("Your session has expired. Redirecting to login...");
        setTimeout(() => handleLogout(), 2000);
      }
    } finally {
      setIsLoading(false);
    }
  };

  // Load initial data and fetch customer data
  useEffect(() => {
    setCustomerName(localStorage.getItem("customerName") || "Guest");
    setCustomerId(localStorage.getItem("customerId") || "N/A");
    setCustomerBalance(localStorage.getItem("customerBalance") || "0.00");
    setIsAccountLocked(localStorage.getItem("isAccountLocked") === "true");

    fetchCustomerData();
  }, []);

  // Poll for updates if account is not locked
  useEffect(() => {
    let refreshInterval: number | undefined;
    if (!isAccountLocked && customerId !== "N/A") {
      refreshInterval = window.setInterval(() => {
        fetchCustomerData();
      }, 120000); // 2 minutes
    }
    return () => {
      if (refreshInterval) clearInterval(refreshInterval);
    };
  }, [isAccountLocked, customerId]);

  const handleToggleAccountLock = async () => {
    try {
      const id = customerId;
      if (!id || id === "N/A") {
        showSuccessToast("Cannot toggle lock status: Invalid customer ID");
        return;
      }

      await api.put(config.toggleLockUrl(id));
      setIsAccountLocked(!isAccountLocked);
      localStorage.setItem("isAccountLocked", (!isAccountLocked).toString());

      showSuccessToast(`Account ${!isAccountLocked ? "locked" : "unlocked"} successfully`);

      setTimeout(() => fetchCustomerData(), 500);
    } catch (error) {
      console.error("Error toggling account lock:", error);
      showSuccessToast("Failed to toggle account lock. Please try again.");
    }
  };

  useEffect(() => {
    const handleStorageChange = (e: StorageEvent) => {
      if (e.key === "customerEmail" || e.key === "customerId" || e.key === "isAccountLocked") {
        if (e.key === "isAccountLocked") {
          const newLockStatus = e.newValue === "true";
          if (newLockStatus !== isAccountLocked) {
            setIsAccountLocked(newLockStatus);
          }
        } else if ((e.key === "customerEmail" || e.key === "customerId") && e.newValue !== null) {
          const storedId = localStorage.getItem("customerId");
          if (storedId && storedId !== customerId) {
            alert("Your session has expired because you logged in elsewhere.");
            window.location.href = "/";
          }
        }
      }
    };

    window.addEventListener("storage", handleStorageChange);
    return () => window.removeEventListener("storage", handleStorageChange);
  }, [customerId, isAccountLocked]);

  useEffect(() => {
    let toastTimer: number;
    if (showToast) {
      toastTimer = window.setTimeout(() => setShowToast(false), 3000);
    }
    return () => clearTimeout(toastTimer);
  }, [showToast]);

  useEffect(() => {
    const checkViewportSize = () => {
      setIsDesktopView(window.innerWidth >= 1000);
    };

    checkViewportSize();
    window.addEventListener("resize", checkViewportSize);
    return () => window.removeEventListener("resize", checkViewportSize);
  }, []);

  const handleToggleBalance = () => {
    setShowBalance(!showBalance);
  };

  const updateIndicator = (tab: string) => {
    const activeTabRef = tab === "staff" ? staffTabRef : alacarteTabRef;
    if (activeTabRef.current) {
      const { offsetWidth, offsetLeft } = activeTabRef.current;
      setIndicatorStyle({
        width: `${offsetWidth}px`,
        left: `${offsetLeft}px`,
        transition: "all 0.3s ease",
      });
    }
  };

  useEffect(() => {
    updateIndicator(activeTab);
    const handleResize = () => updateIndicator(activeTab);
    window.addEventListener("resize", handleResize);
    return () => window.removeEventListener("resize", handleResize);
  }, [activeTab]);

  const showSuccessToast = (message: string) => {
    setToastMessage(message);
    setShowToast(true);
  };

  const handleOpenContact = () => {
    setIsContactOpen(true);
    resetInactivityTimer();
  };

  const handleCloseContact = () => {
    setIsContactOpen(false);
    resetInactivityTimer();
  };

  const handleOpenTransactionHistory = () => {
    setIsTransactionHistoryOpen(true);
    resetInactivityTimer();
  };

  const handleCloseTransactionHistory = () => {
    setIsTransactionHistoryOpen(false);
    resetInactivityTimer();
  };

  const handleOpenTransfer = () => {
    setIsTransferOpen(true);
    setCafeteriaId("");
    setTransferAmount("");
    setIsValidated(false);
    setRecipientInfo({ id: "", name: "" });
    setTransferError("");
    resetInactivityTimer();
  };

  const handleCloseTransfer = () => {
    setIsTransferOpen(false);
    resetInactivityTimer();
  };

  const handleViewTransactionHistory = () => {
    handleOpenTransactionHistory();
    resetInactivityTimer();
  };

  const handleValidate = async () => {
    resetInactivityTimer();
    setIsValidating(true);

    if (cafeteriaId.trim() === "") {
      setTransferError("Please enter a valid recipient ID");
      setIsValidating(false);
      return;
    }

    setTransferError("");

    try {
      const response = await api.get(config.validateReceiverUrl(cafeteriaId));
      setRecipientInfo({
        id: cafeteriaId,
        name: response.data
      });
      setIsValidated(true);
    } catch (error) {
      if (axios.isAxiosError(error)) {
        const errorMessage = error.response?.data || "Invalid recipient ID. Please check and try again.";
        setTransferError(errorMessage);
      } else {
        console.error("Error validating recipient:", error);
        setTransferError("Failed to validate recipient. Please try again later.");
      }
    } finally {
      setIsValidating(false);
    }
  };

  const handleSend = async () => {
    resetInactivityTimer();
    setIsSending(true);

    if (transferAmount.trim() === "" || parseFloat(transferAmount) <= 0) {
      setTransferError("Please enter a valid amount to transfer.");
      setIsSending(false);
      return;
    }

    setTransferError("");

    try {
      const formData = new URLSearchParams();
      formData.append("receiverId", cafeteriaId);
      formData.append("amount", transferAmount);

      await api.post(config.transferUrl, formData.toString(), {
        headers: {
          "Content-Type": "application/x-www-form-urlencoded",
        },
      });

      showSuccessToast(`Transaction successful! ₦${transferAmount} has been transferred to ${recipientInfo.name}`);

      fetchCustomerData();

      setIsTransferOpen(false);
    } catch (error) {
      if (axios.isAxiosError(error)) {
        const errorMessage = error.response?.data || "Transfer failed. Please try again.";
        setTransferError(errorMessage);
      } else {
        console.error("Error processing transfer:", error);
        setTransferError("Failed to process transfer. Please try again later.");
      }
    } finally {
      setIsSending(false);
    }
  };

  const renderSideMenu = () => (
    <div className="desktop-side-menu">
      <div className="desktop-logo-container">
        <img src={ecfigmalogo} alt="Evercare Logo" className="desktop-logo-img" />
      </div>
      <ul className="desktop-menu-items">
        <li className="desktop-menu-item active" onClick={handleDashboardClick}>
          <span className="menu-icon">🏠</span>
          Dashboard
        </li>
        <li className="desktop-menu-item" onClick={handlePreOrder}>
          <CreditCard size={20} />
          Pre-Order
        </li>
        <li className="desktop-menu-item" onClick={handleToggleAccountLock}>
          <Lock size={20} />
          {isAccountLocked ? "Unlock Account" : "Lock Account"}
        </li>
        <li className="desktop-menu-item" onClick={handleOpenTransfer}>
          <Send size={20} />
          Transfer
        </li>
        <li className="desktop-menu-item" onClick={handleOpenContact}>
          <Mail size={20} />
          Contact Us
        </li>
      </ul>
      <button className="desktop-logout-button" onClick={handleLogout}>Logout</button>
    </div>
  );

  const handleLogout = async () => {
    try {
      await api.post(config.logOutUrl);

      if (inactivityTimerRef.current) {
        window.clearTimeout(inactivityTimerRef.current);
      }

      localStorage.removeItem("customerName");
      localStorage.removeItem("customerEmail");
      localStorage.removeItem("customerId");
      localStorage.removeItem("customerBalance");
      localStorage.removeItem("isAccountLocked");
      localStorage.removeItem("sessionToken");
      localStorage.removeItem("food_purchase");
      localStorage.removeItem("staffName");
      localStorage.removeItem("staffId");

      window.location.href = "/";

    } catch (error) {
      console.error("Error logging out:", error);
      localStorage.clear();
      window.location.href = "/";
    }
  };

  return (
    <div className={`dashboard-container ${isDesktopView ? "desktop-view" : ""}`}>
      {isDesktopView && renderSideMenu()}

      <Sidebar
        isOpen={isSidebarOpen}
        onClose={() => setIsSidebarOpen(false)}
        handleLogout={handleLogout}
        onTransferClick={handleOpenTransfer}
        onContactClick={handleOpenContact}
        onLockClick={handleToggleAccountLock}
        onHistoryClick={handleViewTransactionHistory}
        onPreOrderClick={handlePreOrder}
        isDesktopView={isDesktopView}
      />

      <div className={`dashboard-content ${isDesktopView ? "desktop-content" : ""}`}>
        <header className={`header ${isDesktopView ? "desktop-header" : ""}`}>
          {!isDesktopView && (
            <>
              <button className="menu-button" onClick={() => setIsSidebarOpen(true)}>
                <Menu size={32} />
              </button>
              <div className="logo-container-dashboard">
                <img src={ecfigmalogo} alt="Evercare Logo" className="logo-img" />
              </div>
            </>
          )}
          {isDesktopView && <h1 className="desktop-welcome">Dashboard</h1>}
        </header>

        {isDesktopView && showEmbeddedPreOrder ? (
          <PreOrderPage isEmbedded={true} onBack={handleBackFromPreOrder} />
        ) : (
          <>
            <div className="user-info">
              <div className="greeting">
                <h2>
                  Hello, <span className="user-name">{customerName}</span>
                </h2>
                <p className="user-id">
                  ID: <span>{customerId}</span>
                </p>
              </div>
              <div className="status">
                Status: <span className={`status-${isAccountLocked ? "locked" : "unlocked"}`}>
                  {isAccountLocked ? "locked" : "unlocked"}
                </span>
              </div>
            </div>

            <div className="balance-card">
              <div className="balance-left">
                <p className="balance-label">Total Balance</p>
                <h1 className="balance-amount">
                  {showBalance ? `NGN ${customerBalance}` : "••••••••"}
                </h1>
                <div className="balance-right">
                  <label className="toggle-label">Hide balance</label>
                  <div className={`toggle-switch ${showBalance ? "active" : ""}`} onClick={handleToggleBalance}>
                    <div className="toggle-slider"></div>
                  </div>
                </div>
              </div>
            </div>

            {/* Available Food Button */}
            <div style={{
              marginBottom: '20px',
              textAlign: 'center'
            }}>
              <button
                onClick={handleOpenAvailableFood}
                style={{
                  backgroundColor: '#007bff',
                  color: 'white',
                  border: 'none',
                  borderRadius: '8px',
                  padding: '12px 24px',
                  fontSize: '16px',
                  fontWeight: '600',
                  cursor: 'pointer',
                  transition: 'background-color 0.3s ease',
                  boxShadow: '0 2px 4px rgba(0, 0, 0, 0.1)'
                }}
                onMouseOver={(e) => (e.target as HTMLButtonElement).style.backgroundColor = '#0056b3'}
                onMouseOut={(e) => (e.target as HTMLButtonElement).style.backgroundColor = '#007bff'}
              >
                See what's available now
              </button>
            </div>

            <h2 className="order-heading">CREDIT YOUR WALLET</h2>

            <div className="credit-wallet-container">
              <div className="credit-wallet-form">
                <label htmlFor="creditAmount">Enter Amount (NGN)</label>
                <input
                  type="number"
                  id="creditAmount"
                  value={creditAmount}
                  onChange={(e) => setCreditAmount(e.target.value)}
                  placeholder="Enter amount (minimum ₦100)"
                  className={creditError ? 'input-error' : ''}
                  min="100"
                  step="1"
                />
                {creditError && (
                  <div className="credit-error">{creditError}</div>
                )}
                <button
                  className="credit-wallet-button"
                  onClick={handleCreditWallet}
                  disabled={isProcessingPayment}
                >
                  Credit Wallet
                </button>
              </div>
            </div>
          </>
        )}
      </div>

      {showToast && (
        <div className="toast-notification">
          <div className="toast-content">
            <CheckCircle size={24} className="toast-icon" />
            <p>{toastMessage}</p>
          </div>
          <button className="toast-close" onClick={() => setShowToast(false)}>
            <X size={16} />
          </button>
        </div>
      )}

      <ContactUs isOpen={isContactOpen} onClose={handleCloseContact} />

      <TransactionHistory
        isOpen={isTransactionHistoryOpen}
        onClose={handleCloseTransactionHistory}
        isDesktopView={isDesktopView}
      />

      <PaymentCheckout
        isOpen={isPaymentCheckoutOpen}
        onClose={() => setIsPaymentCheckoutOpen(false)}
        onPaymentSuccess={handlePaymentSuccess}
        creditAmount={parseFloat(creditAmount) || 0}
      />

      {/* Transfer Modal with New Responsive Design */}
      {isTransferOpen && (
        <div className="transfer-overlay">
          <div className="transfer-modal">
            <div className="transfer-header">
              <h2>Transfer Funds</h2>
              <button className="close-button" onClick={handleCloseTransfer}>
                <X size={24} />
              </button>
            </div>

            <div className="transfer-form">
              <div className="form-group">
                <label htmlFor="cafeteriaId">Recipient ID</label>
                <input
                  type="number"
                  id="cafeteriaId"
                  value={cafeteriaId}
                  onChange={(e) => setCafeteriaId(e.target.value)}
                  disabled={isValidated}
                  required
                />
              </div>

              <div className="form-group">
                <label htmlFor="amount">Amount to Send (NGN)</label>
                <input
                  type="number"
                  id="amount"
                  value={transferAmount}
                  onChange={(e) => setTransferAmount(e.target.value)}
                  min="1"
                  step="0.01"
                  required
                />
              </div>

              {isValidated && (
                <div className="recipient-info">
                  {/* Regular table for larger screens */}
                  <div className="recipient-info-container">
                    <table className="recipient-info-table">
                      <thead>
                        <tr>
                          <th>Recipient ID</th>
                          <th>Name of Recipient</th>
                        </tr>
                      </thead>
                      <tbody>
                        <tr>
                          <td>{recipientInfo.id}</td>
                          <td>{recipientInfo.name}</td>
                        </tr>
                      </tbody>
                    </table>
                  </div>

                  {/* Mobile-friendly stacked layout for very small screens */}
                  <div className="recipient-info-table-mobile">
                    <div className="recipient-info-row">
                      <span className="recipient-info-label">Recipient ID</span>
                      <span className="recipient-info-value">{recipientInfo.id}</span>
                    </div>
                    <div className="recipient-info-row">
                      <span className="recipient-info-label">Name of Recipient</span>
                      <span className="recipient-info-value">{recipientInfo.name}</span>
                    </div>
                  </div>
                </div>
              )}

              {transferError && (
                <div className="error-message">
                  {transferError}
                </div>
              )}

              <button
                type="button"
                className="transfer-button"
                onClick={isValidated ? handleSend : handleValidate}
                disabled={isValidating || isSending}
              >
                {isValidating ? (
                  <span className="button-spinner"></span>
                ) : isSending ? (
                  <span className="button-spinner"></span>
                ) : (
                  isValidated ? "Send" : "Validate"
                )}
              </button>
            </div>
          </div>
        </div>
      )}

      {/* Available Food Overlay */}
      {isAvailableFoodOpen && (
        <div style={{
          position: 'fixed',
          top: 0,
          left: 0,
          width: '100%',
          height: '100%',
          backgroundColor: 'rgba(0, 0, 0, 0.6)',
          backdropFilter: 'blur(5px)',
          display: 'flex',
          justifyContent: 'center',
          alignItems: 'center',
          zIndex: 9999,
          padding: '20px',
          boxSizing: 'border-box'
        }}>
          <div style={{
            backgroundColor: 'white',
            borderRadius: '12px',
            width: '100%',
            maxWidth: '600px',
            maxHeight: '90vh',
            overflow: 'hidden',
            boxShadow: '0 10px 30px rgba(0, 0, 0, 0.3)',
            display: 'flex',
            flexDirection: 'column'
          }}>
            {/* Header */}
            <div style={{
              padding: '20px',
              borderBottom: '1px solid #e5e5e5',
              display: 'flex',
              justifyContent: 'space-between',
              alignItems: 'center',
              backgroundColor: '#f8f9fa'
            }}>
              <h2 style={{
                margin: 0,
                fontSize: '24px',
                fontWeight: 'bold',
                color: '#333'
              }}>
                {currentMealPeriod} Menu
              </h2>
              <button
                onClick={handleCloseAvailableFood}
                style={{
                  background: 'none',
                  border: 'none',
                  cursor: 'pointer',
                  padding: '5px',
                  borderRadius: '50%',
                  display: 'flex',
                  alignItems: 'center',
                  justifyContent: 'center'
                }}
              >
                <X size={24} color="#666" />
              </button>
            </div>

            {/* Content */}
            <div style={{
              flex: 1,
              overflow: 'auto',
              padding: '20px'
            }}>
              {isLoadingFoods ? (
                <p style={{ textAlign: 'center', color: '#555', fontSize: '1.1em' }}>Loading available foods...</p>
              ) : (
                <>
                  {availableFoods.length > 0 ? (
                    <table style={{
                      width: '100%',
                      borderCollapse: 'collapse',
                      fontSize: '1em'
                    }}>
                      <thead>
                        <tr style={{ borderBottom: '1px solid #ddd' }}>
                          <th style={{ padding: '10px 0', textAlign: 'left', color: '#555' }}>No.</th>
                          <th style={{ padding: '10px 0', textAlign: 'left', color: '#555' }}>Food Name</th>
                        </tr>
                      </thead>
                      <tbody>
                        {availableFoods.map((food, index) => (
                          <tr key={food.foodId} style={{ borderBottom: '1px solid #eee' }}>
                            <td style={{ padding: '10px 0', color: '#333' }}>{index + 1}.</td>
                            <td style={{ padding: '10px 0', color: '#333', fontWeight: 'bold' }}>{food.foodName}</td>
                          </tr>
                        ))}
                      </tbody>
                    </table>
                  ) : (
                    <p style={{ textAlign: 'center', color: '#777', fontSize: '1.1em', marginTop: '20px' }}>
                      No items available for {currentMealPeriod} at the moment. Please check back later!
                    </p>
                  )}
                </>
              )}
            </div>
          </div>
        </div>
      )}
    </div>
  );
};

export default CustomerDashboard;