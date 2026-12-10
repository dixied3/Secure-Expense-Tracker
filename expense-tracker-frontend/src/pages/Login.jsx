import { useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import API_URL from "../services/api";
import { useAuth } from "../context/AuthContext";
import LockOutlineRoundedIcon from "@mui/icons-material/LockOutlineRounded";

export default function Login() {
    const [formData, setFormData] = useState({
        email: "",
        password: "",
    });

    const [showPassword, setShowPassword] = useState(false);
    const [rememberMe, setRememberMe] = useState(false);
    const [message, setMessage] = useState("");
    const [loading, setLoading] = useState(false);

    const { login } = useAuth();
    const navigate = useNavigate();

    function handleChange(event) {
        const { name, value } = event.target;
        setFormData({
            ...formData,
            [name]: value,
        });
    }

    async function handleSubmit(event) {
        event.preventDefault();
        setLoading(true);
        setMessage("");

        try {
            const response = await fetch(`${API_URL}/api/auth/login`, {
                method: "POST",
                headers: {
                    "Content-Type": "application/json",
                },
                body: JSON.stringify(formData),
            });

            const data = await response.json();

            if (response.ok) {
                login(data.accessToken);
                setMessage("Login successful!");
                navigate("/dashboard");
            } else {
                setMessage(data.message || "Invalid credentials. Please try again.");
            }
        } catch (error) {
            setMessage("Login failed. Please check your connection.");
        } finally {
            setLoading(false);
        }
    }

    return (
        <div className="auth-split-wrapper">
            {/* LEFT HERO SIDE */}
            <div className="auth-hero-side">
                {/* Brand Logo */}
                <div className="auth-hero-logo">
                    <div className="auth-hero-logo-icon">L</div>
                    <span>Ledger</span>
                </div>

                {/* Main Value Proposition */}
                <div className="auth-hero-content">
                    <h1 className="auth-hero-title">
                        Know where every rupee goes.
                    </h1>
                    <p className="auth-hero-subtitle">
                        A calm, private place to track spending, set a monthly budget, and stay in control.
                    </p>
                </div>

                {/* Footer Security Note */}
                <div className="auth-hero-footer">
                    <span>🔒</span>
                    <span>Your data is encrypted and only visible to you</span>
                </div>
            </div>

            {/* RIGHT FORM SIDE */}
            <div className="auth-form-side">
                <div className="auth-form-card">
                    {/* Top Switcher (Sign in / Create account) */}
                    <div className="auth-tab-group">
                        <button type="button" className="auth-tab-btn active">
                            Sign in
                        </button>
                        <Link to="/register" className="auth-tab-btn">
                            Create account
                        </Link>
                    </div>

                    <h2 className="auth-heading">Welcome back</h2>
                    <p className="auth-subheading">Sign in to see your dashboard.</p>

                    <form onSubmit={handleSubmit} className="d-flex flex-column gap-3">
                        {/* Email Field */}
                        <div>
                            <label className="form-label text-muted small mb-1">Email</label>
                            <input
                                type="email"
                                name="email"
                                className="form-control ledger-input"
                                placeholder="you@example.com"
                                value={formData.email}
                                onChange={handleChange}
                                required
                            />
                        </div>

                        {/* Password Field */}
                        <div>
                            <label className="form-label text-muted small mb-1">Password</label>
                            <div className="password-input-wrapper">
                                <input
                                    type={showPassword ? "text" : "password"}
                                    name="password"
                                    className="form-control ledger-input"
                                    placeholder="Your password"
                                    value={formData.password}
                                    onChange={handleChange}
                                    required
                                />
                                <button
                                    type="button"
                                    className="btn-toggle-password"
                                    onClick={() => setShowPassword(!showPassword)}
                                >
                                    {showPassword ? "Hide" : "Show"}
                                </button>
                            </div>
                        </div>

                        {/* Remember Me & Forgot Password */}
                        <div className="d-flex justify-content-between align-items-center mt-1">
                            <label className="d-flex align-items-center gap-2 small text-muted user-select-none" style={{ cursor: "pointer" }}>
                                <input
                                    type="checkbox"
                                    checked={rememberMe}
                                    onChange={(e) => setRememberMe(e.target.checked)}
                                    style={{ accentColor: "var(--accent-mint)" }}
                                />
                                Remember me
                            </label>
                            <a href="#forgot" className="auth-link small">
                                Forgot password?
                            </a>
                        </div>

                        {message && (
                            <div className={`small ${message.includes("success") ? "text-success" : "text-danger"}`}>
                                {message}
                            </div>
                        )}

                        {/* Submit Button */}
                        <button
                            type="submit"
                            className="btn-add-expense w-100 justify-content-center py-2 mt-2"
                            disabled={loading}
                        >
                            {loading ? "Signing in..." : "Sign in"}
                        </button>
                    </form>

                    {/* Bottom Link */}
                    <div className="text-center small text-muted mt-4">
                        New here? <Link to="/register" className="auth-link">Create an account</Link>
                    </div>

                    {/* Security Notice */}
                    <div className="auth-security-notice">
                        <LockOutlineRoundedIcon style={{ fontSize: 13, verticalAlign: -1, marginRight: 4 }} />
                        Secured session · Passwords are never shown or stored in plain text
                    </div>
                </div>
            </div>
        </div>
    );
}
