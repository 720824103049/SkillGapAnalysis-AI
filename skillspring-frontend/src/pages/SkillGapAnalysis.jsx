import { useEffect, useState } from "react";
import api from "../services/api";
import "../styles/SkillGapAnalysis.css";

function SkillGapAnalysis() {
    const [skills, setSkills] = useState([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState("");

    const userId = localStorage.getItem("userId");

    useEffect(() => {
        const fetchSkillGaps = async () => {
            if (!userId) {
                setError("Please log in again.");
                setLoading(false);
                return;
            }

            try {
                const response = await api.get(`/skill-gap/${userId}`);

                setSkills(Array.isArray(response.data) ? response.data : []);
            } catch (err) {
                console.error("Skill gap error:", err);
                setError(
                    err.response?.data?.message ||
                    "Unable to load your skill gap analysis."
                );
            } finally {
                setLoading(false);
            }
        };

        fetchSkillGaps();
    }, [userId]);

    const matchedCount = skills.filter(
        skill => skill.status === "Matched"
    ).length;

    const improveCount = skills.filter(
        skill => skill.status === "Improve"
    ).length;

    const missingCount = skills.filter(
        skill => skill.status === "Missing"
    ).length;

    const readiness = skills.length
        ? Math.round((matchedCount / skills.length) * 100)
        : 0;

    if (loading) {
        return (
            <div className="skill-gap-message">
                Analyzing your skills...
            </div>
        );
    }

    if (error) {
        return (
            <div className="skill-gap-message skill-gap-error">
                {error}
            </div>
        );
    }

    return (
        <div className="skill-gap-page">

            <section className="skill-gap-intro">
                <div>
                    <span className="skill-gap-eyebrow">
                        CAREER DEVELOPMENT
                    </span>

                    <h2>Understand Your Skill Gaps</h2>

                    <p>
                        Compare your current proficiency with the skills
                        required for your selected career.
                    </p>
                </div>

                <div className="skill-gap-intro-icon">
                    ✦
                </div>
            </section>

            {skills.length === 0 ? (
                <div className="skill-gap-empty">
                    <h3>No skill gap data available</h3>
                    <p>
                        Select a career and complete a skill assessment
                        to see your analysis.
                    </p>
                </div>
            ) : (
                <>
                    <section className="skill-gap-stats">

                        <div className="gap-stat-card">
                            <span className="gap-stat-icon matched-icon">
                                ✓
                            </span>
                            <p>Matched Skills</p>
                            <h3>{matchedCount}</h3>
                        </div>

                        <div className="gap-stat-card">
                            <span className="gap-stat-icon improve-icon">
                                ↗
                            </span>
                            <p>Need Improvement</p>
                            <h3>{improveCount}</h3>
                        </div>

                        <div className="gap-stat-card">
                            <span className="gap-stat-icon missing-icon">
                                +
                            </span>
                            <p>Missing Skills</p>
                            <h3>{missingCount}</h3>
                        </div>

                    </section>

                    <section className="skill-readiness-card">

                        <div className="readiness-heading">
                            <div>
                                <span>CAREER SKILL READINESS</span>
                                <h3>Your Skill Match</h3>
                            </div>

                            <strong>{readiness}%</strong>
                        </div>

                        <div className="readiness-track">
                            <div
                                className="readiness-fill"
                                style={{ width: `${readiness}%` }}
                            />
                        </div>

                        <p>
                            {matchedCount} of {skills.length} required skills
                            currently meet the required proficiency.
                        </p>

                        <small>
                            This percentage represents exact proficiency
                            matches, not an overall employability score.
                        </small>

                    </section>

                    <section className="skill-list-section">

                        <div className="skill-list-heading">
                            <div>
                                <h3>Required Skills Breakdown</h3>
                                <p>
                                    Your current level compared with the
                                    expected level.
                                </p>
                            </div>

                            <span>{skills.length} Skills</span>
                        </div>

                        <div className="skill-gap-list">

                            {skills.map((skill, index) => (
                                <div
                                    className="skill-gap-item"
                                    key={`${skill.skillName}-${index}`}
                                >
                                    <div className="skill-gap-name">
                                        <span className="skill-number">
                                            {String(index + 1).padStart(2, "0")}
                                        </span>

                                        <strong>{skill.skillName}</strong>
                                    </div>

                                    <div className="skill-levels">
                                        <div>
                                            <span>Current level</span>
                                            <strong>
                                                {skill.currentProficiency}
                                            </strong>
                                        </div>

                                        <div>
                                            <span>Required level</span>
                                            <strong>
                                                {skill.requiredProficiency}
                                            </strong>
                                        </div>
                                    </div>

                                    <span
                                        className={`skill-status ${
                                            skill.status?.toLowerCase()
                                        }`}
                                    >
                                        {skill.status}
                                    </span>
                                </div>
                            ))}

                        </div>
                    </section>
                </>
            )}
        </div>
    );
}

export default SkillGapAnalysis;