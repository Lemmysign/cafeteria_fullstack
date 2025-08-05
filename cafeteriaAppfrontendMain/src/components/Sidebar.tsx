import { CreditCard, Lock, Send, Mail, LogOut, X } from "lucide-react";

interface SidebarProps {
  isOpen: boolean;
  onClose: () => void;
  handleLogout: () => void;
  onTransferClick: () => void;
  onContactClick: () => void;
  onLockClick: () => void;
  onHistoryClick: () => void;
  onPreOrderClick: () => void;
  isDesktopView: boolean;
}

const Sidebar: React.FC<SidebarProps> = ({
  isOpen,
  onClose,
  handleLogout,
  onTransferClick,
  onContactClick,
  onLockClick,
  //onHistoryClick,
  onPreOrderClick,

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
            <li className="sidebar-menu-item" onClick={() => {
              onPreOrderClick();
              onClose();
            }}>
              <CreditCard size={20} className="sidebar-icon" />
              <span>Pre-Order</span>
            </li>
            <li className="sidebar-menu-item" onClick={() => {
              onLockClick();
              onClose();
            }}>
              <Lock size={20} className="sidebar-icon" />
              <span>Lock/Unlock</span>
            </li>
            <li className="sidebar-menu-item" onClick={() => {
              onTransferClick();
              onClose();
            }}>
              <Send size={20} className="sidebar-icon" />
              <span>Transfer</span>
            </li>
           {/* <li className="sidebar-menu-item" onClick={() => {
              onHistoryClick();
              onClose();
            }}>
              <History size={20} className="sidebar-icon" />
              <span>Purchase History</span>
            </li>*/}
            <li className="sidebar-menu-item" onClick={() => {
              onContactClick();
              onClose();
            }}>
              <Mail size={20} className="sidebar-icon" />
              <span>Contact Us</span>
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

export default Sidebar;