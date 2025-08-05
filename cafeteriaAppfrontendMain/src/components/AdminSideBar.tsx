import { Home, Users, ChefHat, BarChart3, LogOut, X } from "lucide-react";

interface AdminSideBarProps {
  isOpen: boolean;
  onClose: () => void;
  handleLogout: () => void;
  navigateToDashboard: () => void;
  navigateToStaff: () => void;
  navigateToServers: () => void;
  navigateToStatistics: () => void;
  activeView: string;
  logo: string;
}

const AdminSideBar: React.FC<AdminSideBarProps> = ({
  isOpen,
  onClose,
  handleLogout,
  navigateToDashboard,
  navigateToStaff,
  navigateToServers,
  navigateToStatistics,
  activeView,
  logo
}) => {
  return (
    <>
      {/* Mobile Overlay */}
      <div className={`admin-sidebar-overlay ${isOpen ? "visible" : ""}`} onClick={onClose}></div>
      
      {/* Sidebar */}
      <div className={`admin-sidebar ${isOpen ? "mobile-open" : ""}`}>
        {/* Logo Section - Desktop Only */}
        <div className="admin-sidebar-logo-section admin-desktop-only">
          <div className="admin-evercare-logo-sidebar">
            <img src={logo} alt="Evercare Logo" />
          </div>
        </div>

        <div className="admin-sidebar-header">
          <div className="admin-sidebar-logo">
            <span>Admin Panel</span>
          </div>
          <button className="admin-close-sidebar-button admin-mobile-only" onClick={onClose}>
            <X size={28} />
          </button>
        </div>
        
        <div className="admin-sidebar-content">
          <ul className="admin-sidebar-menu">
            <li 
              className={`admin-sidebar-menu-item ${activeView === 'dashboard' ? 'active' : ''}`}
              onClick={() => {
                navigateToDashboard();
                onClose();
              }}
            >
              <Home size={20} className="admin-sidebar-icon" />
              <span>Dashboard</span>
            </li>
            <li 
              className={`admin-sidebar-menu-item ${activeView === 'staff' ? 'active' : ''}`}
              onClick={() => {
                navigateToStaff();
                onClose();
              }}
            >
              <Users size={20} className="admin-sidebar-icon" />
              <span>Staff</span>
            </li>
            <li 
              className={`admin-sidebar-menu-item ${activeView === 'servers' ? 'active' : ''}`}
              onClick={() => {
                navigateToServers();
                onClose();
              }}
            >
              <ChefHat size={20} className="admin-sidebar-icon" />
              <span>Kitchen</span>
            </li>
            <li 
              className={`admin-sidebar-menu-item ${activeView === 'statistics' ? 'active' : ''}`}
              onClick={() => {
                navigateToStatistics();
                onClose();
              }}
            >
              <BarChart3 size={20} className="admin-sidebar-icon" />
              <span>Statistics</span>
            </li>
          </ul>
        </div>
        
        <div className="admin-sidebar-footer">
          <button className="admin-logout-button" onClick={handleLogout}>
            <LogOut size={18} className="admin-logout-icon" />
            Logout
          </button>
        </div>
      </div>
    </>
  );
};

export default AdminSideBar;