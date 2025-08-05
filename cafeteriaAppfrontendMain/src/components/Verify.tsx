import { useEffect, useState } from "react";
import { useSearchParams, useNavigate } from "react-router-dom";
import axios from "axios";
import "./Verify.css"; 

import { config } from "../config/config"; // adjust path if needed

const Verify = () => {
  const [searchParams] = useSearchParams();
  const navigate = useNavigate();
  const token = searchParams.get("token");
  const [statusMessage, setStatusMessage] = useState("Verifying...");

  useEffect(() => {
    if (!token) {
      setStatusMessage("Invalid verification link.");
      return;
    }

    axios
      .get(config.verifyCustomerUrl(token))
      .then(() => {
        navigate("/VerificationSuccess"); // Redirect to success page
      })
      .catch((error) => {
        setStatusMessage(error.response?.data || "❌ Verification failed. Please try again.");
      });
  }, [token, navigate]);

  return (
    <div className="verification-container">
      <h2>Email Verification</h2>
      <p>{statusMessage}</p>
    </div>
  );
};

export default Verify;