import { useState, useEffect, useRef } from "react";
import { useNavigate } from "react-router-dom";
import axios from "axios";
import './AdminDashboard.css';
import { config } from "../config/config";
import AdminSideBar from "./AdminSideBar";
import StaffManagement from './StaffManagement';
import KitchenManagement from './KitchenManagement';
import Statistics from './Statistics';
import { Menu, Users, ShoppingCart, DollarSign, CheckCircle, X } from "lucide-react";
import ecfigmalogo from "./ecfigmalogo.png";

interface AdminDashboardProps {
  initialView?: string;
}

const AdminDashboard: React.FC<AdminDashboardProps> = ({ initialView = "dashboard" }) => {
  const [adminName, setAdminName] = useState<string>("");
  const [adminId, setAdminId] = useState<string>("");
  const [sidebarOpen, setSidebarOpen] = useState(false);
  const [activeView, setActiveView] = useState(initialView);
  const [totalCustomers, setTotalCustomers] = useState<number>(0);
  const [totalOrdersToday, setTotalOrdersToday] = useState<number>(0);
  const [transactionsToday, setTransactionsToday] = useState<number>(0);
  const [loading, setLoading] = useState(true);
  const [adminLoading, setAdminLoading] = useState(true);
  
  // Toast notification states
  const [showToast, setShowToast] = useState(false);
  const [toastMessage, setToastMessage] = useState("");
  
  // Session management states
  const [isLoading, setIsLoading] = useState(false);
  const [isLoggingOut, setIsLoggingOut] = useState(false);
  
  const navigate = useNavigate();

  // Inactivity timeout tracking - 60 minutes in milliseconds
  const INACTIVITY_TIMEOUT = 60 * 60 * 1000;
  const inactivityTimerRef = useRef<number | null>(null);
  const lastActivityRef = useRef<number>(Date.now());

  // Configure axios instance with credentials
  const api = axios.create({
    baseURL: config.apiUrl,
    withCredentials: true,
  });

  // Function to reset the inactivity timer
  const resetInactivityTimer = () => {
    // Prevent resetting timer if already logging out
    if (isLoggingOut) return;

    const now = Date.now();
    lastActivityRef.current = now;

    if (inactivityTimerRef.current) {
      window.clearTimeout(inactivityTimerRef.current);
    }

    inactivityTimerRef.current = window.setTimeout(() => {
      // Double-check if user was active recently (prevent race conditions)
      const timeSinceLastActivity = Date.now() - lastActivityRef.current;
      if (timeSinceLastActivity >= INACTIVITY_TIMEOUT - 1000) { // 1 second buffer
        console.log("Admin inactive for 60 minutes - logging out");
        showSuccessToast("Your session has expired due to inactivity.");
        setTimeout(() => handleLogout(), 2000);
      } else {
        // If user was active recently, reset timer again
        resetInactivityTimer();
      }
    }, INACTIVITY_TIMEOUT);
  };

  // Set up inactivity tracking
  useEffect(() => {
    if (adminId && adminId !== "N/A" && !isLoggingOut) {
      resetInactivityTimer();

      const activityEvents = [
        "mousedown", "mousemove", "keypress",
        "scroll", "touchstart", "click",
      ];

      // Throttle activity tracking to prevent excessive timer resets
      let throttleTimeout: number | null = null;
      const handleUserActivity = () => {
        if (throttleTimeout || isLoggingOut) return;
        
        throttleTimeout = window.setTimeout(() => {
          resetInactivityTimer();
          throttleTimeout = null;
        }, 5000); // Only reset timer once every 5 seconds max
      };

      activityEvents.forEach(eventName => {
        document.addEventListener(eventName, handleUserActivity, { passive: true });
      });

      return () => {
        if (inactivityTimerRef.current) {
          window.clearTimeout(inactivityTimerRef.current);
        }
        if (throttleTimeout) {
          window.clearTimeout(throttleTimeout);
        }

        activityEvents.forEach(eventName => {
          document.removeEventListener(eventName, handleUserActivity);
        });
      };
    }
  }, [adminId, isLoggingOut]);

  // Handle storage changes (concurrent login detection) - simplified
  useEffect(() => {
    if (isLoggingOut) return;

    const handleStorageChange = (e: StorageEvent) => {
      if (e.key === "adminId" && e.newValue !== null && e.newValue !== adminId) {
        showSuccessToast("Your session has expired because you logged in elsewhere.");
        setTimeout(() => handleLogout(), 2000);
      }
    };

    window.addEventListener("storage", handleStorageChange);
    return () => window.removeEventListener("storage", handleStorageChange);
  }, [adminId, isLoggingOut]);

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

  // Create authenticated API instance
  const createAuthenticatedApi = () => {
    return axios.create({
      baseURL: config.apiUrl,
      withCredentials: true,
      headers: {
        'Content-Type': 'application/json',
      }
    });
  };

  useEffect(() => {
    // Initialize admin details from localStorage
    setAdminName(localStorage.getItem("adminName") || "");
    setAdminId(localStorage.getItem("adminId") || "");
    
    fetchAdminDetails();
    fetchDashboardData();
  }, []);

  // Reduced polling frequency and added checks
  useEffect(() => {
    let refreshInterval: number | undefined;
    if (adminId !== "N/A" && adminId !== "" && !isLoggingOut) {
      refreshInterval = window.setInterval(() => {
        if (!isLoggingOut) {
          fetchAdminDetails();
          fetchDashboardData();
        }
      }, 300000); // Check every 5 minutes instead of 2
    }
    return () => {
      if (refreshInterval) clearInterval(refreshInterval);
    };
  }, [adminId, isLoggingOut]);

  const fetchAdminDetails = async () => {
    if (isLoading || isLoggingOut) return;
    
    try {
      setAdminLoading(true);
      setIsLoading(true);
      
      const response = await api.get(config.adminDetailsUrl.replace(config.apiUrl, ''), {
        withCredentials: true,
        timeout: 10000, // 10 second timeout
      });
      
      // Only check session token if it exists in response
      if (response.data.sessionToken) {
        const storedToken = localStorage.getItem("adminSessionToken");
        if (storedToken && response.data.sessionToken !== storedToken) {
          showSuccessToast("Your session has been invalidated by another login.");
          setTimeout(() => handleLogout(), 2000);
          return;
        }
      }
      
      // Update admin details
      if (response.data) {
        const name = response.data.name || response.data.adminName || "";
        const id = response.data.id || response.data.adminId || "";
        
        setAdminName(name);
        setAdminId(id);
        
        // Update localStorage
        localStorage.setItem("adminName", name);
        localStorage.setItem("adminId", id);
        
        // Store session token if provided
        if (response.data.sessionToken) {
          localStorage.setItem("adminSessionToken", response.data.sessionToken);
        }
      }
      
    } catch (error) {
      console.error("Error fetching admin details:", error);
      
      // Only logout on 401/403 errors, not network errors
      if (axios.isAxiosError(error) && (error.response?.status === 401 || error.response?.status === 403)) {
        showSuccessToast("Your session has expired. Redirecting to login...");
        setTimeout(() => handleLogout(), 2000);
        return;
      }
      
      // For other errors, use localStorage fallback
      const storedAdminName = localStorage.getItem("adminName");
      const storedAdminId = localStorage.getItem("adminId");
      
      if (storedAdminName && storedAdminId) {
        setAdminName(storedAdminName);
        setAdminId(storedAdminId);
      }
      
    } finally {
      setAdminLoading(false);
      setIsLoading(false);
    }
  };

  const fetchDashboardData = async () => {
    if (isLoggingOut) return;

    try {
      setLoading(true);
      
      // Fetch all data concurrently with timeout
      const [customersResponse, ordersResponse, transactionsResponse] = await Promise.all([
        api.get(config.totalCustomerCountUrl.replace(config.apiUrl, ''), {
          withCredentials: true,
          timeout: 10000,
        }),
        api.get(config.getTotalOrdersTodayUrl.replace(config.apiUrl, ''), {
          withCredentials: true,
          timeout: 10000,
        }),
        api.get(config.transactionDailyCountUrl.replace(config.apiUrl, ''), {
          withCredentials: true,
          timeout: 10000,
        }),
      ]);

      setTotalCustomers(customersResponse.data);
      setTotalOrdersToday(ordersResponse.data);
      setTransactionsToday(transactionsResponse.data);

    } catch (error) {
      console.error("Error fetching dashboard data:", error);
      
      // Only logout on authentication errors
      if (axios.isAxiosError(error) && (error.response?.status === 401 || error.response?.status === 403)) {
        showSuccessToast("Your session has expired. Redirecting to login...");
        setTimeout(() => handleLogout(), 2000);
        return;
      }
      
      // For other errors, just show a toast but don't logout
      showSuccessToast("Failed to load some dashboard data. Please try refreshing.");
    } finally {
      setLoading(false);
    }
  };

  const handleLogout = async () => {
    if (isLoggingOut) return;
    
    setIsLoggingOut(true);
    
    try {
      // Clear the inactivity timer
      if (inactivityTimerRef.current) {
        window.clearTimeout(inactivityTimerRef.current);
      }
      
      // Call logout API with timeout
      await api.post(config.adminLogoutUrl.replace(config.apiUrl, ''), {}, { 
        withCredentials: true,
        timeout: 5000, // 5 second timeout
      });
      
    } catch (error) {
      console.error("Logout error:", error);
    } finally {
      // Always clear localStorage and redirect, even if API fails
      Object.keys(localStorage).forEach(key => {
        if (key.startsWith('admin') || key.includes('admin') || key.includes('session')) {
          localStorage.removeItem(key);
        }
      });
      
      navigate("/AdminLogin");
    }
  };

  // Navigation functions - removed resetInactivityTimer calls as they're handled by user activity
  const navigateToDashboard = () => {
    setActiveView("dashboard");
  };

  const navigateToStaff = () => {
    setActiveView("staff");
  };

  const navigateToServers = () => {
    setActiveView("servers");
  };

  const navigateToStatistics = () => {
    setActiveView("statistics");
  };

  const renderDashboardCards = () => {
    if (loading) {
      return (
        <div className="admin-loading-container-small">
          <div className="admin-loading-spinner-small"></div>
          <p>Loading...</p>
        </div>
      );
    }

    return (
      <div className="admin-dashboard-cards">
        <div className="admin-dashboard-card">
          <div className="admin-card-icon">
            <Users size={20} />
          </div>
          <div className="admin-card-content">
            <h3>Total Customers</h3>
            <p className="admin-card-number">{totalCustomers.toLocaleString()}</p>
          </div>
        </div>

        <div className="admin-dashboard-card">
          <div className="admin-card-icon">
            <ShoppingCart size={20} />
          </div>
          <div className="admin-card-content">
            <h3>Orders Today</h3>
            <p className="admin-card-number">{totalOrdersToday.toLocaleString()}</p>
          </div>
        </div>

        <div className="admin-dashboard-card">
          <div className="admin-card-icon">
            <DollarSign size={20} />
          </div>
          <div className="admin-card-content">
            <h3>Transactions Today</h3>
            <p className="admin-card-number">{transactionsToday.toLocaleString()}</p>
          </div>
        </div>
      </div>
    );
  };

  const renderDashboardContent = () => {
    return (
      <div className="admin-dashboard-main-content">
        <div className="admin-dashboard-cards-container">
          {renderDashboardCards()}
        </div>
        
        <div className="admin-welcome-message">
          <h2>Welcome to Admin Dashboard</h2>
          <p>Manage your restaurant operations from here.</p>
        </div>
      </div>
    );
  };

  const getPageTitle = () => {
    switch (activeView) {
      case "dashboard":
        return "Admin Dashboard";
      case "staff":
        return "Staff Management";
      case "servers":
        return "Kitchen Management";
      case "statistics":
        return "Statistics & Reports";
      default:
        return "Admin Dashboard";
    }
  };

  const renderContent = () => {
    switch (activeView) {
      case "dashboard":
        return renderDashboardContent();
      case "staff":
        return (
          <StaffManagement 
            resetInactivityTimer={resetInactivityTimer}
            apiInstance={createAuthenticatedApi()}
            showToast={showSuccessToast}
          />
        );
      case "servers":
        return (
          <KitchenManagement 
            resetInactivityTimer={resetInactivityTimer}
            apiInstance={createAuthenticatedApi()}
            showToast={showSuccessToast}
          />
        );
      case "statistics":
        return (
          <Statistics 
            resetInactivityTimer={resetInactivityTimer}
            apiInstance={createAuthenticatedApi()}
            showToast={showSuccessToast}
          />
        );
      default:
        return renderDashboardContent();
    }
  };

  // Show loading state while fetching admin details
  if (adminLoading) {
    return (
      <div className="admin-loading-container">
        <div className="admin-loading-spinner"></div>
        <p>Loading admin details...</p>
      </div>
    );
  }

  return (
    <div className="admin-dashboard-container">
      <AdminSideBar
        isOpen={sidebarOpen}
        onClose={() => setSidebarOpen(false)}
        handleLogout={handleLogout}
        navigateToDashboard={navigateToDashboard}
        navigateToStaff={navigateToStaff}
        navigateToServers={navigateToServers}
        navigateToStatistics={navigateToStatistics}
        activeView={activeView}
        logo={ecfigmalogo}
      />

      <div className="admin-main-content">
        <div className="admin-main-header">
          <div className="admin-header-left">
            <button
              className="admin-menu-button admin-mobile-only"
              onClick={() => setSidebarOpen(true)}
            >
              <Menu size={24} />
            </button>
            <div className="admin-page-title">
              <h1>{getPageTitle()}</h1>
            </div>
          </div>
          
          <div className="admin-header-right admin-mobile-only">
            <div className="admin-evercare-logo-mobile">
              <img src={ecfigmalogo} alt="Evercare Logo" />
            </div>
          </div>
        </div>

        {activeView === "dashboard" && (
          <div className="admin-welcome-section">
            <span>Welcome, {adminName || "Admin"} • ID: {adminId || "N/A"}</span>
          </div>
        )}

        <div className="admin-content">
          {renderContent()}
        </div>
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
    </div>
  );
};

export default AdminDashboard;