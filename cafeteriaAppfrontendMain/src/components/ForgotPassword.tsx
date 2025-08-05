import { useState, useEffect } from "react";
import { useNavigate, useLocation } from "react-router-dom";
import axios from "axios";
import "./forgotpassword.css"; // Import external styles
import ecfigmalogo from "./ecfigmalogo.png"; // Import the image
import { IoArrowBack } from "react-icons/io5"; // Import back icon
import { config } from "../config/config";

const ForgotPassword: React.FC = () => {
  const [email, setEmail] = useState("");
  const [message, setMessage] = useState("");
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(false);
  const [previousPage, setPreviousPage] = useState("/"); // Default to main login
  const navigate = useNavigate(); // Hook for navigation
  const location = useLocation(); // To access URL state

  // Check if there's a referrer in the state when component mounts
  useEffect(() => {
    if (location.state && location.state.from) {
      setPreviousPage(location.state.from);
    } else {
      // Try to check the referrer path
      const referrer = document.referrer;
      if (referrer.includes("/ServerLogin")) {
        setPreviousPage("/ServerLogin");
      }
    }
  }, [location]);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setMessage("");
    setError("");
    setLoading(true);

    try {
      const response = await axios.post(config.forgotPasswordUrl, {
        email,
      });

      setMessage(response.data.message);
    } catch (err: any) {
      setError(err.response?.data?.error || "Something went wrong");
    } finally {
      setLoading(false);
    }
  };

  const goBack = () => {
    navigate(previousPage);
  };

  return (
    <div className="forgot-password-container">
      <div 
        className={`back-button ${loading ? 'disabled' : ''}`}
        onClick={!loading ? goBack : undefined}
      >
        <IoArrowBack className="back-icon" /> 
        <span>Back to {previousPage === "/ServerLogin" ? "Server Login" : "Login"}</span>
      </div>

      <div className="forgot-password-box">
        <div className="logo-container">
          <img src={ecfigmalogo} alt="Evercare Logo" className="logo-img" />
        </div>
        
        <h2>Forgot Your Password?</h2>
        <p>Enter your email below, and we'll send you a reset link.</p>

        <form onSubmit={handleSubmit}>
          <label>Email Address</label>
          <input
            type="email"
            value={email}
            onChange={(e) => setEmail(e.target.value)}
            placeholder="Enter your email"
            required
            className="input-field"
            disabled={loading}
          />

          <button 
            type="submit" 
            className={`submit-btn ${loading ? 'loading' : ''}`}
            disabled={loading}
            style={loading ? { display: 'flex', alignItems: 'center', justifyContent: 'center' } : {}}
          >
            {loading ? (
              <>
                <span className="spinner"></span>
                Sending...
              </>
            ) : (
              'Send Reset Link'
            )}
          </button>
        </form>

        {message && <p className="success-message">{message}</p>}
        {error && <p className="error-message">{error}</p>}
      </div>
    </div>
  );
};

export default ForgotPassword;