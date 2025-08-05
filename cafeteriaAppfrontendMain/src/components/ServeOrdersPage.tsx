import { useState, useEffect, useRef } from "react";
import { Search, Menu, Lock, Unlock, CheckCircle, X } from "lucide-react";
import { useNavigate } from "react-router-dom";
import axios from "axios";
import "./ServeOrders.css";
import "./ServerDashboard.css";
import "./Sidebar.css";
import ServerSideBar from "./ServerSideBar";
import ecfigmalogo from "./ecfigmalogo.png";
import { config } from "../config/config"; 

interface OrderItem {
  id: number;
  menuItemId: number;
  menuItemName: string;
  quantity: number;
  unitPrice: number;
  subtotal: number;
  time: string;
}

interface PendingOrder {
  orderId: number;
  orderDate: string;
  status: string;
  totalAmount: number;
  cancelledAt: string | null;
  servedAt: string | null;
  orderItems: OrderItem[];
}

interface CustomerOrdersResponse {
  customerId: number;
  customerName: string;
  pendingOrders: PendingOrder[];
  locked: boolean;
  blocked: boolean;
}

interface Order {
  id: string;
  userId: string;
  name: string;
  itemsDetail: string;
  totalQuantity: number;
  amount: number;
  time: string;
  date: string;
  status: string;
  accountLocked: boolean;
  accountBlocked: boolean;
}

const ServeOrdersPage = () => {
  const navigate = useNavigate();
  const [searchQuery, setSearchQuery] = useState("");
  const [orders, setOrders] = useState<Order[]>([]);
  const [isLoading, setIsLoading] = useState(false);
  const [hasSearched, setHasSearched] = useState(false);
  const [searchError, setSearchError] = useState<string | null>(null);
  const [errorMessage, setErrorMessage] = useState<string | null>(null);
  const [isStaffDataLoaded, setIsStaffDataLoaded] = useState(false);
  
  // Navigation sidebar states
  const [isSidebarOpen, setIsSidebarOpen] = useState(false);
  const [isDesktopView, setIsDesktopView] = useState(false);
  
  // Session management states
  const [, setStaffName] = useState("Server Staff");
  const [staffId, setStaffId] = useState("N/A");
  
  // Toast notification states
  const [showToast, setShowToast] = useState(false);
  const [toastMessage, setToastMessage] = useState("");
  
  // Inactivity timeout tracking - 60 minutes in milliseconds
  const INACTIVITY_TIMEOUT = 60 * 60 * 1000;
  const inactivityTimerRef = useRef<number | null>(null);
  
  // Prevent multiple simultaneous requests
  const searchInProgressRef = useRef(false);

  // Configure axios base URL and default settings
  const api = axios.create({
    baseURL: config.apiUrl,
    withCredentials: true,
  });

  // Function to reset the inactivity timer
  const resetInactivityTimer = () => {
    if (inactivityTimerRef.current) {
      window.clearTimeout(inactivityTimerRef.current);
    }

    inactivityTimerRef.current = window.setTimeout(() => {
      console.log("Server staff inactive for 60 minutes - logging out");
      handleLogout();
    }, INACTIVITY_TIMEOUT);
  };

  // Set up inactivity tracking
  useEffect(() => {
    if (staffId && staffId !== "N/A") {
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
  }, [staffId]);

  // Handle storage changes (concurrent login detection)
  useEffect(() => {
    const handleStorageChange = (e: StorageEvent) => {
      if (e.key === "staffName" || e.key === "staffId" || e.key === "sessionToken") {
        if ((e.key === "staffName" || e.key === "staffId") && e.newValue !== null) {
          const storedId = localStorage.getItem("staffId");
          if (storedId && storedId !== staffId) {
            showSuccessToast("Your session has expired because you logged in elsewhere.");
            setTimeout(() => handleLogout(), 2000);
          }
        }
      }
    };

    window.addEventListener("storage", handleStorageChange);
    return () => window.removeEventListener("storage", handleStorageChange);
  }, [staffId]);

  // Toast notification effect
  useEffect(() => {
    let toastTimer: number;
    if (showToast) {
      toastTimer = window.setTimeout(() => setShowToast(false), 3000);
    }
    return () => clearTimeout(toastTimer);
  }, [showToast]);

  // Show success toast function
  const showSuccessToast = (message: string) => {
    setToastMessage(message);
    setShowToast(true);
  };

  // Navigation functions with inactivity reset
  const navigateToDashboard = () => {
    navigate("/ServerDashboard");
    resetInactivityTimer();
  };

  const navigateToOrders = () => {
    resetInactivityTimer();
  };

  const navigateToMenu = () => {
    navigate("/menu");
    resetInactivityTimer();
  };

  // Fetch staff data from API using serverDetails endpoint with session validation
  const fetchStaffData = async () => {
    if (isLoading) return; // Prevent concurrent requests
    
    try {
      const response = await api.get(config.serverDetailsUrl.replace(config.apiUrl, ''));
      
      // Check for session token validation
      if (response.data.sessionToken && response.data.sessionToken !== localStorage.getItem("sessionToken")) {
        showSuccessToast("Your session has been invalidated by another login.");
        setTimeout(() => handleLogout(), 2000);
        return;
      }
      
      // Update state with fresh data
      setStaffName(response.data.name);
      setStaffId(response.data.id.toString());
      
      // Update localStorage with latest data
      localStorage.setItem("staffName", response.data.name);
      localStorage.setItem("staffId", response.data.id.toString());
      
      setIsStaffDataLoaded(true);
      resetInactivityTimer();
      
    } catch (error) {
      console.error("Failed to fetch staff data:", error);
      if (axios.isAxiosError(error) && error.response?.status === 401) {
        showSuccessToast("Your session has expired. Redirecting to login...");
        setTimeout(() => handleLogout(), 2000);
      }
      setIsStaffDataLoaded(false);
    }
  };

  // Handle logout with session cleanup
  const handleLogout = async () => {
    try {
      await api.post(config.serverLogoutUrl.replace(config.apiUrl, ''));
      
      // Clear inactivity timer
      if (inactivityTimerRef.current) {
        window.clearTimeout(inactivityTimerRef.current);
      }
      
      // Clear user details from localStorage
      localStorage.removeItem("staffName");
      localStorage.removeItem("staffId");
      localStorage.removeItem("serverId");
      localStorage.removeItem("serverName");
      localStorage.removeItem("sessionToken");

      
      // Redirect to login page
      navigate("/ServerLogin");
      
    } catch (error) {
      console.error("Error logging out:", error);
      // Even if there's an error, proceed with client-side logout
      localStorage.clear();
      navigate("/ServerLogin");
    }
  };

  // Setup axios interceptors, check viewport size, and initialize session on mount
  useEffect(() => {
    const checkViewportSize = () => {
      setIsDesktopView(window.innerWidth >= 1000);
    };

    checkViewportSize();
    window.addEventListener("resize", checkViewportSize);
    
    // Initially set from localStorage as a fallback
    setStaffName(localStorage.getItem("staffName") || "Server Staff");
    setStaffId(localStorage.getItem("staffId") || "N/A");
    
    // Then fetch the latest data from the API
    fetchStaffData();

    // Setup axios interceptors
    const requestInterceptor = axios.interceptors.request.use(
      (config) => {
        console.log('Making request:', config.url);
        return config;
      },
      (error) => {
        console.error('Request error:', error);
        return Promise.reject(error);
      }
    );

    const responseInterceptor = axios.interceptors.response.use(
      (response) => {
        return response;
      },
      (error) => {
        console.error('Response error:', error);
        
        // Handle session expiration
        if (error.response?.status === 401) {
          showSuccessToast("Your session has expired. Redirecting to login...");
          setTimeout(() => handleLogout(), 2000);
          return Promise.reject(error);
        }
        
        // Handle specific error cases
        if (error.code === 'ECONNABORTED') {
          console.error('Request timeout');
        } else if (!error.response) {
          console.error('Network error');
        }
        
        return Promise.reject(error);
      }
    );

    // Cleanup function
    return () => {
      window.removeEventListener("resize", checkViewportSize);
      axios.interceptors.request.eject(requestInterceptor);
      axios.interceptors.response.eject(responseInterceptor);
    };
  }, []);

  // Poll for session validation periodically
  useEffect(() => {
    let refreshInterval: number | undefined;
    if (staffId !== "N/A" && isStaffDataLoaded) {
      refreshInterval = window.setInterval(() => {
        fetchStaffData();
      }, 120000); // 2 minutes
    }
    return () => {
      if (refreshInterval) clearInterval(refreshInterval);
    };
  }, [staffId, isStaffDataLoaded]);

  // Format date and time from ISO string
  const formatDateTime = (dateTimeString: string) => {
    if (!dateTimeString) return { date: "N/A", time: "N/A" };
    
    const date = new Date(dateTimeString);
    
    // Format date as YYYY-MM-DD
    const formattedDate = date.toISOString().split('T')[0];
    
    // Format time as HH:MM AM/PM
    const hours = date.getHours();
    const minutes = date.getMinutes();
    const ampm = hours >= 12 ? 'PM' : 'AM';
    const formattedHours = hours % 12 || 12; // Convert 0 to 12 for 12 AM
    const formattedMinutes = minutes < 10 ? `0${minutes}` : minutes;
    const formattedTime = `${formattedHours}:${formattedMinutes} ${ampm}`;
    
    return { date: formattedDate, time: formattedTime };
  };

  // Convert backend response to our Order interface
  const mapResponseToOrders = (response: CustomerOrdersResponse): Order[] => {
    if (!response.pendingOrders || response.pendingOrders.length === 0) {
      return [];
    }
    
    return response.pendingOrders.map(order => {
      const { date, time } = formatDateTime(order.orderDate);
      
      // Format all items in a detailed list
      let itemsDetail = "";
      let totalQuantity = 0;
      
      if (order.orderItems && order.orderItems.length > 0) {
        // Format as "1x Item Name, 2x Other Item" etc.
        itemsDetail = order.orderItems.map(item => 
          `${item.quantity}x ${item.menuItemName}`
        ).join(", ");
        
        // Calculate total quantity across all items
        totalQuantity = order.orderItems.reduce((sum, item) => sum + item.quantity, 0);
      }
      
      return {
        id: order.orderId.toString(),
        userId: response.customerId.toString(),
        name: response.customerName,
        itemsDetail: itemsDetail,
        totalQuantity: totalQuantity,
        amount: order.totalAmount,
        date: date,
        time: time,
        status: order.status.toLowerCase(),
        accountLocked: response.locked,
        accountBlocked: response.blocked
      };
    });
  };

  const handleSearch = async (retryCount = 0) => {
    if (!searchQuery.trim() || searchInProgressRef.current) return;
    
    // Check if staff data is loaded
    if (!isStaffDataLoaded) {
      setSearchError("Please wait while we load your session...");
      return;
    }
    
    searchInProgressRef.current = true;
    setIsLoading(true);
    setHasSearched(true);
    setSearchError(null);
    resetInactivityTimer(); // Reset timer on user activity
    
    try {
      const customerId = searchQuery.trim();
      console.log(`Searching for customer ID: ${customerId} (Attempt: ${retryCount + 1})`);
      
      const response = await api.get(config.getCustomerOrdersUrl(customerId).replace(config.apiUrl, ''), {
        timeout: 15000, // 15 second timeout
        headers: {
          'Cache-Control': 'no-cache',
          'Pragma': 'no-cache'
        }
      });
      
      // Check for session token validation in response
      if (response.data.sessionToken && response.data.sessionToken !== localStorage.getItem("sessionToken")) {
        showSuccessToast("Your session has been invalidated by another login.");
        setTimeout(() => handleLogout(), 2000);
        return;
      }
      
      console.log("API Response:", response.data);
      const mappedOrders = mapResponseToOrders(response.data);
      console.log("Mapped Orders:", mappedOrders);
      
      setOrders(mappedOrders);
      
      if (mappedOrders.length === 0) {
        setSearchError(`No pending orders found for customer ID: ${customerId}`);
      }
      
    } catch (error: any) {
      console.error("Failed to fetch orders:", error);
      
      // Handle session expiration
      if (error.response?.status === 401) {
        showSuccessToast("Your session has expired. Redirecting to login...");
        setTimeout(() => handleLogout(), 2000);
        return;
      }
      
      // Retry logic for authentication issues (excluding 401 which is handled above)
      if (error.response?.status === 403 && retryCount < 1) {
        console.log("Authentication issue detected, refreshing session and retrying...");
        try {
          await fetchStaffData(); // This might refresh the session
          if (isStaffDataLoaded) {
            console.log("Session refreshed, retrying search...");
            // Small delay before retry
            setTimeout(() => {
              searchInProgressRef.current = false;
              handleSearch(retryCount + 1);
            }, 1000);
            return;
          }
        } catch (retryError) {
          console.error("Session refresh failed:", retryError);
        }
      }
      
      // Handle different error types
      if (error.code === 'ECONNABORTED') {
        setSearchError("Request timed out. Please try again.");
      } else if (error.code === 'ERR_NETWORK') {
        setSearchError("Network error. Please check your connection and try again.");
      } else if (!error.response) {
        setSearchError("Unable to connect to server. Please try again.");
      } else if (error.response) {
        console.log("Error response:", error.response);
        
        if (error.response.status === 404) {
          setSearchError(`Customer with ID ${searchQuery} not found`);
        } else if (error.response.status === 403) {
          // If customer is blocked/locked but we still have their data
          if (error.response.data) {
            try {
              const mappedOrders = mapResponseToOrders(error.response.data);
              setOrders(mappedOrders);
              
              if (error.response.data.blocked) {
                setSearchError(`Customer account is blocked and cannot be served`);
              } else if (error.response.data.locked) {
                setSearchError(`Customer account is locked and cannot be served`);
              } else {
                setSearchError(`Access denied: ${error.response.data?.message || 'Customer may be blocked or locked'}`);
              }
            } catch (mappingError) {
              console.error("Error mapping response data:", mappingError);
              setSearchError(`Access denied: Customer may be blocked or locked`);
            }
          } else {
            setSearchError(`Access denied: ${error.response.data?.message || 'Customer may be blocked or locked'}`);
          }
        } else if (error.response.status >= 500) {
          setSearchError("Server error. Please try again later.");
        } else {
          setSearchError(`Error: ${error.response.data?.message || 'Failed to fetch orders'}`);
        }
      }
      
      // Clear orders if there was an error (except for blocked/locked cases where we might have data)
      if (!error.response?.data || error.response.status !== 403) {
        setOrders([]);
      }
      
    } finally {
      setIsLoading(false);
      searchInProgressRef.current = false;
    }
  };

  const handleServeOrder = async (orderId: string, customerId: string) => {
    resetInactivityTimer(); // Reset timer on user activity
    
    try {
      // Call the backend API to serve the order
      console.log(`Serving order ${orderId} for customer ${customerId}`);
      
      const response = await api.put(config.serveCustomerOrderUrl(customerId, orderId).replace(config.apiUrl, ''), {}, {
        timeout: 10000
      });
      
      // Check for session token validation in response
      if (response.data?.sessionToken && response.data.sessionToken !== localStorage.getItem("sessionToken")) {
        showSuccessToast("Your session has been invalidated by another login.");
        setTimeout(() => handleLogout(), 2000);
        return;
      }
      
      // Update the order status locally
      setOrders(orders.map(order => 
        order.id === orderId 
          ? { ...order, status: "served" } 
          : order
      ));
      
      // Show success message
      setErrorMessage("Order served successfully!");
      setTimeout(() => setErrorMessage(null), 3000);
      
    } catch (error: any) {
      console.error("Failed to update order status:", error);
      
      // Handle session expiration
      if (error.response?.status === 401) {
        showSuccessToast("Your session has expired. Redirecting to login...");
        setTimeout(() => handleLogout(), 2000);
        return;
      }
      
      // Set appropriate error message with styled notification
      if (error.response) {
        if (error.response.status === 403) {
          setErrorMessage("Cannot serve this order: Customer account is locked or blocked");
        } else if (error.response.status === 404) {
          setErrorMessage("Order or customer not found");
        } else {
          setErrorMessage(`Error: ${error.response.data?.message || 'Failed to serve order'}`);
        }
      } else if (error.code === 'ECONNABORTED') {
        setErrorMessage("Request timed out. Please try again.");
      } else {
        setErrorMessage("Network error. Please try again later.");
      }
      
      // Clear error message after 5 seconds
      setTimeout(() => setErrorMessage(null), 5000);
    }
  };

  const handleKeyPress = (e: React.KeyboardEvent) => {
    if (e.key === 'Enter') {
      handleSearch();
    }
  };

  // Render desktop side menu
  const renderSideMenu = () => (
    <div className="desktop-side-menu">
      <div className="desktop-logo-container">
        <img src={ecfigmalogo} alt="Evercare Logo" className="desktop-logo-img" />
      </div>
      <ul className="desktop-menu-items">
        <li className="desktop-menu-item" onClick={navigateToDashboard}>
          <span className="menu-icon">🏠</span>
          Dashboard
        </li>
        <li className="desktop-menu-item active">
          <span className="menu-icon">📋</span>
          Orders
        </li>
        <li className="desktop-menu-item" onClick={navigateToMenu}>
          <span className="menu-icon">🍽️</span>
          Menu
        </li>
      </ul>
      <button className="desktop-logout-button" onClick={handleLogout}>Logout</button>
    </div>
  );

  return (
    <div className={`dashboard-container ${isDesktopView ? "desktop-view" : ""}`}>
      {isDesktopView && renderSideMenu()}

      <ServerSideBar 
        isOpen={isSidebarOpen} 
        onClose={() => {
          setIsSidebarOpen(false);
          resetInactivityTimer();
        }}
        handleLogout={handleLogout}
        navigateToOrders={navigateToOrders}
        navigateToDashboard={navigateToDashboard}
        navigateToMenu={navigateToMenu}
        activeView="orders"
      />

      <div className={`dashboard-content ${isDesktopView ? "desktop-content" : ""}`}>
        <header className={`header ${isDesktopView ? "desktop-header" : ""}`}>
          {!isDesktopView && (
            <>
              <button 
                className="menu-button" 
                onClick={() => {
                  setIsSidebarOpen(true);
                  resetInactivityTimer();
                }}
              >
                <Menu size={32} />
              </button>
              <div className="logo-container-dashboard">
                <img src={ecfigmalogo} alt="Evercare Logo" className="logo-img" />
              </div>
            </>
          )}
          {isDesktopView && <h1 className="desktop-welcome">Orders Management</h1>}
        </header>

        {/* Error/Success Notification */}
        {errorMessage && (
          <div className={`error-notification ${errorMessage.includes('successfully') ? 'success' : ''}`}>
            <p>{errorMessage}</p>
          </div>
        )}

        {/* Loading indicator for staff data */}
        {!isStaffDataLoaded && (
          <div className="loading-staff-data">
            <p>Loading session...</p>
          </div>
        )}

        {/* Orders Content */}
        <div className="orders-container">
          <div className="search-container">
            <div className="search-input-wrapper">
              <input
                type="text"
                className="search-input"
                placeholder="Search by Customer ID..."
                value={searchQuery}
                onChange={(e) => setSearchQuery(e.target.value)}
                onKeyPress={handleKeyPress}
                disabled={!isStaffDataLoaded}
              />
              <button 
                className="search-button" 
                onClick={() => handleSearch(0)} 
                disabled={isLoading || !isStaffDataLoaded || searchInProgressRef.current}
              >
                {isLoading ? (
                  <div className="loading-spinner"></div>
                ) : (
                  <Search size={20} />
                )}
                <span>{isLoading ? 'Searching...' : 'Search'}</span>
              </button>
            </div>
          </div>

          {hasSearched && (
            <div className="orders-table-container">
              {searchError && (
                <div className="search-error">
                  <p>{searchError}</p>
                  {searchError.includes('Session expired') && (
                    <button 
                      className="retry-button"
                      onClick={() => window.location.reload()}
                    >
                      Refresh Page
                    </button>
                  )}
                </div>
              )}
              
              {orders.length > 0 ? (
                <table className="orders-table">
                  <thead>
                    <tr>
                      <th>User ID</th>
                      <th>Name</th>
                      <th>Items</th>
                      <th>Amount (₦)</th>
                      <th>Date/Time</th>
                      <th>Status</th>
                      <th>Action</th>
                    </tr>
                  </thead>
                  <tbody>
                    {orders.map((order) => (
                      <tr key={order.id} className={order.status === "served" ? "served-order" : ""}>
                        <td className="user-id-cell">
                          <div className="user-id-container">
                            {order.accountLocked ? (
                              <Lock 
                                size={18} 
                                className="lock-icon locked" 
                                aria-label="Account locked"
                              />
                            ) : (
                              <Unlock 
                                size={18} 
                                className="lock-icon unlocked" 
                                aria-label="Account unlocked"
                              />
                            )}
                            <span>{order.userId}</span>
                          </div>
                        </td>
                        <td>{order.name}</td>
                        <td>
                          {order.itemsDetail}
                          <div className="item-quantity">({order.totalQuantity})</div>
                        </td>
                        <td>₦{order.amount.toLocaleString()}</td>
                        <td className="date-time-cell">
                          <div className="date-time-container">
                            <div className="order-date">{order.date}</div>
                            <div className="order-time">{order.time}</div>
                          </div>
                        </td>
                        <td>
                          <span className={`status-badge ${order.status.toLowerCase()}`}>
                            {order.status}
                          </span>
                        </td>
                        <td>
                          {order.status.toLowerCase() === "pending" ? (
                            <button 
                              className="serve-button"
                              onClick={() => handleServeOrder(order.id, order.userId)}
                              disabled={order.accountLocked || order.accountBlocked}
                              title={order.accountLocked || order.accountBlocked ? 
                                "Cannot serve: Account is locked or blocked" : 
                                "Click to serve this order"
                              }
                            >
                              Serve
                            </button>
                          ) : (
                            <span className="served-text">Served</span>
                          )}
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              ) : (
                !searchError && hasSearched && !isLoading && (
                  <div className="no-orders-found">
                    <p>No orders found for "{searchQuery}"</p>
                  </div>
                )
              )}
            </div>
          )}
        </div>
      </div>

      {/* Toast Notification */}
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
    </div>
  );
};

export default ServeOrdersPage;