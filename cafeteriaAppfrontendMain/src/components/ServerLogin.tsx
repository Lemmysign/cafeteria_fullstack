import { useState } from "react";
import { useNavigate } from "react-router-dom";
import axios from "axios";
import { config } from "../config/config"; // Import your config

import ecfigmalogo from "./ecfigmalogo.png"; // Import the image
import "./Logo.css";

interface LoginProps {
  onRegisterClick: () => void;
  onForgotPasswordClick: () => void;
}

const ServerLogin = ({ onForgotPasswordClick }: LoginProps) => {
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
          config.serverLoginUrl,
          new URLSearchParams({ email, password }),
          {
            headers: { "Content-Type": "application/x-www-form-urlencoded" },
            withCredentials: true, // Ensures session cookie is sent along with the request
          }
      );

      if (response.status === 200) {
        const { name, id } = response.data;

        // Store in localStorage
        localStorage.setItem("serverName", name);
        localStorage.setItem("serverId", id.toString());
       
        // Navigate to the Server Dashboard
        navigate("/ServerDashboard");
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
      <div className="login-container">
        <div className="logo-container">
          <img src={ecfigmalogo} alt="Evercare Logo" className="logo-img" />
        </div>

        <div className="login-box">
          <div className="welcome-section">
            <h1>Welcome!</h1>
            <p>Sign in as an Attendant</p>
          </div>

          <form onSubmit={handleSubmit}>
            <div className="form-group">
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

            <div className="form-group">
              <label htmlFor="password">Password</label>
              <div className="password-input">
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
                    className="toggle-password"
                    onClick={() => setShowPassword(!showPassword)}
                >
                  {showPassword ? "🙈" : "👁"}
                </button>
              </div>
            </div>

            {/* Forgot Password Link */}
            <div className="forgot-password">
            <span className="text-link" onClick={onForgotPasswordClick}>
              Forgot Password?
            </span>
            </div>

            {/* Show error message if exists */}
            {errorMessage && <div className="error-message">{errorMessage}</div>}

            <button type="submit" className="sign-in-btn">Sign in</button>
          </form>

       
        </div>
      </div>
  );
};

export default ServerLogin;