import { useEffect } from "react";
import { useNavigate } from "react-router-dom";
import { motion } from "framer-motion";
import Confetti from "react-confetti";
import "./Verify.css"; 

const VerificationSuccess: React.FC = () => {
    const navigate = useNavigate();

    useEffect(() => {
        setTimeout(() => {
            navigate("/"); // Redirect to login after 5 seconds
        }, 5000);
    }, [navigate]);

    return (
        <div className="flex items-center justify-center min-h-screen bg-green-100">
            <Confetti numberOfPieces={150} recycle={false} />
            
            <motion.div
                className="bg-white p-6 rounded-2xl shadow-xl text-center"
                initial={{ opacity: 0, scale: 0.8 }}
                animate={{ opacity: 1, scale: 1 }}
                transition={{ duration: 0.5 }}
            >
                <h2 className="text-2xl font-bold text-green-600">
                    ✅ Email Verified Successfully!
                </h2>
                <p className="text-gray-700 mt-2">
                    You will be redirected to the login page shortly...
                </p>
            </motion.div>
        </div>
    );
};

export default VerificationSuccess;
