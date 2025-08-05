import { useState, useEffect, useRef } from "react";
import { Menu, X, CheckCircle } from "lucide-react";
import { useNavigate, useLocation } from "react-router-dom";
import axios from "axios";
import "./ServerDashboard.css";
import ecfigmalogo from "./ecfigmalogo.png";
import ServerSideBar from "./ServerSideBar";
import "./Sidebar.css";
import { config } from "../config/config";

// Interface for API response food items
interface FoodItem {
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


interface ServerDashboardProps {
  initialView?: string;
}

const ServerDashboard = ({ initialView = "dashboard" }: ServerDashboardProps) => {
  const navigate = useNavigate();
  const location = useLocation();
  const [isSidebarOpen, setIsSidebarOpen] = useState(false);
  const [isDesktopView, setIsDesktopView] = useState(false);
  const [isLoading, setIsLoading] = useState(false);

  // State to manage the active view within the dashboard
  const [activeView, setActiveView] = useState(initialView);

  // Sync activeView with route changes
  useEffect(() => {
    if (location.pathname === "/menu") {
      setActiveView("menu");
    } else if (location.pathname === "/ServerDashboard") {
      setActiveView("dashboard");
    }
  }, [location.pathname]);

  // Server staff details states
  const [staffName, setStaffName] = useState("Server Staff");
  const [staffId, setStaffId] = useState("N/A");

  // Order statistics
  const [totalOrdersToday, setTotalOrdersToday] = useState(0);
  const [serverOrdersToday, setServerOrdersToday] = useState(0);
  const [foodStats] = useState([
    { name: "Rice & Stew", percentage: 45, color: "#FF6384" },
    { name: "Jollof Rice", percentage: 30, color: "#36A2EB" },
    { name: "Pasta", percentage: 15, color: "#FFCE56" },
    { name: "Others", percentage: 10, color: "#4BC0C0" },
  ]);

  // Menu Management states - Updated to use API data
  const [foodItems, setFoodItems] = useState<FoodItem[]>([]);
  const [menuFilter, setMenuFilter] = useState("All");
  const [isLoadingFoods, setIsLoadingFoods] = useState(false);

  // Toast notification states
  const [showToast, setShowToast] = useState(false);
  const [toastMessage, setToastMessage] = useState("");

  // Inactivity timeout tracking - 60 minutes in milliseconds
  const INACTIVITY_TIMEOUT = 60 * 60 * 1000;
  const inactivityTimerRef = useRef<number | null>(null);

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
        "scroll", "touchstart", "click",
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

  // Navigation functions
  const navigateToOrders = () => {
    navigate("/orders");
    resetInactivityTimer();
  };

  const navigateToDashboard = () => {
    navigate("/ServerDashboard");
    resetInactivityTimer();
  };

  const navigateToMenu = () => {
    navigate("/menu");
    resetInactivityTimer();
  };

  // Fetch all food items from API
  const fetchAllFoods = async () => {
    setIsLoadingFoods(true);
    
    try {
      const response = await api.get(config.getAllFoodsUrl.replace(config.apiUrl, ''));
      setFoodItems(response.data);
      resetInactivityTimer();
    } catch (error) {
      console.error("Failed to fetch food items:", error);
      if (axios.isAxiosError(error) && error.response?.status === 401) {
        showSuccessToast("Your session has expired. Redirecting to login...");
        setTimeout(() => handleLogout(), 2000);
      } else {
        showSuccessToast("Failed to load menu items. Please try again.");
      }
    } finally {
      setIsLoadingFoods(false);
    }
  };

  // Fetch staff data from API
  const fetchStaffData = async () => {
    if (isLoading) return;
    setIsLoading(true);
    
    try {
      const response = await api.get(config.serverDetailsUrl.replace(config.apiUrl, ''));
      
      if (response.data.sessionToken && response.data.sessionToken !== localStorage.getItem("sessionToken")) {
        showSuccessToast("Your session has been invalidated by another login.");
        setTimeout(() => handleLogout(), 2000);
        return;
      }
      
      setStaffName(response.data.name);
      setStaffId(response.data.id.toString());
      
      localStorage.setItem("staffName", response.data.name);
      localStorage.setItem("staffId", response.data.id.toString());

      resetInactivityTimer();
    } catch (error) {
      console.error("Failed to fetch staff data:", error);
      if (axios.isAxiosError(error) && error.response?.status === 401) {
        showSuccessToast("Your session has expired. Redirecting to login...");
        setTimeout(() => handleLogout(), 2000);
      }
    } finally {
      setIsLoading(false);
    }
  };

  // Fetch order statistics
  const fetchOrderStatistics = async () => {
    try {
      const totalOrdersResponse = await api.get(config.getTotalOrdersTodayUrl.replace(config.apiUrl, ''));
      const serverOrdersResponse = await api.get(config.getTotalServedOrdersTodayUrl.replace(config.apiUrl, ''));
      
      setTotalOrdersToday(totalOrdersResponse.data);
      setServerOrdersToday(serverOrdersResponse.data);

      resetInactivityTimer();
      
    } catch (error) {
      console.error("Failed to fetch order statistics:", error);
      if (axios.isAxiosError(error) && error.response?.status === 401) {
        showSuccessToast("Your session has expired. Redirecting to login...");
        setTimeout(() => handleLogout(), 2000);
        return;
      }
      
      setTotalOrdersToday(157);
      setServerOrdersToday(42);
    }
  };

  // Load staff details and food items on component mount
  useEffect(() => {
    setStaffName(localStorage.getItem("staffName") || "Server Staff");
    setStaffId(localStorage.getItem("staffId") || "N/A");
    
    fetchStaffData();
    fetchOrderStatistics();
    fetchAllFoods();
  }, []);

  // Poll for updates periodically
  useEffect(() => {
    let refreshInterval: number | undefined;
    if (staffId !== "N/A") {
      refreshInterval = window.setInterval(() => {
        fetchStaffData();
        fetchOrderStatistics();
        if (activeView === "menu") {
          fetchAllFoods();
        }
      }, 120000);
    }
    return () => {
      if (refreshInterval) clearInterval(refreshInterval);
    };
  }, [staffId, activeView]);

  // Check viewport size
  useEffect(() => {
    const checkViewportSize = () => {
      setIsDesktopView(window.innerWidth >= 1000);
    };

    checkViewportSize();
    window.addEventListener("resize", checkViewportSize);

    return () => window.removeEventListener("resize", checkViewportSize);
  }, []);

  const handleLogout = async () => {
    try {
      await api.post(config.serverLogoutUrl.replace(config.apiUrl, ''));
      
      if (inactivityTimerRef.current) {
        window.clearTimeout(inactivityTimerRef.current);
      }
      
      // Clear relevant local storage
      Object.keys(localStorage).forEach(key => {
        if (key.startsWith('server') || key.startsWith('staff') || key.includes('customer') || key.includes('session')) {
            localStorage.removeItem(key);
        }
      });
      
      navigate("/ServerLogin");
      
    } catch (error) {
      console.error("Error logging out:", error);
      localStorage.clear();
      navigate("/ServerLogin");
    }
  };

  // Helper function to normalize meal type for filtering
  const normalizeMealType = (menuType: string): string => {
    const normalized = menuType.toUpperCase();
    if (normalized === 'BREAKFAST') return 'Breakfast';
    if (normalized === 'LUNCH') return 'Lunch';
    if (normalized === 'DINNER') return 'Dinner';
    return menuType;
  };

  // Toggle availability of a food item
  const handleToggleAvailability = async (foodId: number) => {
    try {
      await api.put(config.toggleFoodAvailabilityUrl(foodId).replace(config.apiUrl, ''));
      
      // Update local state
      setFoodItems(prevItems =>
        prevItems.map(item =>
          item.foodId === foodId ? { ...item, available: !item.available } : item
        )
      );
      
      showSuccessToast("Food availability updated successfully");
      resetInactivityTimer();
      
    } catch (error) {
      console.error("Failed to toggle food availability:", error);
      if (axios.isAxiosError(error) && error.response?.status === 401) {
        showSuccessToast("Your session has expired. Redirecting to login...");
        setTimeout(() => handleLogout(), 2000);
      } else {
        showSuccessToast("Failed to update availability. Please try again.");
      }
    }
  };

  // Render desktop side menu
  const renderSideMenu = () => (
    <div className="desktop-side-menu">
      <div className="desktop-logo-container">
        <img src={ecfigmalogo} alt="Evercare Logo" className="desktop-logo-img" />
      </div>
      <ul className="desktop-menu-items">
        <li className={`desktop-menu-item ${activeView === 'dashboard' ? 'active' : ''}`} onClick={navigateToDashboard}>
          <span className="menu-icon">🏠</span>
          Dashboard
        </li>
        <li className="desktop-menu-item" onClick={navigateToOrders}>
          <span className="menu-icon">📋</span>
          Orders
        </li>
        <li className={`desktop-menu-item ${activeView === 'menu' ? 'active' : ''}`} onClick={navigateToMenu}>
          <span className="menu-icon">🍽️</span>
          Menu
        </li>
      </ul>
      <button className="desktop-logout-button" onClick={handleLogout}>Logout</button>
    </div>
  );

  // Render pie chart
  const renderFoodPieChart = () => {
    const totalDegrees = 360;
    let startAngle = 0;
    
    return (
      <svg viewBox="0 0 100 100" className="pie-chart">
        {foodStats.map((item, index) => {
          const degrees = (item.percentage / 100) * totalDegrees;
          const endAngle = startAngle + degrees;
          const x1 = 50 + 40 * Math.cos(Math.PI * startAngle / 180);
          const y1 = 50 + 40 * Math.sin(Math.PI * startAngle / 180);
          const x2 = 50 + 40 * Math.cos(Math.PI * endAngle / 180);
          const y2 = 50 + 40 * Math.sin(Math.PI * endAngle / 180);
          const largeArcFlag = degrees > 180 ? 1 : 0;
          const path = `M 50 50 L ${x1} ${y1} A 40 40 0 ${largeArcFlag} 1 ${x2} ${y2} Z`;
          startAngle = endAngle;
          return <path key={index} d={path} fill={item.color} />;
        })}
      </svg>
    );
  };

  // Filter food items based on selected meal type
  const filteredFoodItems = foodItems.filter(item => {
    if (menuFilter === 'All') return true;
    return normalizeMealType(item.menuType.menuType) === menuFilter;
  });

  // Render Menu Management Page
  const renderMenuManagement = () => (
    <div className="menu-management-container">
      <h2>Menu Management</h2>
      
      <div className="menu-filters">
        <button 
          onClick={() => setMenuFilter('All')} 
          className={menuFilter === 'All' ? 'active-filter' : ''}
        >
          All ({foodItems.length})
        </button>
        <button 
          onClick={() => setMenuFilter('Breakfast')} 
          className={menuFilter === 'Breakfast' ? 'active-filter' : ''}
        >
          Breakfast ({foodItems.filter(item => normalizeMealType(item.menuType.menuType) === 'Breakfast').length})
        </button>
        <button 
          onClick={() => setMenuFilter('Lunch')} 
          className={menuFilter === 'Lunch' ? 'active-filter' : ''}
        >
          Lunch ({foodItems.filter(item => normalizeMealType(item.menuType.menuType) === 'Lunch').length})
        </button>
        <button 
          onClick={() => setMenuFilter('Dinner')} 
          className={menuFilter === 'Dinner' ? 'active-filter' : ''}
        >
          Dinner ({foodItems.filter(item => normalizeMealType(item.menuType.menuType) === 'Dinner').length})
        </button>
      </div>

      {isLoadingFoods ? (
        <div className="loading-container">
          <p>Loading menu items...</p>
        </div>
      ) : (
        <div className="table-container">
          <table>
            <thead>
              <tr>
                <th>No.</th>
                <th>Menu Item</th>
                <th>Meal Type</th>
                <th>Category</th>
                <th>Availability</th>
              </tr>
            </thead>
            <tbody>
              {filteredFoodItems.length === 0 ? (
                <tr>
                  <td colSpan={5} style={{ textAlign: 'center', padding: '20px' }}>
                    No menu items found
                  </td>
                </tr>
              ) : (
                filteredFoodItems.map((item, index) => (
                  <tr key={item.foodId}>
                    <td>{index + 1}</td>
                    <td>{item.foodName}</td>
                    <td>{normalizeMealType(item.menuType.menuType)}</td>
                    <td>{item.menuCategory.name}</td>
                    <td>
                      <label className={`availability-toggle ${item.available ? 'available' : 'unavailable'}`}>
                        <input 
                          type="checkbox" 
                          checked={item.available} 
                          onChange={() => handleToggleAvailability(item.foodId)} 
                        />
                        <span className="slider"></span>
                      </label>
                    </td>
                  </tr>
                ))
              )}
            </tbody>
          </table>
        </div>
      )}

      {!isLoadingFoods && (
        <div className="menu-summary">
          <p>
            Showing {filteredFoodItems.length} of {foodItems.length} items
            {menuFilter !== 'All' && ` in ${menuFilter}`}
          </p>
        </div>
      )}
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
        activeView={activeView}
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
          {isDesktopView && <h1 className="desktop-welcome">{activeView === 'dashboard' ? 'Dashboard' : ''}</h1>}
        </header>

        {activeView === 'dashboard' ? (
          <>
            <div className="user-info">
              <div className="greeting">
                <h2>
                  Hello, <span className="user-name">{staffName}</span>
                </h2>
                <p className="user-id">
                  ID: <span>{staffId}</span>
                </p>
              </div>
            </div>

            <div className="stats-container">
              <div className="stats-card">
                <div className="stats-icon">📊</div>
                <div className="stats-info">
                  <h3>Total Orders Today</h3>
                  <p className="stats-number">{totalOrdersToday}</p>
                </div>
              </div>
              <div className="stats-card">
                <div className="stats-icon">👨‍🍳</div>
                <div className="stats-info">
                  <h3>Served Orders Today</h3>
                  <p className="stats-number">{serverOrdersToday}</p>
                </div>
              </div>
            </div>

            <div className="pie-chart-container">
              <h2>Most Served Food Today</h2>
              <div className="pie-chart-wrapper">
                {renderFoodPieChart()}
                <div className="pie-chart-legend">
                  {foodStats.map((item, index) => (
                    <div key={index} className="legend-item">
                      <div className="legend-color" style={{ backgroundColor: item.color }}></div>
                      <span className="legend-label">{item.name}</span>
                      <span className="legend-percentage">{item.percentage}%</span>
                    </div>
                  ))}
                </div>
              </div>
            </div>
          </>
        ) : (
          renderMenuManagement()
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
    </div>
  );
};

export default ServerDashboard;