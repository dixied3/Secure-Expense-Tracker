import { useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import API_URL from "../services/api";
import LockOutlineRoundedIcon from "@mui/icons-material/LockOutlineRounded";

export default function Register() {
    const [formData, setFormData] = useState({
        name: "",
        email: "",
        password: "",
    });

    const [showPassword, setShowPassword] = useState(false);
    const [message, setMessage] = useState("");
    const [loading, setLoading] = useState(false);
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
            const response = await fetch(`${API_URL}/api/auth/register`, {
                method: "POST",
                headers: {
                    "Content-Type": "application/json",
                },
                body: JSON.stringify(formData),
            });

            const data = await response.json();

            if (response.ok) {
                setMessage("Registration successful! Redirecting to login...");
                setTimeout(() => {
                    navigate("/login");
                }, 1500);
            } else {
                setMessage(data.message || "Registration failed");
            }
        } catch (error) {
            setMessage("Registration failed. Please try again.");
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
                        Take full control of your finances.
                    </h1>
                    <p className="auth-hero-subtitle">
                        Track expenses effortlessly, stay within monthly limits, and build better financial habits.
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
                        <Link to="/login" className="auth-tab-btn">
                            Sign in
                        </Link>
                        <button type="button" className="auth-tab-btn active">
                            Create account
                        </button>
                    </div>

                    <h2 className="auth-heading">Create account</h2>
                    <p className="auth-subheading">Start tracking your spending today.</p>

                    <form onSubmit={handleSubmit} className="d-flex flex-column gap-3">
                        {/* Name Field */}
                        <div>
                            <label className="form-label text-muted small mb-1">Full Name</label>
                            <input
                                type="text"
                                name="name"
                                className="form-control ledger-input"
                                placeholder="Your name"
                                value={formData.name}
                                onChange={handleChange}
                                required
                            />
                        </div>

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
                                    placeholder="Create a password"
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

                        {message && (
                            <div className={`small ${message.includes("successful") ? "text-success" : "text-danger"}`}>
                                {message}
                            </div>
                        )}

                        {/* Submit Button */}
                        <button
                            type="submit"
                            className="btn-add-expense w-100 justify-content-center py-2 mt-2"
                            disabled={loading}
                        >
                            {loading ? "Creating account..." : "Create account"}
                        </button>
                    </form>

                    {/* Bottom Link */}
                    <div className="text-center small text-muted mt-4">
                        Already have an account? <Link to="/login" className="auth-link">Sign in</Link>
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
