import { useState } from "react";
import "./Register.css"
import axios from "axios";
import ecfigmalogo from "./ecfigmalogo.png"; // Import the image
import "./Logo.css"
import { config } from "../config/config"; 

interface RegisterProps {
  onLoginClick: () => void;
  onRegisterSuccess?: () => void; // Optional callback for successful registration
}

const Register = ({ onLoginClick, onRegisterSuccess }: RegisterProps) => {
  const [formData, setFormData] = useState({
    name: "",
    id: "",
    email: "",
    phone: "",
    password: "",
  });
  const [showPassword, setShowPassword] = useState(false);
  const [emailError, setEmailError] = useState("");
  const [phoneError, setPhoneError] = useState("");
  const [isSubmitting, setIsSubmitting] = useState(false);
  const [registerError, setRegisterError] = useState("");
  const [registerSuccess, setRegisterSuccess] = useState("");

  const handleChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    const { name, value } = e.target;
  
    if (name === "phone" || name === "id") {
      // Ensure only digits are allowed for phone and id
      if (!/^\d*$/.test(value)) {
        return; // Ignore invalid characters
      }
    }
  
    if (name === "email") {
      setEmailError(value.includes("@evercare.ng") ? "" : "Email must contain '@evercare.ng'");
    }
  
    setFormData((prev) => ({ ...prev, [name]: value }));
  };
  

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setRegisterError("");
    setRegisterSuccess("");

    // Validate email
    if (!formData.email.includes("@evercare.ng")) {
      setEmailError("Email must contain '@evercare.ng'");
      return;
    }

    // Validate phone format
    if (formData.phone.trim() === "") {
      setPhoneError("Phone number is required");
      return;
    }

    try {
      setIsSubmitting(true);

      // Map form data to match the CustomerRegisterDTO expected by the backend
      const customerRegisterDTO = {
        name: formData.name,
        id: formData.id,
        email: formData.email,
        phone: formData.phone,
        password: formData.password,
      };

      // Send registration request to backend
      const response = await axios.post(config.registerUrl, customerRegisterDTO, {
        headers: {
          'Content-Type': 'application/json'
        },
        withCredentials: true // Ensure cookies/session are properly handled
      });

      console.log('Registration successful:', response.data);
      setRegisterSuccess("A verification link has been sent to your mail.");

      // Clear form after successful registration
      setFormData({
        name: "",
        id: "",
        email: "",
        phone: "",
        password: "",
      });

      // Call onRegisterSuccess callback if provided
      if (onRegisterSuccess) {
        onRegisterSuccess();
      }

    } catch (error) {
      console.error('Registration error:', error);
      if (axios.isAxiosError(error) && error.response) {
        setRegisterError(error.response.data || "Registration failed. Please try again.");
      } else {
        setRegisterError("Network error. Please check your connection and try again.");
      }
    } finally {
      setIsSubmitting(false);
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
          <p>Create an account to continue</p>
        </div>

        <form id="registration-form" onSubmit={handleSubmit}>
          <div className="form-group">
            <label htmlFor="name">Name</label>
            <input
              type="text"
              id="name"
              name="name"
              placeholder="Enter your name"
              value={formData.name}
              onChange={handleChange}
              required
              disabled={isSubmitting}
            />
          </div>

          <div className="form-group">
            <label htmlFor="id">ID Number</label>
            <input
              type="text"
              id="id"
              name="id"
              placeholder="Enter your ID number"
              value={formData.id}
              onChange={handleChange}
              required
              disabled={isSubmitting}
              inputMode="numeric"
              pattern="[0-9]*"
            />
          </div>

          <div className="form-group">
            <label htmlFor="email">Email Address</label>
            <input
              type="email"
              id="email"
              name="email"
              placeholder="Enter email address"
              value={formData.email}
              onChange={handleChange}
              required
              disabled={isSubmitting}
            />
            {emailError && <p className="error-message">{emailError}</p>}
          </div>

          <div className="form-group">
            <label htmlFor="phone">Phone Number</label>
            <input
              type="tel"
              id="phone"
              name="phone"
              placeholder="Enter phone number"
              value={formData.phone}
              onChange={handleChange}
              required
              disabled={isSubmitting}
              inputMode="numeric" 
              pattern="[0-9]*" 
            />
            {phoneError && <p className="error-message">{phoneError}</p>}
          </div>

          <div className="form-group">
            <label htmlFor="password">Password</label>
            <div className="password-input">
              <input
                type={showPassword ? "text" : "password"}
                id="password"
                name="password"
                placeholder="Enter password"
                value={formData.password}
                onChange={handleChange}
                required
                disabled={isSubmitting}
              />
              <button
                type="button"
                className="toggle-password"
                onClick={() => setShowPassword(!showPassword)}
                disabled={isSubmitting}
              >
                {showPassword ? "🙈" : "👁"}
              </button>
            </div>
          </div>

          {/* Centered Success Message */}
          {registerSuccess && (
            <div className="success-message centered">
              {registerSuccess}
            </div>
          )}

          <button 
            type="submit" 
            className={`sign-in-btn ${isSubmitting ? 'loading' : ''}`}
            disabled={isSubmitting}
            style={isSubmitting ? { display: 'flex', alignItems: 'center', justifyContent: 'center' } : {}}
          >
            {isSubmitting ? (
              <>
                <span className="spinner"></span>
                Registering...
              </>
            ) : (
              'Register'
            )}
          </button>
        </form>

        {registerError && (
          <div className="error-message centered">
            {registerError}
          </div>
        )}

        <div className="register-section">
          <p>
            Already have an account?{" "}
            <span 
              className={`text-link ${isSubmitting ? 'disabled' : ''}`}
              onClick={!isSubmitting ? onLoginClick : undefined}
            >
              Login here
            </span>
          </p>
        </div>
      </div>
    </div>
  );
};

export default Register;