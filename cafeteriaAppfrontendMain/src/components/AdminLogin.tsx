import { useState } from "react";
import { useNavigate } from "react-router-dom";
import axios from "axios";
import { config } from "../config/config";
import ecfigmalogo from "./ecfigmalogo.png";
import "./AdminDashboard.css";

interface LoginProps {
  onRegisterClick: () => void;
  onForgotPasswordClick: () => void;
}

const AdminLogin = ({ onForgotPasswordClick }: LoginProps) => {
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [showPassword, setShowPassword] = useState(false);
  const [errorMessage, setErrorMessage] = useState("");
  const navigate = useNavigate();

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setErrorMessage("");

    try {
      const response = await axios.post(
        config.adminLoginUrl,
        new URLSearchParams({ email, password }),
        {
          headers: { "Content-Type": "application/x-www-form-urlencoded" },
          withCredentials: true,
        }
      );

      if (response.status === 200) {
        const { name, id } = response.data;

        localStorage.setItem("adminName", name);
        localStorage.setItem("adminId", id.toString());
       
        navigate("/AdminDashboard");
      }
    } catch (error: any) {
      if (error.response) {
        const errorData = error.response.data;

        if (typeof errorData === "string") {
          setErrorMessage(errorData);
        } else if (errorData && errorData.error) {
          setErrorMessage(errorData.error);
        } else {
          setErrorMessage("An unknown error occurred.");
        }
      } else {
        setErrorMessage("Network error. Please try again.");
      }
    }
  };

  return (
    <div className="admin-auth-wrapper">
      <div className="admin-brand-logo-section">
        <img src={ecfigmalogo} alt="Evercare Logo" className="admin-brand-logo-image" />
      </div>

      <div className="admin-auth-form-container">
        <div className="admin-auth-header-section">
          <h1>Welcome!</h1>
          <p>Sign in as an Admin</p>
        </div>

        <form onSubmit={handleSubmit}>
          <div className="admin-input-field-group">
            <label htmlFor="email">Email Address</label>
            <input
              type="email"
              id="email"
              placeholder="Enter email address"
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              required
            />
          </div>

          <div className="admin-input-field-group">
            <label htmlFor="password">Password</label>
            <div className="admin-password-field-wrapper">
              <input
                type={showPassword ? "text" : "password"}
                id="password"
                placeholder="Enter password"
                value={password}
                onChange={(e) => setPassword(e.target.value)}
                required
              />
              <button
                type="button"
                className="admin-password-visibility-toggle"
                onClick={() => setShowPassword(!showPassword)}
              >
                {showPassword ? "🙈" : "👁"}
              </button>
            </div>
          </div>

          <div className="admin-password-recovery-link">
            <span className="admin-clickable-text-link" onClick={onForgotPasswordClick}>
              Forgot Password?
            </span>
          </div>

          {errorMessage && <div className="admin-auth-error-display">{errorMessage}</div>}

          <button type="submit" className="admin-primary-auth-button">Sign in</button>
        </form>
      </div>
    </div>
  );
};

export default AdminLogin;