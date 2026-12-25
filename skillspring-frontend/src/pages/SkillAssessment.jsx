
import { useEffect, useState } from "react";
import api from "../services/api";
import "../styles/SkillAssessment.css";

function SkillAssessment() {

    const userId = localStorage.getItem("userId");

    const [skills, setSkills] = useState([]);
    const [assessments, setAssessments] = useState({});
    const [loading, setLoading] = useState(true);
    const [saving, setSaving] = useState({});
    const [message, setMessage] = useState("");
    const [error, setError] = useState("");

    useEffect(() => {
        fetchSkills();
    }, []);

    const fetchSkills = async () => {
        try {
            setLoading(true);
            setError("");

            const [skillsResponse, assessmentResponse] =
                await Promise.all([
                    api.get("/skills"),
                    api.get(`/skill-assessments/${userId}`)
                ]);

            setSkills(skillsResponse.data);

            const savedAssessments = {};

            assessmentResponse.data.forEach((assessment) => {
                savedAssessments[assessment.skillName] =
                    assessment.proficiency;
            });

            setAssessments(savedAssessments);

        } catch (err) {
            console.error("Error loading assessments:", err);

            setError(
                err.response?.data?.message ||
                "Unable to load your skills. Please try again."
            );

        } finally {
            setLoading(false);
        }
    };

    const handleProficiencyChange = (skillName, proficiency) => {
        setAssessments((previous) => ({
            ...previous,
            [skillName]: proficiency
        }));

        setMessage("");
    };

    const handleSave = async (skill) => {

        const proficiency = assessments[skill.skillName];

        if (!proficiency) {
            setError(`Please select proficiency for ${skill.skillName}.`);
            return;
        }

        try {
            setSaving((previous) => ({
                ...previous,
                [skill.skillName]: true
            }));

            setError("");
            setMessage("");

            await api.post(`/skill-assessments/${userId}`, {
                skillName: skill.skillName,
                category: skill.category,
                proficiency: proficiency
            });

            setMessage(`${skill.skillName} assessment saved successfully!`);

        } catch (err) {
            console.error("Error saving assessment:", err);

            setError(
                err.response?.data?.message ||
                "Unable to save assessment. Please try again."
            );

        } finally {
            setSaving((previous) => ({
                ...previous,
                [skill.skillName]: false
            }));
        }
    };

    if (loading) {
        return (
            <div className="assessment-loading">
                Loading your skills...
            </div>
        );
    }

    return (
        <div className="skill-assessment-page">

            <div className="assessment-header">
                <div>
                    <span className="assessment-label">
                        SKILL DEVELOPMENT
                    </span>

                    <h1>Skill Assessment</h1>

                    <p>
                        Evaluate your technical skills and track
                        your current proficiency levels.
                    </p>
                </div>
            </div>

            {message && (
                <div className="assessment-message success">
                    {message}
                </div>
            )}

            {error && (
                <div className="assessment-message error">
                    {error}
                </div>
            )}

            <div className="assessment-summary">
                <div className="summary-card">
                    <span>Total Skills</span>
                    <h2>{skills.length}</h2>
                </div>

                <div className="summary-card">
                    <span>Assessed Skills</span>
                    <h2>{Object.keys(assessments).length}</h2>
                </div>

                <div className="summary-card">
                    <span>Not Assessed</span>
                    <h2>
                        {Math.max(
                            0,
                            skills.length - Object.keys(assessments).length
                        )}
                    </h2>
                </div>
            </div>

            <div className="assessment-section-heading">
                <div>
                    <h2>Your Technical Skills</h2>
                    <p>Select your current proficiency for each skill.</p>
                </div>
            </div>

            <div className="assessment-skills-grid">

                {skills.map((skill) => {

                    const selectedLevel =
                        assessments[skill.skillName] || "";

                    return (
                        <div className="assessment-skill-card" key={skill.id}>

                            <div className="skill-card-top">
                                <div className="skill-icon">
                                    {skill.skillName.charAt(0).toUpperCase()}
                                </div>

                                <span className="skill-category">
                                    {skill.category}
                                </span>
                            </div>

                            <h3>{skill.skillName}</h3>

                            <label>
                                Current Proficiency
                            </label>

                            <select
                                value={selectedLevel}
                                onChange={(e) =>
                                    handleProficiencyChange(
                                        skill.skillName,
                                        e.target.value
                                    )
                                }
                            >
                                <option value="" disabled>
                                    Select proficiency
                                </option>

                                <option value="Beginner">
                                    Beginner
                                </option>

                                <option value="Intermediate">
                                    Intermediate
                                </option>

                                <option value="Advanced">
                                    Advanced
                                </option>
                            </select>

                            <button
                                className="assessment-save-button"
                                onClick={() => handleSave(skill)}
                                disabled={!!saving[skill.skillName]}
                            >
                                {saving[skill.skillName]
                                    ? "Saving..."
                                    : "Save Assessment"}
                            </button>

                        </div>
                    );
                })}

            </div>

        </div>
    );
}

export default SkillAssessment;
