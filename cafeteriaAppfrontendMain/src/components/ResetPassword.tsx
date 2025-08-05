import { useState, useEffect } from "react";
import { useNavigate, useSearchParams } from "react-router-dom";
import axios from "axios";
import "./ResetPassword.css"; // Import CSS file
import ecfigmalogo from "./ecfigmalogo.png"; // Import the image
import "./Logo.css"
import { config } from "../config/config";

const ResetPassword: React.FC = () => {
  const [newPassword, setNewPassword] = useState("");
  const [confirmPassword, setConfirmPassword] = useState("");
  const [message, setMessage] = useState("");
  const [error, setError] = useState("");
  const [token, setToken] = useState<string | null>(null);
  const [showNewPassword, setShowNewPassword] = useState(false);
  const [showConfirmPassword, setShowConfirmPassword] = useState(false);
  const navigate = useNavigate();
  const [searchParams] = useSearchParams();

  useEffect(() => {
    const tokenFromUrl = searchParams.get("token");
    if (tokenFromUrl) {
      setToken(tokenFromUrl);
    } else {
      setError("Invalid or expired token.");
    }
  }, [searchParams]);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setMessage("");
    setError("");

    if (newPassword !== confirmPassword) {
      setError("Passwords do not match.");
      return;
    }

    try {
      const response = await axios.post(config.resetPasswordUrl, {
        token,
        newPassword,
      });

      console.log("Response received:", response.data);
      
      setMessage(response.data.message);
      
      setTimeout(() => {
        if (response.data.message.includes("Server")) {
          console.log("Redirecting to ServerLogin");
          navigate("/ServerLogin");
        } else {
          console.log("Redirecting to home/customer login");
          navigate("/");
        }
      }, 2000);
    } catch (err: any) {
      console.error("Error:", err);
      setError(err.response?.data?.error || "Something went wrong");
    }
  };

  return (
    <div className="reset-container">
      <div className="reset-box">
        <img src={ecfigmalogo} alt="Evercare Logo" className="logo-img" />
        <br />
        <h2>Reset Password</h2>
        <form onSubmit={handleSubmit}>
          <div className="form-group">
            <label>New Password</label>
            <div className="password-wrapper">
              <input
                type={showNewPassword ? "text" : "password"}
                value={newPassword}
                onChange={(e) => setNewPassword(e.target.value)}
                placeholder="Enter new password"
                required
              />
              <span className="toggle-password" onClick={() => setShowNewPassword(!showNewPassword)}>
                {showNewPassword ? "🙈" : "👁"}
              </span>
            </div>
          </div>

          <div className="form-group">
            <label>Confirm Password</label>
            <div className="password-wrapper">
              <input
                type={showConfirmPassword ? "text" : "password"}
                value={confirmPassword}
                onChange={(e) => setConfirmPassword(e.target.value)}
                placeholder="Confirm new password"
                required
              />
              <span className="toggle-password" onClick={() => setShowConfirmPassword(!showConfirmPassword)}>
                {showConfirmPassword ? "🙈" : "👁"}
              </span>
            </div>
          </div>

          <button type="submit" className="reset-btn">Reset Password</button>
        </form>

        {message && <p className="success-message">{message}</p>}
        {error && <p className="error-message">{error}</p>}
      </div>
    </div>
  );
};

export default ResetPassword;