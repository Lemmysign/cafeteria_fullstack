import axios from 'axios';
import { apiCache } from './api-cache-utility';
import { requestManager } from './request-manager';
import { perfTracker } from './performance-tracker';
import { config } from "../config/config";
// Set base URL for all API calls
const API_BASE_URL = config.menuUrl;

// Create axios instance
const apiClient = axios.create({
  baseURL: API_BASE_URL,
  withCredentials: true,
});

// Types
export interface MenuItemDTO {
  id: number;
  name: string;
  price: number;
  available: boolean;
  categoryId: number;
  categoryName: string;
  quantity: number;
}

export interface MenuCategoryDTO {
  id: number;
  name: string;
  menuItems: MenuItemDTO[];
}

export interface PageResponseDTO<T> {
  content: T[];
  pageNumber: number;
  pageSize: number;
  totalElements: number;
  totalPages: number;
  last: boolean;
}

// Cache TTL constants (in milliseconds)
const CACHE_TTL = {
  CATEGORIES: 10 * 60 * 1000, // 10 minutes
  MENU_ITEMS: 5 * 60 * 1000,  // 5 minutes
  STATIC_CONTENT: 30 * 60 * 1000, // 30 minutes
};

// Optimized Menu API Service
const MenuApiService = {
  /**
   * Get all menu categories with caching and request deduplication
   */
  getAllCategories: async (): Promise<MenuCategoryDTO[]> => {
    const key = 'menu_categories';
    
    return perfTracker.track('getAllCategories', () => {
      return requestManager.execute(key, () => {
        return apiCache.get(key, async () => {
          const response = await apiClient.get(config.getMenuCategoriesUrl);
          return response.data;
        }, CACHE_TTL.CATEGORIES);
      });
    });
  },

  /**
   * Get staff menu and alacarte menu with items
   */
  getStaffAndAlaCarteMenu: async (): Promise<MenuCategoryDTO[]> => {
    const key = 'staff_alacarte_menu';
    
    return perfTracker.track('getStaffAndAlaCarteMenu', () => {
      return requestManager.execute(key, () => {
        return apiCache.get(key, async () => {
          const response = await apiClient.get(config.categoriesUrl);
          return response.data;
        }, CACHE_TTL.MENU_ITEMS);
      });
    });
  },

  /**
   * Get menu items by category name
   */
  getMenuItemsByCategory: async (
    categoryName: string,
    page: number = 0,
    size: number = 30, 
    sort: string = 'name'
  ): Promise<PageResponseDTO<MenuItemDTO>> => {
    const key = `menu_items_category_${categoryName}_${page}_${size}_${sort}`;
    
    return perfTracker.track('getMenuItemsByCategory', () => {
      return requestManager.execute(key, () => {
        return apiCache.get(key, async () => {
          const response = await apiClient.get(`/categories/${categoryName}/items`, {
            params: { page, size, sort }
          });
          return response.data;
        }, CACHE_TTL.MENU_ITEMS);
      });
    });
  },

  /**
   * Get menu items by category ID
   */
  getMenuItemsByCategoryId: async (
    categoryId: number,
    page: number = 0,
    size: number = 30, 
    sort: string = 'name'
  ): Promise<PageResponseDTO<MenuItemDTO>> => {
    const key = `menu_items_categoryId_${categoryId}_${page}_${size}_${sort}`;
    
    return perfTracker.track('getMenuItemsByCategoryId', () => {
      return requestManager.execute(key, () => {
        return apiCache.get(key, async () => {
          const response = await apiClient.get(`/categories/id/${categoryId}/items`, {
            params: { page, size, sort }
          });
          return response.data;
        }, CACHE_TTL.MENU_ITEMS);
      });
    });
  },

  /**
   * Get all available menu items
   */
  getAllMenuItems: async (
    page: number = 0,
    size: number = 30, // Reduced from 70 to 20
    sort: string = 'name'
  ): Promise<PageResponseDTO<MenuItemDTO>> => {
    const key = `all_menu_items_${page}_${size}_${sort}`;
    
    return perfTracker.track('getAllMenuItems', () => {
      return requestManager.execute(key, () => {
        return apiCache.get(key, async () => {
          const response = await apiClient.get(config.getMenuItemUrl, {
            params: { page, size, sort }
          });
          return response.data;
        }, CACHE_TTL.MENU_ITEMS);
      });
    });
  },

  /**
   * Get menu item by ID
   */
  getMenuItemById: async (id: number): Promise<MenuItemDTO> => {
    const key = `menu_item_${id}`;
    
    return perfTracker.track('getMenuItemById', () => {
      return requestManager.execute(key, () => {
        return apiCache.get(key, async () => {
          const response = await apiClient.get(`/item/${id}`);
          return response.data;
        }, CACHE_TTL.MENU_ITEMS);
      });
    });
  },

  /**
   * Invalidate menu cache when necessary (e.g., after admin updates menu)
   */
  invalidateMenuCache: () => {
    apiCache.invalidateByPrefix('menu_');
    apiCache.invalidateByPrefix('all_menu_items');
  }
};

export default MenuApiService;