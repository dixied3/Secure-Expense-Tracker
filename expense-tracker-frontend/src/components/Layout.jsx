import { NavLink, useNavigate } from "react-router-dom";
import { useAuth } from "../context/AuthContext";
import DashboardRoundedIcon from "@mui/icons-material/DashboardRounded";
import ReceiptLongRoundedIcon from "@mui/icons-material/ReceiptLongRounded";
import TrackChangesRoundedIcon from "@mui/icons-material/TrackChangesRounded";
import LockOutlineRoundedIcon from "@mui/icons-material/LockOutlineRounded";
import LogoutRoundedIcon from "@mui/icons-material/LogoutRounded";

export default function Layout({ children }) {
    const navigate = useNavigate();
    const { logout } = useAuth();

    function handleLogout() {
        logout();
        navigate("/login");
    }

    return (
        <div className="d-flex ledger-app">
            {/* SIDEBAR */}
            <aside className="ledger-sidebar">
                {/* Brand Logo */}
                <div className="ledger-logo mb-5">
                    <div className="ledger-logo-icon">L</div>
                    <span>Ledger</span>
                </div>

                {/* Navigation Links */}
                <nav className="d-flex flex-column gap-2">
                    <NavLink
                        to="/dashboard"
                        className={({ isActive }) =>
                            `ledger-nav-link ${isActive ? "active" : ""}`
                        }
                    >
                        <DashboardRoundedIcon fontSize="small" />
                        <span>Dashboard</span>
                    </NavLink>

                    <NavLink
                        to="/expenses"
                        className={({ isActive }) =>
                            `ledger-nav-link ${isActive ? "active" : ""}`
                        }
                    >
                        <ReceiptLongRoundedIcon fontSize="small" />
                        <span>Expenses</span>
                    </NavLink>

                    <NavLink
                        to="/budget"
                        className={({ isActive }) =>
                            `ledger-nav-link ${isActive ? "active" : ""}`
                        }
                    >
                        <TrackChangesRoundedIcon fontSize="small" />
                        <span>Budget</span>
                    </NavLink>
                </nav>

                {/* Bottom Section */}
                <div className="mt-auto pt-4">
                    {/* Session Indicator */}
                    <div className="ledger-session mb-3">
                        <LockOutlineRoundedIcon style={{ fontSize: 15 }} />
                        <span>Session secured</span>
                    </div>

                    {/* Logout Button */}
                    <button
                        className="ledger-logout w-100"
                        onClick={handleLogout}
                    >
                        <LogoutRoundedIcon fontSize="small" />
                        <span>Logout</span>
                    </button>
                </div>
            </aside>

            {/* MAIN CONTENT AREA */}
            <main className="ledger-main">
                {children}
            </main>
        </div>
    );
}
