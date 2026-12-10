import { BrowserRouter, Routes, Route, Navigate } from "react-router-dom";
import Login from "./pages/Login";
import Register from "./pages/Register";
import Dashboard from "./pages/Dashboard";
import Expenses from "./pages/Expenses";
import BudgetPage from "./pages/BudgetPage";
import ProtectedRoute from "./components/ProtectedRoute";
import PublicRoute from "./components/PublicRoute";
import { useAuth } from "./context/AuthContext";

// Helper component: routes to dashboard if logged in, otherwise to login
function RootRedirect() {
    const { isLoggedIn } = useAuth();
    return <Navigate to={isLoggedIn ? "/dashboard" : "/login"} replace />;
}

function App() {
    return (
        <BrowserRouter>
            <Routes>
                {/* Auth Routes */}
                {/* <Route path="/login" element={<Login />} />
                <Route path="/register" element={<Register />} /> */}

                <Route
                    path="/login"
                    element={
                        <PublicRoute>
                            <Login />
                        </PublicRoute>
                    }
                />

                <Route
                    path="/register"
                    element={
                        <PublicRoute>
                            <Register />
                        </PublicRoute>
                    }
                />

                {/* Protected Application Routes */}
                <Route
                    path="/dashboard"
                    element={
                        <ProtectedRoute>
                            <Dashboard />
                        </ProtectedRoute>
                    }
                />

                <Route
                    path="/expenses"
                    element={
                        <ProtectedRoute>
                            <Expenses />
                        </ProtectedRoute>
                    }
                />

                <Route
                    path="/budget"
                    element={
                        <ProtectedRoute>
                            <BudgetPage />
                        </ProtectedRoute>
                    }
                />

                {/* Default fallback route (redirects to /dashboard)
                <Route path="*" element={<Navigate to="/dashboard" replace />} /> */}

                {/* Smart Root & Fallback routes */}
                <Route path="/" element={<RootRedirect />} />
                <Route path="*" element={<RootRedirect />} />

            </Routes>
        </BrowserRouter>
    );
}

export default App;
