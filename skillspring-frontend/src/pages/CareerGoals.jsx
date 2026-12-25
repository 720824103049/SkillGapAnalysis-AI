
import { useEffect, useMemo, useState } from "react";
import api from "../services/api";
import "../styles/CareerGoals.css";

function CareerGoals() {

    const [careerGoals, setCareerGoals] = useState([]);
    const [selectedGoal, setSelectedGoal] = useState(null);
    const [currentCareer, setCurrentCareer] = useState(null);

    const [activeCategory, setActiveCategory] = useState("All");
    const [searchTerm, setSearchTerm] = useState("");

    const [viewingCareer, setViewingCareer] = useState(null);
    const [requiredSkills, setRequiredSkills] = useState([]);

    const [loading, setLoading] = useState(true);
    const [loadingSkills, setLoadingSkills] = useState(false);
    const [saving, setSaving] = useState(false);

    const [error, setError] = useState("");
    const [message, setMessage] = useState("");

    const userId = localStorage.getItem("userId");

    // Career categories
    const categories = [
        "All",
        "Software Development",
        "Data & AI",
        "Cybersecurity",
        "Cloud & DevOps",
        "Database & Infrastructure",
        "Design & Product"
    ];

    // Career icons
    const careerIcons = {
        "Java Backend Developer": "☕",
        "Full Stack Developer": "💻",
        "Frontend Developer": "🎨",
        "Backend Developer": "⚙️",
        "Android Developer": "📱",
        "Software Engineer": "💻",
        "Data Scientist": "📊",
        "AI/ML Engineer": "🤖",
        "Data Analyst": "📈",
        "Generative AI Engineer": "✨",
        "Data Engineer": "🗄️",
        "Cybersecurity Analyst": "🛡️",
        "Ethical Hacker": "🔐",
        "Security Engineer": "🔒",
        "SOC Analyst": "👨‍💻",
        "Cloud Engineer": "☁️",
        "DevOps Engineer": "🚀",
        "Site Reliability Engineer": "🖥️",
        "Database Administrator": "🗃️",
        "Database Engineer": "💾",
        "Network Engineer": "🌐",
        "UI/UX Designer": "🎨",
        "Product Manager": "📋",
        "Business Analyst": "📊"
    };

    // Load all available careers
    useEffect(() => {

        const fetchCareerGoals = async () => {

            try {

                setError("");

                const response = await api.get("/career-goals");

                setCareerGoals(response.data);

            } catch (err) {

                console.error("Career goals error:", err);

                setError(
                    err.response?.status === 401
                        ? "Your session has expired. Please log in again."
                        : "Unable to load careers. Please try again."
                );

            } finally {

                setLoading(false);

            }
        };

        fetchCareerGoals();

    }, []);

    // Load the user's previously saved career
    useEffect(() => {

        const fetchUserCareer = async () => {

            if (!userId) {
                return;
            }

            try {

                const response = await api.get(`/users/${userId}`);

                const savedCareer = response.data.careerGoal || null;

                setCurrentCareer(savedCareer);

                // Automatically highlight the saved career
                setSelectedGoal(savedCareer);

            } catch (err) {

                console.error("Unable to load saved career:", err);

            }
        };

        fetchUserCareer();

    }, [userId]);

    // Filter careers by category and search
    const filteredCareers = useMemo(() => {

        return careerGoals.filter((career) => {

            const matchesCategory =
                activeCategory === "All" ||
                career.category?.toLowerCase() ===
                activeCategory.toLowerCase();

            const keyword = searchTerm.trim().toLowerCase();

            const matchesSearch =
                !keyword ||
                career.careerName?.toLowerCase().includes(keyword) ||
                career.description?.toLowerCase().includes(keyword);

            return matchesCategory && matchesSearch;

        });

    }, [careerGoals, activeCategory, searchTerm]);

    // Select a career
    const handleSelect = (career) => {

        setSelectedGoal(career);
        setMessage("");
        setError("");

    };

    // Load required skills for a career
    const handleViewSkills = async (career) => {

        setViewingCareer(career);
        setRequiredSkills([]);
        setError("");
        setLoadingSkills(true);

        try {

            const response = await api.get(
                `/career-goals/${career.id}/required-skills`
            );

            setRequiredSkills(response.data);

        } catch (err) {

            console.error("Required skills error:", err);

            setError("Unable to load required skills. Please try again.");

        } finally {

            setLoadingSkills(false);

        }
    };

    // Save selected career to the user's profile
    const handleSave = async () => {

        if (!selectedGoal) {

            setError("Please select a career first.");

            return;
        }

        if (!userId) {

            setError("User information not found. Please log in again.");

            return;
        }

        try {

            setSaving(true);
            setError("");
            setMessage("");

            await api.put(
                `/users/${userId}/career-goal/${selectedGoal.id}`
            );

            // Update the current career immediately
            setCurrentCareer(selectedGoal);

            setMessage(
                `Your career goal "${selectedGoal.careerName}" has been saved successfully!`
            );

        } catch (err) {

            console.error("Save career error:", err);

            setError(
                err.response?.data?.message ||
                "Unable to save your career goal. Please try again."
            );

        } finally {

            setSaving(false);

        }
    };

    if (loading) {

        return (
            <div className="career-message">
                Loading Career Explorer...
            </div>
        );

    }

    return (

        <section className="career-page">

            {/* Page introduction */}
            <div className="career-intro">

                <span className="career-eyebrow">
                    YOUR FUTURE STARTS HERE
                </span>

                <h2>Explore Career Paths</h2>

                <p>
                    Discover opportunities across technology,
                    data, cybersecurity, cloud and design.
                    Find your direction and build the skills
                    needed to reach your career goals.
                </p>

            </div>

            {/* Error message */}
            {error && (

                <div className="career-alert career-error">
                    {error}
                </div>

            )}

            {/* Success message */}
            {message && (

                <div className="career-alert career-success">
                    {message}
                </div>

            )}

            {/* Current career information */}
            {currentCareer && (

                <div className="current-career-panel">

                    <div className="current-career-icon">
                        {careerIcons[currentCareer.careerName] || "✦"}
                    </div>

                    <div>
                        <span>YOUR CURRENT CAREER</span>

                        <h3>{currentCareer.careerName}</h3>

                        <p>{currentCareer.category}</p>
                    </div>

                    <span className="current-career-status">
                        Active Career
                    </span>

                </div>

            )}

            {/* Search */}
            <div className="career-search">

                <span>⌕</span>

                <input
                    type="text"
                    placeholder="Search careers, skills or descriptions..."
                    value={searchTerm}
                    onChange={(e) => setSearchTerm(e.target.value)}
                />

                {searchTerm && (

                    <button
                        type="button"
                        onClick={() => setSearchTerm("")}
                    >
                        ✕
                    </button>

                )}

            </div>

            {/* Category filters */}
            <div className="career-categories">

                {categories.map((category) => (

                    <button
                        type="button"
                        key={category}
                        className={
                            activeCategory === category
                                ? "career-category active"
                                : "career-category"
                        }
                        onClick={() => setActiveCategory(category)}
                    >
                        {category}
                    </button>

                ))}

            </div>

            {/* Results heading */}
            <div className="career-results-heading">

                <h3>
                    {activeCategory === "All"
                        ? "All Career Paths"
                        : activeCategory}
                </h3>

                <span>
                    {filteredCareers.length} careers found
                </span>

            </div>

            {/* Career cards */}
            {filteredCareers.length === 0 ? (

                <div className="career-message">
                    No careers found. Try another search or category.
                </div>

            ) : (

                <div className="career-grid">

                    {filteredCareers.map((career) => {

                        const isCurrentCareer =
                            currentCareer?.id === career.id;

                        const isSelected =
                            selectedGoal?.id === career.id;

                        return (

                            <article
                                className={`career-card ${
                                    isSelected
                                        ? "career-card-selected"
                                        : ""
                                }`}
                                key={career.id}
                            >

                                <div className="career-card-top">

                                    <div className="career-icon">
                                        {careerIcons[career.careerName] || "✦"}
                                    </div>

                                    {isCurrentCareer && (

                                        <span className="career-selected-badge">
                                            ✓ Current Career
                                        </span>

                                    )}

                                </div>

                                <span className="career-card-category">
                                    {career.category}
                                </span>

                                <h3>{career.careerName}</h3>

                                <p>{career.description}</p>

                                <div className="career-card-actions">

                                    <button
                                        type="button"
                                        className="career-view-button"
                                        onClick={() => handleViewSkills(career)}
                                    >
                                        View Required Skills
                                    </button>

                                    <button
                                        type="button"
                                        className="career-select-button"
                                        onClick={() => handleSelect(career)}
                                    >
                                        {isSelected
                                            ? "Selected ✓"
                                            : "Select Career"}
                                    </button>

                                </div>

                            </article>

                        );

                    })}

                </div>

            )}

            {/* Required skills panel */}
            {viewingCareer && (

                <div className="career-details">

                    <div className="career-details-header">

                        <div>

                            <span className="career-eyebrow">
                                CAREER SKILL REQUIREMENTS
                            </span>

                            <h3>{viewingCareer.careerName}</h3>

                            <p>
                                Skills and proficiency levels
                                required for this career.
                            </p>

                        </div>

                        <button
                            type="button"
                            className="career-close-button"
                            onClick={() => {

                                setViewingCareer(null);
                                setRequiredSkills([]);

                            }}
                        >
                            ✕
                        </button>

                    </div>

                    {loadingSkills ? (

                        <div className="career-message">
                            Loading required skills...
                        </div>

                    ) : requiredSkills.length === 0 ? (

                        <div className="career-message">
                            No required skills have been added for this career yet.
                        </div>

                    ) : (

                        <div className="required-skills-list">

                            {requiredSkills.map((item) => (

                                <div
                                    className="required-skill-item"
                                    key={item.id}
                                >

                                    <div>

                                        <h4>
                                            {item.skill.skillName}
                                        </h4>

                                        <span>
                                            {item.skill.category}
                                        </span>

                                    </div>

                                    <span
                                        className={`proficiency-badge ${
                                            item.requiredProficiency
                                                .toLowerCase()
                                        }`}
                                    >
                                        {item.requiredProficiency}
                                    </span>

                                </div>

                            ))}

                        </div>

                    )}

                    <button
                        type="button"
                        className="career-select-button career-detail-select"
                        onClick={() => handleSelect(viewingCareer)}
                    >
                        Select This Career
                    </button>

                </div>

            )}

            {/* Save career section */}
            <div className="career-save-section">

                <div>

                    <h3>
                        {selectedGoal
                            ? selectedGoal.careerName
                            : "Ready to begin your journey?"}
                    </h3>

                    <p>
                        {selectedGoal
                            ? currentCareer?.id === selectedGoal.id
                                ? "This is your currently saved career."
                                : "Save this career to update your learning journey."
                            : "Choose a career path to get started."}
                    </p>

                </div>

                <button
                    type="button"
                    className="career-save-button"
                    onClick={handleSave}
                    disabled={
                        !selectedGoal ||
                        saving ||
                        currentCareer?.id === selectedGoal.id
                    }
                >
                    {saving
                        ? "Saving..."
                        : currentCareer?.id === selectedGoal?.id
                            ? "Current Career ✓"
                            : "Save Career Goal →"}
                </button>

            </div>

        </section>

    );

}

export default CareerGoals;
