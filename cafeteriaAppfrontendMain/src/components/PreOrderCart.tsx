import { MenuItemDTO } from './MenuApiService';

export interface PreOrderItem {
  menuItemId: number;
  name: string;
  price: number;
  quantity: number;
  total: number;
}

export interface Order {
  id: number;
  items: PreOrderItem[];
  date: string;
  time: string;
  status: 'pending' | 'served' | 'cancelled';
  totalAmount: number;
}

const STORAGE_KEY = 'evercare_pre_orders';
const PENDING_ORDERS_KEY = 'evercare_pending_orders';

const PreOrderCart = {
  // Get all pre-orders
  getPreOrders: (): Order[] => {
    const ordersJson = localStorage.getItem(STORAGE_KEY);
    return ordersJson ? JSON.parse(ordersJson) : [];
  },

  // Get pending orders
  getPendingOrders: () => {
    const ordersJson = localStorage.getItem(PENDING_ORDERS_KEY);
    return ordersJson ? JSON.parse(ordersJson) : [];
  },

  // Create a new order
  createOrder: (items: PreOrderItem[]): Order => {
    const now = new Date();
    const newOrder: Order = {
      id: Date.now(),
      items,
      date: now.toLocaleDateString(),
      time: now.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' }),
      status: 'pending',
      totalAmount: items.reduce((total, item) => total + item.total, 0)
    };

    // Get existing orders and add new one
    const orders = PreOrderCart.getPreOrders();
    orders.push(newOrder);
    
    // Save to localStorage
    localStorage.setItem(STORAGE_KEY, JSON.stringify(orders));
    
    return newOrder;
  },

  // Update order status
  updateOrderStatus: (orderId: number, status: 'pending' | 'served' | 'cancelled'): Order | null => {
    const orders = PreOrderCart.getPreOrders();
    const orderIndex = orders.findIndex(order => order.id === orderId);
    
    if (orderIndex === -1) return null;
    
    // Update status
    orders[orderIndex].status = status;
    
    // Save to localStorage
    localStorage.setItem(STORAGE_KEY, JSON.stringify(orders));
    
    return orders[orderIndex];
  },

  // Get a specific order by ID
  getOrderById: (orderId: number): Order | null => {
    const orders = PreOrderCart.getPreOrders();
    return orders.find(order => order.id === orderId) || null;
  },

  // Convert menu item to pre-order item
  convertToPreOrderItem: (menuItem: MenuItemDTO, quantity: number): PreOrderItem => {
    return {
      menuItemId: menuItem.id,
      name: menuItem.name,
      price: menuItem.price,
      quantity,
      total: menuItem.price * quantity
    };
  }
};

export default PreOrderCart;