
import { useState } from "react";
import api from "../services/api";
import "../styles/Login.css";

function Register({ onLogin }) {

    const [name, setName] = useState("");
    const [email, setEmail] = useState("");
    const [password, setPassword] = useState("");
    const [confirmPassword, setConfirmPassword] = useState("");
    const [message, setMessage] = useState("");
    const [loading, setLoading] = useState(false);

    const handleRegister = async (e) => {
        e.preventDefault();
        setMessage("");

        if (password !== confirmPassword) {
            setMessage("Passwords do not match.");
            return;
        }

        setLoading(true);

        try {
            await api.post("/users", {
                name,
                email,
                password
            });

            alert("Registration successful! Please login.");
            onLogin();

        } catch (error) {
            setMessage("Registration failed. Please try again.");
        } finally {
            setLoading(false);
        }
    };

    return (
        <div className="login-container">

            <div className="brand-panel">

                <div className="brand-logo">
                    <span className="logo-icon">S</span>
                    <span>SkillSpring AI</span>
                </div>

                <div className="brand-content">

                    <span className="ai-badge">
                        ✦ YOUR AI LEARNING JOURNEY
                    </span>

                    <h1>
                        Your future
                        <br />
                        starts here.
                    </h1>

                    <p>
                        Create your account and discover a
                        personalized path towards your dream career.
                    </p>

                    <div className="feature-list">
                        <div>✓ Discover your skill gaps</div>
                        <div>✓ Get personalized learning paths</div>
                        <div>✓ Explore AI career recommendations</div>
                    </div>

                </div>

                <div className="brand-footer">
                    SkillSpring AI · Learning Intelligence
                </div>

            </div>

            <div className="form-panel">

                <div className="login-card">

                    <div className="welcome-icon">✦</div>

                    <h2>Create account</h2>

                    <p className="subtitle">
                        Join SkillSpring AI and start learning.
                    </p>

                    <form onSubmit={handleRegister}>

                        <div className="form-group">
                            <label htmlFor="name">Full name</label>
                            <input
                                id="name"
                                type="text"
                                placeholder="Enter your full name"
                                value={name}
                                onChange={(e) => setName(e.target.value)}
                                required
                            />
                        </div>

                        <div className="form-group">
                            <label htmlFor="email">Email address</label>
                            <input
                                id="email"
                                type="email"
                                placeholder="Enter your email"
                                value={email}
                                onChange={(e) => setEmail(e.target.value)}
                                required
                            />
                        </div>

                        <div className="form-group">
                            <label htmlFor="password">Password</label>
                            <input
                                id="password"
                                type="password"
                                placeholder="Create a password"
                                value={password}
                                onChange={(e) => setPassword(e.target.value)}
                                required
                            />
                        </div>

                        <div className="form-group">
                            <label htmlFor="confirmPassword">
                                Confirm password
                            </label>
                            <input
                                id="confirmPassword"
                                type="password"
                                placeholder="Confirm your password"
                                value={confirmPassword}
                                onChange={(e) =>
                                    setConfirmPassword(e.target.value)
                                }
                                required
                            />
                        </div>

                        <button
                            className="login-button"
                            type="submit"
                            disabled={loading}
                        >
                            {loading ? "Creating account..." : "Create Account →"}
                        </button>

                        {message && (
                            <p className="login-message">{message}</p>
                        )}

                    </form>

                    <p className="register-link">
                        Already have an account?{" "}
                        <button type="button" onClick={onLogin}>
                            Sign in
                        </button>
                    </p>

                </div>

            </div>

        </div>
    );
}

export default Register;
