import React, { useState } from 'react';
import { X, UserPlus, Eye, EyeOff } from 'lucide-react';
import { config } from "../config/config"; // Import your config
import './ServerRegistrationOverlay.css';

interface ServerRegistrationOverlayProps {
  isOpen: boolean;
  onClose: () => void;
  onRegisterSuccess: () => void;
  apiInstance?: any;
  showToast?: (message: string) => void;
}

const ServerRegistrationOverlay: React.FC<ServerRegistrationOverlayProps> = ({
  isOpen,
  onClose,
  onRegisterSuccess,
  apiInstance,
  showToast
}) => {
  const [formData, setFormData] = useState({
    name: '',
    email: '',
    phone: '',
    password: ''
  });
  const [showPassword, setShowPassword] = useState(false);
  const [loading, setLoading] = useState(false);
  const [errors, setErrors] = useState<{ [key: string]: string }>({});

  const handleInputChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    const { name, value } = e.target;
    setFormData(prev => ({
      ...prev,
      [name]: value
    }));
    
    // Clear error when user starts typing
    if (errors[name]) {
      setErrors(prev => ({
        ...prev,
        [name]: ''
      }));
    }
  };

  const validateForm = () => {
    const newErrors: { [key: string]: string } = {};

    if (!formData.name.trim()) {
      newErrors.name = 'Server name is required';
    }

    if (!formData.email.trim()) {
      newErrors.email = 'Email is required';
    } else if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(formData.email)) {
      newErrors.email = 'Please enter a valid email address';
    }

    if (!formData.phone.trim()) {
      newErrors.phone = 'Phone number is required';
    } else if (!/^\d+$/.test(formData.phone.trim())) {
      newErrors.phone = 'Please enter numbers only';
    }

    if (!formData.password) {
      newErrors.password = 'Password is required';
    }

    setErrors(newErrors);
    return Object.keys(newErrors).length === 0;
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    
    if (!validateForm()) {
      return;
    }

    setLoading(true);

    try {
      // Map form data to match API expectations
      const requestData = {
        serverName: formData.name.trim(),
        serverEmail: formData.email.trim(),
        serverPhone: formData.phone.trim(),
        serverPassword: formData.password
      };

      let response;
      if (apiInstance) {
        // Using axios instance if provided
        response = await apiInstance.post('/admin/registerServer', requestData);
      } else {
        // Using fetch with the config URL
        const fetchResponse = await fetch(config.registerServerUrl, {
          method: 'POST',
          headers: {
            'Content-Type': 'application/json',
          },
          credentials: 'include',
          body: JSON.stringify(requestData)
        });

        if (!fetchResponse.ok) {
          const errorData = await fetchResponse.json().catch(() => ({}));
          throw new Error(errorData.message || 'Failed to register server');
        }

        const responseData = await fetchResponse.json();
        response = { data: responseData };
      }

      // Show success message
      const successMessage = typeof response.data === 'string' 
        ? response.data 
        : response.data.message || `Server registered successfully: ${formData.email}`;
      
      if (showToast) {
        showToast(successMessage);
      }

      // Reset form
      setFormData({
        name: '',
        email: '',
        phone: '',
        password: ''
      });
      setErrors({});
      
      onRegisterSuccess();
      
    } catch (err) {
      const errorMessage = err instanceof Error ? err.message : 'Failed to register server';
      setErrors({ submit: errorMessage });
      
      if (showToast) {
        showToast(errorMessage);
      }
    } finally {
      setLoading(false);
    }
  };

  const handleClose = () => {
    if (!loading) {
      // Reset form when closing
      setFormData({
        name: '',
        email: '',
        phone: '',
        password: ''
      });
      setErrors({});
      setShowPassword(false);
      onClose();
    }
  };

  if (!isOpen) return null;

  return (
    <div className="sro-overlay">
      <div className="sro-modal">
        <div className="sro-header">
          <div className="sro-title">
            <UserPlus size={24} />
            <h2>Register New Server</h2>
          </div>
          <button 
            className="sro-close-btn" 
            onClick={handleClose}
            disabled={loading}
          >
            <X size={24} />
          </button>
        </div>

        <form onSubmit={handleSubmit} className="sro-form">
          <div className="sro-form-group">
            <label htmlFor="serverName" className="sro-label">
              Server Name *
            </label>
            <input
              type="text"
              id="serverName"
              name="name"
              value={formData.name}
              onChange={handleInputChange}
              className={`sro-input ${errors.name ? 'error' : ''}`}
              placeholder="Enter server's full name"
              disabled={loading}
            />
            {errors.name && <span className="sro-error">{errors.name}</span>}
          </div>

          <div className="sro-form-group">
            <label htmlFor="serverEmail" className="sro-label">
              Email Address *
            </label>
            <input
              type="email"
              id="serverEmail"
              name="email"
              value={formData.email}
              onChange={handleInputChange}
              className={`sro-input ${errors.email ? 'error' : ''}`}
              placeholder="Enter server's email address"
              disabled={loading}
            />
            {errors.email && <span className="sro-error">{errors.email}</span>}
          </div>

          <div className="sro-form-group">
            <label htmlFor="serverPhone" className="sro-label">
              Phone Number *
            </label>
            <input
              type="tel"
              id="serverPhone"
              name="phone"
              value={formData.phone}
              onChange={handleInputChange}
              className={`sro-input ${errors.phone ? 'error' : ''}`}
              placeholder="Enter phone number (numbers only)"
              disabled={loading}
            />
            {errors.phone && <span className="sro-error">{errors.phone}</span>}
          </div>

          <div className="sro-form-group">
            <label htmlFor="serverPassword" className="sro-label">
              Password *
            </label>
            <div className="sro-password-wrapper">
              <input
                type={showPassword ? "text" : "password"}
                id="serverPassword"
                name="password"
                value={formData.password}
                onChange={handleInputChange}
                className={`sro-input ${errors.password ? 'error' : ''}`}
                placeholder="Enter password"
                disabled={loading}
              />
              <button
                type="button"
                className="sro-password-toggle"
                onClick={() => setShowPassword(!showPassword)}
                disabled={loading}
              >
                {showPassword ? <EyeOff size={20} /> : <Eye size={20} />}
              </button>
            </div>
            {errors.password && <span className="sro-error">{errors.password}</span>}
          </div>

          {errors.submit && (
            <div className="sro-submit-error">
              {errors.submit}
            </div>
          )}

          <div className="sro-form-actions">
            <button
              type="button"
              className="sro-cancel-btn"
              onClick={handleClose}
              disabled={loading}
            >
              Cancel
            </button>
            <button
              type="submit"
              className="sro-submit-btn"
              disabled={loading}
            >
              {loading ? (
                <>
                  <div className="sro-spinner"></div>
                  Registering...
                </>
              ) : (
                <>
                  <UserPlus size={18} />
                  Register Server
                </>
              )}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
};

export default ServerRegistrationOverlay;