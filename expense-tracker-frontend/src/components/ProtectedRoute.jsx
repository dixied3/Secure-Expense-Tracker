import { Navigate } from "react-router-dom";
import { useAuth } from "../context/AuthContext";

function ProtectedRoute({ children }) {

    const { isLoggedIn } = useAuth();

    if (!isLoggedIn) {
        return <Navigate to="/login" />;
    }

    return children;
}

export default ProtectedRoute;

// If logged in:

// isLoggedIn = true
//         ↓
// Dashboard allowed

// If not:

// isLoggedIn = false
//         ↓
// Redirect → /login