import React, { useState, useEffect, useCallback, useMemo } from 'react';
import { ArrowLeft, Trash2, ShoppingBag, Clock, ChevronRight } from 'lucide-react';
import { useNavigate } from 'react-router-dom';
import MenuInterface from './MenuInterface';
import MenuApiService from './MenuApiService';
import OrderApiService, { OrderDTO } from './OrderApiService';
import './PreOrderPage.css';

// Cache utility class
class Cache {
  private static instance: Cache;
  private cache: Map<string, { data: any; timestamp: number; ttl: number }> = new Map();

  static getInstance(): Cache {
    if (!Cache.instance) {
      Cache.instance = new Cache();
    }
    return Cache.instance;
  }

  set(key: string, data: any, ttlMinutes: number = 5): void {
    const ttl = ttlMinutes * 60 * 1000; // Convert to milliseconds
    this.cache.set(key, {
      data,
      timestamp: Date.now(),
      ttl
    });
  }

  get(key: string): any | null {
    const cached = this.cache.get(key);
    if (!cached) return null;

    const isExpired = Date.now() - cached.timestamp > cached.ttl;
    if (isExpired) {
      this.cache.delete(key);
      return null;
    }

    return cached.data;
  }

  invalidate(key: string): void {
    this.cache.delete(key);
  }

  invalidatePattern(pattern: string): void {
    const keys = Array.from(this.cache.keys());
    keys.forEach(key => {
      if (key.includes(pattern)) {
        this.cache.delete(key);
      }
    });
  }

  clear(): void {
    this.cache.clear();
  }
}

// Define interface for cart item
interface CartItem {
  menuItemId: number;
  name: string;
  quantity: number;
  price: number;
}

interface PreOrderPageProps {
  isEmbedded?: boolean;
  onBack?: () => void;
}

// Cached API service wrapper
class CachedApiService {
  private static cache = Cache.getInstance();

  static async getMenuItems(category: string, forceRefresh: boolean = false): Promise<any> {
    const cacheKey = `menu_items_${category}`;
    
    if (!forceRefresh) {
      const cached = this.cache.get(cacheKey);
      if (cached) return cached;
    }

    try {
      const data = await MenuApiService.getMenuItemsByCategory(category);
      this.cache.set(cacheKey, data, 5); // Cache for 5 minutes
      return data;
    } catch (error) {
      // Return cached data if available, even if expired, as fallback
      const cached = this.cache.get(cacheKey);
      if (cached) return cached;
      throw error;
    }
  }

  static async getOrders(forceRefresh: boolean = false): Promise<OrderDTO[]> {
    const cacheKey = 'user_orders';
    
    if (!forceRefresh) {
      const cached = this.cache.get(cacheKey);
      if (cached) return cached;
    }

    try {
      const data = await OrderApiService.getMyOrders();
      this.cache.set(cacheKey, data, 2); // Cache for 2 minutes (orders change frequently)
      return data;
    } catch (error) {
      const cached = this.cache.get(cacheKey);
      if (cached) return cached;
      throw error;
    }
  }

  static async createOrder(orderItems: any[]): Promise<any> {
    const result = await OrderApiService.createOrder(orderItems);
    // Invalidate orders cache after creating new order
    this.cache.invalidate('user_orders');
    return result;
  }

  static async cancelOrder(orderId: number): Promise<any> {
    const result = await OrderApiService.cancelOrder(orderId);
    // Invalidate orders cache after canceling order
    this.cache.invalidate('user_orders');
    return result;
  }

  static invalidateMenuCache(): void {
    this.cache.invalidatePattern('menu_items_');
  }

  static invalidateOrdersCache(): void {
    this.cache.invalidate('user_orders');
  }
}

const PreOrderPage: React.FC<PreOrderPageProps> = ({ isEmbedded = false, onBack }) => {
  const navigate = useNavigate();
  const [selectedTab, setSelectedTab] = useState<'staff' | 'alacarte'>('staff');
  const [apiOrders, setApiOrders] = useState<OrderDTO[]>([]);
  const [selectedItems, setSelectedItems] = useState<CartItem[]>([]);
  const [showConfirmation, setShowConfirmation] = useState(false);
  const [toastMessage, setToastMessage] = useState('');
  const [showToast, setShowToast] = useState(false);
  const [cartOpen, setCartOpen] = useState(false);
  const [loading, setLoading] = useState(false);
  const [pageLoading, setPageLoading] = useState(true); // New state for page loading
  const [placingOrder, setPlacingOrder] = useState(false); // New state for place order button
  const [cancellingOrders, setCancellingOrders] = useState<Set<number>>(new Set()); // New state for cancel order buttons
  
  // Cache menu items in component state
  const [menuItemsCache, setMenuItemsCache] = useState<Map<string, any>>(new Map());

  // Memoized filter function for old orders
  const filterOldOrders = useCallback((orders: OrderDTO[]) => {
    const currentTime = new Date().getTime();
    const twentyFourHoursInMs = 24 * 60 * 60 * 1000;
    
    return orders.filter(order => {
      if (order.status === 'PENDING') {
        return true;
      }
      
      if (order.status === 'SERVED' || order.status === 'CANCELLED') {
        const orderTime = new Date(order.orderDate).getTime();
        return (currentTime - orderTime) <= twentyFourHoursInMs;
      }
      
      return true;
    });
  }, []);

  // Memoized filtered orders
  const filteredOrders = useMemo(() => {
    return filterOldOrders(apiOrders);
  }, [apiOrders, filterOldOrders]);

  // Memoized pending orders
  const pendingOrders = useMemo(() => {
    return filteredOrders.filter(order => order.status === 'PENDING');
  }, [filteredOrders]);

  // Memoized cart calculations
  const cartSummary = useMemo(() => {
    const totalAmount = selectedItems.reduce((total, item) => total + (item.price * item.quantity), 0);
    const itemsCount = selectedItems.reduce((total, item) => total + item.quantity, 0);
    
    return {
      totalAmount: totalAmount.toFixed(2),
      itemsCount
    };
  }, [selectedItems]);

  // Load orders with caching
  const fetchOrders = useCallback(async (forceRefresh: boolean = false) => {
    try {
      setLoading(true);
      const orders = await CachedApiService.getOrders(forceRefresh);
      setApiOrders(orders);
    } catch (error) {
      console.error('Error fetching orders:', error);
      showToastNotification('Failed to load orders. Please try again.');
    } finally {
      setLoading(false);
    }
  }, []);

  // Preload menu items for both categories
  const preloadMenuItems = useCallback(async () => {
    try {
      const [staffItems, alacarteItems] = await Promise.all([
        CachedApiService.getMenuItems("STAFFMENU"),
        CachedApiService.getMenuItems("ALACARTE")
      ]);

      setMenuItemsCache(prev => new Map([
        ...prev,
        ['STAFFMENU', staffItems],
        ['ALACARTE', alacarteItems]
      ]));
    } catch (error) {
      console.error('Error preloading menu items:', error);
    }
  }, []);

  // Initial load
  useEffect(() => {
    const initializeData = async () => {
      setPageLoading(true); // Start page loading
      try {
        await Promise.all([
          fetchOrders(),
          preloadMenuItems()
        ]);
      } finally {
        setPageLoading(false); // End page loading
      }
    };

    initializeData();
    
    // Set up cleanup interval for old orders
    const cleanupInterval = setInterval(() => {
      setApiOrders(prevOrders => filterOldOrders(prevOrders));
    }, 21600000); // 6 hours

    // Set up periodic refresh for orders (every 30 seconds)
    const refreshInterval = setInterval(() => {
      fetchOrders(true); // Force refresh
    }, 30000);

    return () => {
      clearInterval(cleanupInterval);
      clearInterval(refreshInterval);
    };
  }, [fetchOrders, preloadMenuItems, filterOldOrders]);

  // Auto-hide toast
  useEffect(() => {
    let toastTimer: number;
    if (showToast) {
      toastTimer = window.setTimeout(() => {
        setShowToast(false);
      }, 2000);
    }
    return () => {
      clearTimeout(toastTimer);
    };
  }, [showToast]);

  const handleTabChange = (tab: 'staff' | 'alacarte') => {
    setSelectedTab(tab);
  };

  const handleAddToCart = useCallback(async (itemName: string, quantity: number) => {
    try {
      const cleanName = itemName.includes(' - ') ? itemName.split(' - ')[0] : itemName;
      
      // Try to get from cache first
      let allItems: any[] = [];
      
      const staffItems = menuItemsCache.get('STAFFMENU');
      const alacarteItems = menuItemsCache.get('ALACARTE');
      
      if (staffItems && alacarteItems) {
        allItems = [...staffItems.content, ...alacarteItems.content];
      } else {
        // Fallback to API call if cache miss
        const [staffData, alacarteData] = await Promise.all([
          CachedApiService.getMenuItems("STAFFMENU"),
          CachedApiService.getMenuItems("ALACARTE")
        ]);
        allItems = [...staffData.content, ...alacarteData.content];
      }
      
      const menuItem = allItems.find(item => 
        item.name === cleanName || `${item.name} - N${item.price}` === itemName
      );
      
      if (!menuItem) {
        showToastNotification(`Could not find menu item: ${cleanName}`);
        return;
      }
      
      setSelectedItems(prev => [
        ...prev, 
        { 
          menuItemId: menuItem.id,
          name: menuItem.name, 
          quantity, 
          price: menuItem.price 
        }
      ]);
      
      setCartOpen(true);
      showToastNotification(`Added ${quantity}x ${menuItem.name} to pre-order`);
    } catch (error) {
      console.error('Error adding item to pre-order:', error);
      showToastNotification('Failed to add item to pre-order');
    }
  }, [menuItemsCache]);

  const removeSelectedItem = useCallback((index: number) => {
    setSelectedItems(prev => prev.filter((_, i) => i !== index));
  }, []);

  const handlePlaceOrder = useCallback(async () => {
    try {
      setPlacingOrder(true); // Start place order loading
      
      const orderItems = selectedItems.map(item => ({
        menuItemId: item.menuItemId,
        quantity: item.quantity
      }));
      
      await CachedApiService.createOrder(orderItems);
      
      setSelectedItems([]);
      setCartOpen(false);
      
      // Refresh orders with cache invalidation
      await fetchOrders(true);
      
      setShowConfirmation(true);
      setTimeout(() => setShowConfirmation(false), 2000);
      
      showToastNotification('Order placed successfully!');
    } catch (error: any) {
      if (error.response?.data?.error) {
        showToastNotification(`Failed to place order: ${error.response.data.error}`);
      } else {
        showToastNotification('Failed to place order. Please try again.');
      }
    } finally {
      setPlacingOrder(false); // End place order loading
    }
  }, [selectedItems, fetchOrders]);

  const handleCancelOrder = useCallback(async (orderId: number) => {
    try {
      setCancellingOrders(prev => new Set([...prev, orderId])); // Start cancel order loading
      await CachedApiService.cancelOrder(orderId);
      
      // Refresh orders with cache invalidation
      await fetchOrders(true);
      
      showToastNotification('Order cancelled successfully');
    } catch (error: any) {
      if (error.response?.data?.error) {
        showToastNotification(`Failed to cancel order: ${error.response.data.error}`);
      } else {
        showToastNotification('Failed to cancel order. Please try again.');
      }
    } finally {
      setCancellingOrders(prev => {
        const newSet = new Set(prev);
        newSet.delete(orderId);
        return newSet;
      }); // End cancel order loading
    }
  }, [fetchOrders]);

  const showToastNotification = useCallback((message: string) => {
    setToastMessage(message);
    setShowToast(true);
  }, []);

  const handleGoBack = useCallback(() => {
    if (isEmbedded && onBack) {
      onBack();
    } else {
      navigate('/CustomerDashboard');
    }
  }, [isEmbedded, onBack, navigate]);

  const toggleCart = useCallback(() => {
    setCartOpen(prev => !prev);
  }, []);

  // Memoized date formatters
  const formatDate = useCallback((dateString: string) => {
    return new Date(dateString).toLocaleDateString();
  }, []);

  const formatTime = useCallback((dateString: string) => {
    return new Date(dateString).toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' });
  }, []);

  // Show page loading spinner
  if (pageLoading) {
    return (
      <div className={`pre-order-container ${isEmbedded ? 'embedded' : ''}`}>
        <div className="page-loading-container">
          <div className="page-loading-spinner"></div>
          <p className="page-loading-text">Loading menu...</p>
        </div>
      </div>
    );
  }

  return (
    <div className={`pre-order-container ${isEmbedded ? 'embedded' : ''}`}>
      <div className="pre-order-header">
        <button className="back-button" onClick={handleGoBack} aria-label="Go back">
          <ArrowLeft size={22} />
        </button>
        <h1>Pre-Order Food</h1>
        <div className="cart-button-container">
          <button className="cart-button" onClick={toggleCart} aria-label="Toggle cart">
            <ShoppingBag size={22} />
            {selectedItems.length > 0 && <span className="cart-count">{cartSummary.itemsCount}</span>}
          </button>
        </div>
      </div>

      <div className="pre-order-content">
        <div className="tab-container">
          <div className="tab-navigation">
            <button
              className={`tab-button ${selectedTab === "staff" ? "active" : ""}`}
              onClick={() => handleTabChange("staff")}
            >
              Staff Menu
            </button>
            <button
              className={`tab-button ${selectedTab === "alacarte" ? "active" : ""}`}
              onClick={() => handleTabChange("alacarte")}
            >
              À la carte
            </button>
          </div>
        </div>

        <MenuInterface onAddToCart={handleAddToCart} type={selectedTab} />

        {/* Inline Cart - appears below MenuInterface */}
        <div className={`cart-sidebar ${cartOpen ? 'open' : ''}`}>
          <div className="cart-header">
            <h3>Your Order</h3>
            <button className="close-cart" onClick={toggleCart} aria-label="Close cart">
              <ArrowLeft size={20} />
            </button>
          </div>

          {selectedItems.length > 0 ? (
            <>
              <div className="cart-items">
                {selectedItems.map((item, index) => (
                  <div key={`${item.menuItemId}-${index}`} className="cart-item">
                    <div className="cart-item-info">
                      <div className="cart-item-name-quantity">
                        <span className="cart-item-quantity">{item.quantity}x</span>
                        <span className="cart-item-name">{item.name}</span>
                      </div>
                      <div className="cart-item-price">₦{(item.quantity * item.price).toFixed(2)}</div>
                    </div>
                    <button 
                      className="cart-item-remove" 
                      onClick={() => removeSelectedItem(index)}
                      aria-label="Remove item"
                    >
                      <Trash2 size={16} />
                    </button>
                  </div>
                ))}
              </div>
              <div className="cart-footer">
                <div className="cart-total">
                  <span>Total</span>
                  <span>₦{cartSummary.totalAmount}</span>
                </div>
                <button 
                  className="place-order-button" 
                  onClick={handlePlaceOrder}
                  disabled={placingOrder}
                >
                  {placingOrder ? (
                    <>
                      <span className="button-spinner"></span>
                      Processing...
                    </>
                  ) : (
                    'Place Order'
                  )}
                </button>
              </div>
            </>
          ) : (
            <div className="empty-cart">
              <ShoppingBag size={48} />
              <p>Your cart is empty</p>
              <p className="empty-cart-message">Add items from the menu to get started</p>
            </div>
          )}
        </div>

        {/* Order Confirmation */}
        {showConfirmation && (
          <div className="order-confirmation">
            <div className="order-confirmation-content">
              <div className="confirmation-icon">✓</div>
              <p>Your order has been placed successfully!</p>
            </div>
          </div>
        )}

        {/* Loading Indicator */}
        {loading && (
          <div className="loading-overlay">
            <div className="loading-spinner"></div>
          </div>
        )}

        {/* Recent Orders Section */}
        {pendingOrders.length > 0 && (
          <div className="recent-orders">
            <h3>Active Orders</h3>
            <div className="order-cards">
              {pendingOrders.map((order) => (
                <div key={order.orderId} className="order-card">
                  <div className="order-card-header">
                    <div className="order-info">
                      <Clock size={16} />
                      <span>{formatTime(order.orderDate)}, {formatDate(order.orderDate)}</span>
                    </div>
                    <span className={`status-badge ${order.status.toLowerCase()}`}>
                      {order.status}
                    </span>
                  </div>
                  <div className="order-card-body">
                    {order.orderItems.map((item, idx) => (
                      <div key={idx} className="order-item-detail">
                        <p className="order-item-name">{item.menuItemName}</p>
                        <div className="order-details">
                          <span className="order-quantity">x{item.quantity}</span>
                          <span className="order-amount">₦{item.subtotal.toFixed(2)}</span>
                        </div>
                      </div>
                    ))}
                  </div>
                  <div className="order-card-footer">
                    <div className="order-total">Total: ₦{order.totalAmount.toFixed(2)}</div>
                    {order.status === 'PENDING' && (
                      <button 
                        className="cancel-order-button"
                        onClick={() => handleCancelOrder(order.orderId)}
                        disabled={cancellingOrders.has(order.orderId)}
                      >
                        {cancellingOrders.has(order.orderId) ? (
                          <>
                            <span className="button-spinner"></span>
                            Cancelling...
                          </>
                        ) : (
                          'Cancel Order'
                        )}
                      </button>
                    )}
                  </div>
                </div>
              ))}
            </div>
          </div>
        )}

        {/* All Orders Section */}
        {filteredOrders.length > 0 && (
          <div className="all-orders-section">
            <div className="all-orders-header">
              <h3>Order History</h3>
              <button className="view-all-button">
                View All <ChevronRight size={16} />
              </button>
            </div>
            
            <div className="orders-table-container">
              <div className="orders-table-responsive">
                <table className="orders-table">
                  <thead>
                    <tr>
                      <th>No</th>
                      <th>Items</th>
                      <th>Total Amount</th>
                      <th>Date</th>
                      <th>Time</th>
                      <th>Status</th>
                      <th>Action</th>
                    </tr>
                  </thead>
                  <tbody>
                    {filteredOrders.map((order, index) => (
                      <tr key={order.orderId} className={`status-${order.status.toLowerCase()}`}>
                        <td>{index + 1}</td>
                        <td>
                          {order.orderItems.map(item => `${item.quantity}x ${item.menuItemName}`).join(', ')}
                        </td>
                        <td>₦{order.totalAmount.toFixed(2)}</td>
                        <td>{formatDate(order.orderDate)}</td>
                        <td>{formatTime(order.orderDate)}</td>
                        <td>
                          <span className={`status-badge ${order.status.toLowerCase()}`}>
                            {order.status}
                          </span>
                        </td>
                        <td>
                          {order.status === 'PENDING' && (
                            <button 
                              className="cancel-button-order"
                              onClick={() => handleCancelOrder(order.orderId)}
                              disabled={cancellingOrders.has(order.orderId)}
                            >
                              {cancellingOrders.has(order.orderId) ? (
                                <>
                                  <span className="button-spinner"></span>
                                  Cancelling...
                                </>
                              ) : (
                                'Cancel'
                              )}
                            </button>
                          )}
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            </div>
          </div>
        )}
      </div>

      {/* Toast Notification */}
      {showToast && (
        <div className="toast-notification-order">
          <div className="toast-content-order">
            <p>{toastMessage}</p>
          </div>
        </div>
      )}
    </div>
  );
};

export default PreOrderPage;