import { BrowserRouter as Router, Routes, Route, useNavigate } from "react-router-dom";
import "./App.css";
import Login from "./components/Login";
import Register from "./components/Register";
import CustomerDashboard from "./components/CustomerDashboard";
import VerifyEmail from "./components/Verify";
import VerificationSuccess from "./components/VerificationSuccess";
import ForgotPassword from "./components/ForgotPassword";
import ResetPassword from "./components/ResetPassword";
import ServerLogin from "./components/ServerLogin";
import ServerDashboard from "./components/ServerDashboard";
import ServeOrdersPage from "./components/ServeOrdersPage";
import PreOrderPage from "./components/PreOrderPage";
import AdminLogin from "./components/AdminLogin";
import AdminDashboard from "./components/AdminDashboard";

function App() {
  return (
    <Router>
      <Routes>
        <Route path="/" element={<LoginPage />} />
        <Route path="/register" element={<RegisterPage />} />
        <Route path="/CustomerDashboard" element={<CustomerDashboard />} />
        <Route path="/verify" element={<VerifyEmail />} />
        <Route path="/VerificationSuccess" element={<VerificationSuccess />} />
        <Route path="/forgotpassword" element={<ForgotPassword />} />
        <Route path="/resetpassword" element={<ResetPassword />} />
        <Route path="/ServerLogin" element={<ServerLoginPage />} />
        <Route path="/ServerDashboard" element={<ServerDashboard />} />
        <Route path="/orders" element={<ServeOrdersPage />} />
        <Route path="/menu" element={<ServerDashboard initialView="menu" />} />
        <Route path="/pre-order" element={<PreOrderPage />} />
        <Route path="/AdminLogin" element={<AdminLoginPage />} />
        <Route path="/AdminDashboard" element={<AdminDashboard />} />
      </Routes>
    </Router>
  );
}

// Separate pages to use navigation correctly
const LoginPage = () => {
  const navigate = useNavigate();
  return <Login 
    onRegisterClick={() => navigate("/register")} 
    onForgotPasswordClick={() => navigate("/forgotpassword", { state: { from: "/" } })} 
  />;
};

const RegisterPage = () => {
  const navigate = useNavigate();
  return <Register onLoginClick={() => navigate("/")} />;
};

// Page for ServerLogin
const ServerLoginPage = () => {
  const navigate = useNavigate();
  return <ServerLogin 
    onRegisterClick={() => {}} // Empty function as we're removing registration option
    onForgotPasswordClick={() => navigate("/forgotpassword", { state: { from: "/ServerLogin" } })} 
  />;
};

// Page for AdminLogin
const AdminLoginPage = () => {
  const navigate = useNavigate();
  return <AdminLogin 
    onRegisterClick={() => {}} // Empty function as we're removing registration option
    onForgotPasswordClick={() => navigate("/forgotpassword", { state: { from: "/AdminLogin" } })} 
  />;
};

export default App;