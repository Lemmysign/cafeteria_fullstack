import React from 'react';
import { X } from "lucide-react";
import './ContactUs.css';

interface ContactOverlayProps {
  isOpen: boolean;
  onClose: () => void;
}

const ContactUs: React.FC<ContactOverlayProps> = ({ isOpen, onClose }) => {
  if (!isOpen) return null;

  // This handler ensures we're actually clicking the overlay (background)
  // and not any of its children
  const handleOutsideClick = (e: React.MouseEvent) => {
    if (e.target === e.currentTarget) {
      onClose();
    }
  };

  // Define a separate handler for the close button to ensure it works
  const handleCloseButtonClick = (e: React.MouseEvent) => {
    e.stopPropagation(); // Prevent event from bubbling up to parent elements
    onClose();
  };

  return (
    <div className="overlay" onClick={handleOutsideClick}>
      <div className="contact-container">
        <div className="contact-card">
          <div className="close-btn" onClick={handleCloseButtonClick}>
            <X size={20} />
          </div>
          
          <h1 className="contact-header">Contact Us</h1>
          
          <div className="contact-section">
            <h2>Email</h2>
            <div className="contact-item">
              <span className="icon email-icon"></span>
              <a href="mailto:Servicedesk@evercare.ng">Servicedesk@evercare.ng</a>
            </div>
            <div className="contact-item">
              <span className="icon email-icon"></span>
              <a href="mailto:ItSupport@evercare.ng">ItSupport@evercare.ng</a>
            </div>
          </div>
          
          <div className="contact-section">
            <h2>Official Phone Line</h2>
            <div className="contact-item">
              <span className="icon phone-icon"></span>
              <p>2500 or 2501</p>
            </div>
          </div>
          
      {/* 
<div className="contact-section">
  <h2>Direct Contact</h2>
  <div className="contact-person">
    <h3>Lemuel</h3>
    <div className="contact-item">
      <span className="icon email-icon"></span>
      <a href="mailto:lemuel.inneh@evercare.ng">lemuel.inneh@evercare.ng</a>
    </div>
    <div className="contact-item">
      <span className="icon phone-icon"></span>
      <a href="tel:08158626636">08158626636</a>
    </div>
  </div>
</div>
*/}

        </div>
      </div>
    </div>
  );
};

export default ContactUs;