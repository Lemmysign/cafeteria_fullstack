import { MenuItemDTO } from './MenuApiService';

export interface CartItem {
  menuItemId: number;
  name: string;
  price: number;
  quantity: number;
  total: number;
}

export class CartService {
  private static readonly CART_STORAGE_KEY = 'food_purchase';

  // Get cart items from local storage
  static getCartItems(): CartItem[] {
    const cartJson = localStorage.getItem(this.CART_STORAGE_KEY);
    return cartJson ? JSON.parse(cartJson) : [];
  }

  // Save cart items to local storage
  static saveCartItems(items: CartItem[]): void {
    localStorage.setItem(this.CART_STORAGE_KEY, JSON.stringify(items));
  }

  // Add item to cart
  static addToCart(menuItem: MenuItemDTO, quantity: number): CartItem[] {
    const cart = this.getCartItems();

    // Check if item already exists in cart
    const existingItemIndex = cart.findIndex(item => item.menuItemId === menuItem.id);

    if (existingItemIndex >= 0) {
      // Update existing item quantity
      cart[existingItemIndex].quantity += quantity;
      cart[existingItemIndex].total = cart[existingItemIndex].price * cart[existingItemIndex].quantity;
    } else {
      // Add new item to cart
      cart.push({
        menuItemId: menuItem.id,
        name: menuItem.name,
        price: menuItem.price,
        quantity: quantity,
        total: menuItem.price * quantity,
      });
    }

    // Save updated cart
    this.saveCartItems(cart);
    return cart;
  }

  // Remove item from cart
  static removeFromCart(menuItemId: number): CartItem[] {
    let cart = this.getCartItems();
    cart = cart.filter(item => item.menuItemId !== menuItemId);
    this.saveCartItems(cart);
    return cart;
  }

  // Update item quantity in cart
  static updateQuantity(menuItemId: number, quantity: number): CartItem[] {
    const cart = this.getCartItems();
    const itemIndex = cart.findIndex(item => item.menuItemId === menuItemId);

    if (itemIndex >= 0) {
      cart[itemIndex].quantity = quantity;
      cart[itemIndex].total = cart[itemIndex].price * quantity;
      this.saveCartItems(cart);
    }

    return cart;
  }

  // Clear cart
  static clearCart(): void {
    localStorage.removeItem(this.CART_STORAGE_KEY);
  }

  // Get cart total
  static getCartTotal(): number {
    const cart = this.getCartItems();
    return cart.reduce((total, item) => total + item.total, 0);
  }
}

export default CartService;
