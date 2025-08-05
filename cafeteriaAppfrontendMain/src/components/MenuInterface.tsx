import React, { useState, useEffect } from 'react';
import './MenuInterface.css';
import MenuApiService, { MenuItemDTO } from './MenuApiService';

interface MenuInterfaceProps {
  onAddToCart: (foodItem: string, quantity: number) => void;
  type: 'staff' | 'alacarte';
}

const MenuInterface: React.FC<MenuInterfaceProps> = ({ onAddToCart, type }) => {
  const [selectedItem, setSelectedItem] = useState<string>('');
  const [selectedQuantity, setSelectedQuantity] = useState<number | null>(null);
  const [showItemOverlay, setShowItemOverlay] = useState<boolean>(false);
  const [showQuantityOverlay, setShowQuantityOverlay] = useState<boolean>(false);
  const [menuItems, setMenuItems] = useState<MenuItemDTO[]>([]); 
  const [loading, setLoading] = useState<boolean>(true);
  const [error, setError] = useState<string | null>(null);

  // Constants for category names
  const STAFF_MENU_CATEGORY = "STAFFMENU";
  const ALACARTE_CATEGORY = "ALACARTE";

  // Load menu items based on type
  useEffect(() => {
    const fetchMenuItems = async () => {
      try {
        setLoading(true);
        const categoryName = type === 'staff' ? STAFF_MENU_CATEGORY : ALACARTE_CATEGORY;
        const response = await MenuApiService.getMenuItemsByCategory(categoryName);
        setMenuItems(response.content);
        setError(null);
      } catch (err) {
        console.error('Error fetching menu items:', err);
        setError('Failed to load menu items. Please try again later.');
      } finally {
        setLoading(false);
      }
    };

    fetchMenuItems();
  }, [type]);

  const handleAddToCart = () => {
    if (selectedItem && selectedQuantity) {
      onAddToCart(selectedItem, selectedQuantity);
      setSelectedItem('');
      setSelectedQuantity(null);
    }
  };

  const handleItemSelect = (option: string) => {
    setSelectedItem(option);
    setShowItemOverlay(false);
  };

  const handleQuantitySelect = (quantity: number) => {
    setSelectedQuantity(quantity);
    setShowQuantityOverlay(false);
  };

  const getSelectionLabel = () => {
    return type === 'staff' ? 'Select Voucher' : 'Select Alacarte';
  };

  const getOverlayHeader = () => {
    return type === 'staff' ? 'Select Food Item' : 'Select Alacarte Item';
  };

  // Format menu item display text
  const formatItemText = (item: MenuItemDTO): string => {
    return `${item.name}${item.price ? ` - N${item.price}` : ''}`;
  };

  // Generate options from API data
  const foodOptions = menuItems.map(item => formatItemText(item));

  const quantityOptions = Array.from({ length: 10 }, (_, i) => i + 1);

  return (
    <div className="menu-interface-container">
      <div className="form-group">
        <label htmlFor="item-select">{getSelectionLabel()}</label>
        <div className="select-field" onClick={() => setShowItemOverlay(true)}>
          {selectedItem || 'Choose an option'}
          <span className="dropdown-arrow"></span>
        </div>
      </div>

      <div className="form-group">
        <label htmlFor="quantity-select">Select Quantity</label>
        <div className="select-field" onClick={() => setShowQuantityOverlay(true)}>
          {selectedQuantity !== null ? selectedQuantity : 'Select'}
          <span className="dropdown-arrow"></span>
        </div>
      </div>

      <button 
        className="add-to-cart-button"
        onClick={handleAddToCart}
        disabled={!selectedItem || !selectedQuantity}
      >
        Add to Cart
      </button>

      {/* Loading and error messages */}
      {loading && <div className="loading-indicator">Loading menu items...</div>}
      {error && <div className="error-message">{error}</div>}

      {showItemOverlay && (
        <div className="overlay" onClick={() => setShowItemOverlay(false)}>
          <div className="overlay-content" onClick={(e) => e.stopPropagation()}>
            <div className="overlay-header">
              <h3>{getOverlayHeader()}</h3>
              <button className="close-button" onClick={() => setShowItemOverlay(false)}>
                ×
              </button>
            </div>
            <div className="option-list">
              {foodOptions.length > 0 ? (
                foodOptions.map((option, index) => (
                  <div key={index} className="option-item" onClick={() => handleItemSelect(option)}>
                    <span>
                      {option.includes(' - ') ? (
                        <>
                          {option.split(' - ')[0]} - <strong>{option.split(' - ')[1]}</strong>
                        </>
                      ) : (
                        option
                      )}
                    </span>
                    <div className={`check-button ${selectedItem === option ? 'selected' : ''}`}>
                      {selectedItem === option && <span className="check-mark">✓</span>}
                    </div>
                  </div>
                ))
              ) : !loading && (
                <div className="no-items-message">No menu items available</div>
              )}
            </div>
          </div>
        </div>
      )}

      {showQuantityOverlay && (
        <div className="overlay" onClick={() => setShowQuantityOverlay(false)}>
          <div className="overlay-content" onClick={(e) => e.stopPropagation()}>
            <div className="overlay-header">
              <h3>Select Quantity</h3>
              <button className="close-button" onClick={() => setShowQuantityOverlay(false)}>
                ×
              </button>
            </div>
            <div className="option-list">
              {quantityOptions.map((quantity, index) => (
                <div key={index} className="option-item" onClick={() => handleQuantitySelect(quantity)}>
                  <span>{quantity}</span>
                  <div className={`check-button ${selectedQuantity === quantity ? 'selected' : ''}`}>
                    {selectedQuantity === quantity && <span className="check-mark">✓</span>}
                  </div>
                </div>
              ))}
            </div>
          </div>
        </div>
      )}
    </div>
  );
};

export default MenuInterface;