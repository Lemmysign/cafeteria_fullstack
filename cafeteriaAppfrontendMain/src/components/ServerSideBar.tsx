import { Home, FileText, Menu as MenuIcon, LogOut, X } from "lucide-react";

interface ServerSideBarProps {
  isOpen: boolean;
  onClose: () => void;
  handleLogout: () => void;
  navigateToDashboard: () => void;
  navigateToOrders: () => void;
  navigateToMenu: () => void;
  activeView: string;
}

const ServerSideBar: React.FC<ServerSideBarProps> = ({
  isOpen,
  onClose,
  handleLogout,
  navigateToDashboard,
  navigateToOrders,
  navigateToMenu,
  activeView
}) => {
  return (
    <div className={`sidebar-overlay ${isOpen ? "visible" : ""}`}>
      <div className="sidebar">
        <div className="sidebar-header">
          <button className="close-sidebar-button" onClick={onClose}>
            <X size={24} />
          </button>
        </div>
        <div className="sidebar-content">
          <ul className="sidebar-menu">
            <li 
              className={`sidebar-menu-item ${activeView === 'dashboard' ? 'active' : ''}`}
              onClick={() => {
                navigateToDashboard();
                onClose();
              }}
            >
              <Home size={20} className="sidebar-icon" />
              <span>Dashboard</span>
            </li>
            <li 
              className={`sidebar-menu-item ${window.location.pathname === '/orders' ? 'active' : ''}`}
              onClick={() => {
                navigateToOrders();
                onClose();
              }}
            >
              <FileText size={20} className="sidebar-icon" />
              <span>Orders</span>
            </li>
            <li 
              className={`sidebar-menu-item ${window.location.pathname === '/menu' ? 'active' : ''}`}
              onClick={() => {
                navigateToMenu();
                onClose();
              }}
            >
              <MenuIcon size={20} className="sidebar-icon" />
              <span>Menu</span>
            </li>
          </ul>
        </div>
        <div className="sidebar-footer">
          <button className="logout-button" onClick={handleLogout}>
            <LogOut size={20} className="logout-icon" />
            Logout
          </button>
        </div>
      </div>
    </div>
  );
};

export default ServerSideBar;