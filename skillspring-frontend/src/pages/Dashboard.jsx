
import { useState, useEffect } from "react";
import api from "../services/api";
import CareerGoals from "./CareerGoals";
import SkillGapAnalysis from "./SkillGapAnalysis";
import "../styles/Dashboard.css";
import SkillAssessment from "./SkillAssessment";
import CodingPractice from "./CodingPractice";

function Dashboard({ onLogout }) {

    const [activeSection, setActiveSection] = useState("Overview");
    const [progress, setProgress] = useState(null);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState("");

    const userId = localStorage.getItem("userId");
    
    useEffect(() => {

        const fetchProgress = async () => {

            if (!userId) {
                setError("Please log in again.");
                setLoading(false);
                return;
            }

            try {
                const response = await api.get(
                    `/learning-roadmaps/progress/${userId}`
                );

                setProgress(response.data);

            } catch (err) {
                console.error("Dashboard error:", err);
                setError("Unable to load roadmap progress.");

            } finally {
                setLoading(false);
            }
        };

        fetchProgress();

    }, [userId]);

    const handleLogout = () => {
        localStorage.removeItem("token");
        localStorage.removeItem("userId");
        onLogout();
    };

    const progressPercentage = Number(
        progress?.progressPercentage || 0
    );

    const menuItems = [
    { name: "Overview", icon: "⌂" },
    { name: "Career Goals", icon: "◎" },
    { name: "Skill Assessment", icon: "▤" },
    { name: "Skill Gap Analysis", icon: "⌕" },
    { name: "Coding Practice", icon: "⌨" },
    { name: "Learning Roadmap", icon: "▣" },
    { name: "AI Recommendations", icon: "✧" }
];

    const stats = [
        {
            title: "Total Tasks",
            value: progress?.totalTasks ?? 0,
            icon: "📚",
            color: "blue"
        },
        {
            title: "Completed",
            value: progress?.completedTasks ?? 0,
            icon: "✓",
            color: "green"
        },
        {
            title: "Pending",
            value: progress?.pendingTasks ?? 0,
            icon: "◷",
            color: "orange"
        },
        {
            title: "In Progress",
            value: progress?.inProgressTasks ?? 0,
            icon: "↗",
            color: "purple"
        }
    ];

    return (
        <div className="dashboard">

            {/* SIDEBAR */}
            <aside className="sidebar">

                <div className="brand-logo">
                    <span className="logo-icon">S</span>
                    <span>SkillSpring <b>AI</b></span>
                </div>

                <p className="menu-label">WORKSPACE</p>

                <nav className="sidebar-menu">

                    {menuItems.map((item) => (
                        <button
                            key={item.name}
                            className={
                                activeSection === item.name
                                    ? "menu-active"
                                    : ""
                            }
                            onClick={() => setActiveSection(item.name)}
                        >
                            <span>{item.icon}</span>
                            {item.name}
                        </button>
                    ))}

                </nav>

                <div className="sidebar-bottom">

                    <div className="sidebar-help">
                        <span>✦</span>
                        <p>
                            Keep learning.
                            <small>Your future starts here.</small>
                        </p>
                    </div>

                    <button
                        className="logout-button"
                        onClick={handleLogout}
                    >
                        ↪ Logout
                    </button>

                </div>

            </aside>

            {/* MAIN DASHBOARD */}
            <main className="dashboard-main">

                <header className="dashboard-header">

                    <div>
                        <p className="header-eyebrow">
                            LEARNING WORKSPACE
                        </p>

                        <h1>{activeSection}</h1>

                        <p className="header-subtitle">
                            Track your growth and build your future.
                        </p>
                    </div>

                    <div className="ai-badge">
                        <span>✦</span> AI POWERED
                    </div>

                </header>

                {/* OVERVIEW */}
                {activeSection === "Overview" && (

                    <>
                        <section className="welcome-banner">

                            <div className="welcome-content">

                                <span className="welcome-tag">
                                    YOUR JOURNEY STARTS HERE
                                </span>

                                <h2>
                                    Grow your skills.<br />
                                    Shape your future.
                                </h2>

                                <p>
                                    Build your career with personalized
                                    learning, intelligent recommendations
                                    and clear goals.
                                </p>

                            </div>

                            <div className="welcome-decoration">
                                <div className="decoration-circle">
                                    ✦
                                </div>
                            </div>

                        </section>

                        <section className="overview-section">

                            <div className="section-heading">
                                <div>
                                    <h2>Your Learning Overview</h2>
                                    <p>
                                        Here's how your learning journey
                                        is progressing.
                                    </p>
                                </div>
                            </div>

                            {loading && (
                                <div className="dashboard-message">
                                    Loading your progress...
                                </div>
                            )}

                            {error && (
                                <div className="dashboard-message error-message">
                                    {error}
                                </div>
                            )}

                            {!loading && !error && (

                                <>
                                    <div className="stats-grid">

                                        {stats.map((stat) => (
                                            <div
                                                className="stat-card"
                                                key={stat.title}
                                            >
                                                <div className={`stat-icon ${stat.color}`}>
                                                    {stat.icon}
                                                </div>

                                                <p>{stat.title}</p>
                                                <h3>{stat.value}</h3>

                                                <span className="stat-caption">
                                                    Roadmap overview
                                                </span>
                                            </div>
                                        ))}

                                    </div>

                                    <div className="progress-card">

                                        <div className="progress-heading">
                                            <div>
                                                <h3>
                                                    Overall Learning Progress
                                                </h3>

                                                <p>
                                                    Keep moving towards your
                                                    career goals.
                                                </p>
                                            </div>

                                            <strong>
                                                {progressPercentage.toFixed(1)}%
                                            </strong>
                                        </div>

                                        <div className="progress-track">
                                            <div
                                                className="progress-fill"
                                                style={{
                                                    width: `${Math.min(
                                                        100,
                                                        Math.max(
                                                            0,
                                                            progressPercentage
                                                        )
                                                    )}%`
                                                }}
                                            />
                                        </div>

                                        <p className="progress-footer">
                                            {progress?.completedTasks ?? 0} of{" "}
                                            {progress?.totalTasks ?? 0} tasks completed
                                        </p>

                                    </div>
                                </>
                            )}

                        </section>
                    </>
                )}

                {/* CAREER GOALS */}
                {activeSection === "Career Goals" && (
                    <CareerGoals />
                )}

                {/* SKILL GAP ANALYSIS */}
                {activeSection === "Skill Gap Analysis" && (
                    <SkillGapAnalysis />
                )}
                {/* SKILL ASSESSMENT */}
{activeSection === "Skill Assessment" && (
    <SkillAssessment />
)}
{/* CODING PRACTICE */}
{activeSection === "Coding Practice" && (
    <CodingPractice />
)}
                {/* OTHER MODULES */}
                {![
    "Overview",
    "Career Goals",
    "Skill Assessment",
    "Skill Gap Analysis",
    "Coding Practice"
].includes(activeSection) && (

                    <section className="overview-section">

                        <div className="section-heading">
                            <div>
                                <h2>{activeSection}</h2>
                                <p>
                                    Your personalized {activeSection.toLowerCase()}
                                    workspace.
                                </p>
                            </div>
                        </div>

                        <div className="progress-card">
                            <div className="welcome-content">

                                <span className="welcome-tag">
                                    SKILLSPRING AI
                                </span>

                                <h2>{activeSection} module</h2>

                                <p>
                                    This module is being prepared.
                                    Soon, you will be able to manage your
                                    {` ${activeSection.toLowerCase()}`} here.
                                </p>

                            </div>
                        </div>

                    </section>
                )}

            </main>

        </div>
    );
}

export default Dashboard;
