import { useState } from "react";
import api from "../services/api";
import "../styles/Login.css";

function Login({ onRegister, onLogin }) {

    const [email, setEmail] = useState("");
    const [password, setPassword] = useState("");
    const [message, setMessage] = useState("");
    const [loading, setLoading] = useState(false);

    const handleLogin = async (e) => {
        e.preventDefault();

        setLoading(true);
        setMessage("");

        try {
            const response = await api.post("/auth/login", {
                email,
                password
            });

            const { token, userId } = response.data;

            // Check the backend response
            if (!token || userId == null) {
                setMessage("Invalid login response. Please try again.");
                return;
            }

            // Store token and user ID
            localStorage.setItem("token", token);
            localStorage.setItem("userId", String(userId));

            // Navigate to Dashboard
            onLogin();

        } catch (error) {
            setMessage("Login failed. Check your credentials.");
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
                        ✦ AI POWERED LEARNING
                    </span>

                    <h1>
                        Build skills.
                        <br />
                        Shape your future.
                    </h1>

                    <p>
                        Discover your skill gaps, explore
                        personalized learning roadmaps, and
                        unlock your career potential with AI.
                    </p>

                    <div className="feature-list">
                        <div>✓ AI Skill Gap Analysis</div>
                        <div>✓ Personalized Learning Roadmaps</div>
                        <div>✓ Intelligent Career Recommendations</div>
                    </div>

                </div>

                <div className="brand-footer">
                    SkillSpring AI · Learning Intelligence
                </div>

            </div>

            <div className="form-panel">

                <div className="login-card">

                    <div className="welcome-icon">✦</div>

                    <h2>Welcome back</h2>

                    <p className="subtitle">
                        Sign in to continue your learning journey.
                    </p>

                    <form onSubmit={handleLogin}>

                        <div className="form-group">
                            <label htmlFor="email">
                                Email address
                            </label>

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
                            <label htmlFor="password">
                                Password
                            </label>

                            <input
                                id="password"
                                type="password"
                                placeholder="Enter your password"
                                value={password}
                                onChange={(e) => setPassword(e.target.value)}
                                required
                            />
                        </div>

                        <button
                            className="login-button"
                            type="submit"
                            disabled={loading}
                        >
                            {loading ? "Signing in..." : "Sign In →"}
                        </button>

                        {message && (
                            <p className="login-message">
                                {message}
                            </p>
                        )}

                    </form>

                    <p className="register-link">
                        Don't have an account?{" "}
                        <button type="button" onClick={onRegister}>
                            Create account
                        </button>
                    </p>

                </div>

            </div>

        </div>
    );
}

export default Login;