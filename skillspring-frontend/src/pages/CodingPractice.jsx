
import { useState } from "react";
import Editor from "@monaco-editor/react";
import api from "../services/api";
import "../styles/CodingPractice.css";

function CodingPractice() {

    const [code, setCode] = useState(
`public class Main {
    public static void main(String[] args) {

        String input = "hello";

        // Write your solution here

    }
}`
    );

    const [customInput, setCustomInput] = useState("");
    const [output, setOutput] = useState(
        "Your program output will appear here."
    );

    const [language, setLanguage] = useState("java");
    const [isRunning, setIsRunning] = useState(false);
    const [executionDetails, setExecutionDetails] = useState(null);
    const [executionError, setExecutionError] = useState("");

    const handleRun = async () => {

        if (!code.trim()) {
            setOutput("Please write some code before running.");
            return;
        }

        setIsRunning(true);
        setExecutionError("");
        setExecutionDetails(null);
        setOutput("Executing your program...");

        try {

            const response = await api.post(
                "/code-execution/run",
                {
                    language: language,
                    version: "15.0.2",
                    code: code,
                    stdin: customInput
                }
            );

            const result = response.data;

            setExecutionDetails({
                exitCode: result.exitCode,
                executionTime: result.executionTime,
                memory: result.memory
            });

            const programOutput = result.output || "";
            const programError = result.error || "";

            if (programOutput && programError) {
                setOutput(
                    programOutput + "\n" + programError
                );
            } else if (programOutput) {
                setOutput(programOutput);
            } else if (programError) {
                setOutput(programError);
            } else {
                setOutput(
                    result.exitCode === 0
                        ? "Program executed successfully. No output."
                        : "Program finished without producing output."
                );
            }

        } catch (error) {

            console.error("Code execution error:", error);

            if (error.response) {

                const message =
                    error.response.data?.message ||
                    error.response.data?.error ||
                    `Server error: ${error.response.status}`;

                setExecutionError(message);
                setOutput("Code execution failed.");

            } else if (error.request) {

                setExecutionError(
                    "Unable to connect to the backend. Make sure Spring Boot is running."
                );

                setOutput("Connection failed.");

            } else {

                setExecutionError(error.message);
                setOutput("Something went wrong.");

            }

        } finally {

            setIsRunning(false);

        }
    };

    return (
        <div className="coding-practice-page">

            {/* HEADER */}
            <div className="coding-header">
                <div>
                    <span className="coding-label">
                        PRACTICE AND IMPROVE
                    </span>

                    <h1>Coding Practice</h1>

                    <p>
                        Solve programming challenges and strengthen
                        your problem-solving skills.
                    </p>
                </div>
            </div>

            {/* WORKSPACE */}
            <div className="coding-workspace">

                {/* LEFT PANEL */}
                <div className="problem-panel">

                    <div className="problem-top">
                        <span>Problem 01</span>

                        <span className="difficulty easy">
                            Easy
                        </span>
                    </div>

                    <h2>Reverse a String</h2>

                    <p className="problem-description">
                        Write a Java program to reverse a given
                        string without using the built-in reverse
                        method.
                    </p>

                    <div className="problem-subheading">
                        Example
                    </div>

                    <div className="example-box">
                        <p>
                            <strong>Input:</strong> hello
                        </p>

                        <p>
                            <strong>Output:</strong> olleh
                        </p>
                    </div>

                    <div className="problem-subheading">
                        Instructions
                    </div>

                    <ul className="problem-instructions">
                        <li>Read the input string.</li>
                        <li>Reverse the characters.</li>
                        <li>Print the reversed string.</li>
                        <li>Do not use StringBuilder.reverse().</li>
                    </ul>

                </div>

                {/* RIGHT PANEL */}
                <div className="editor-panel">

                    <div className="editor-toolbar">

                        <div className="editor-language">
                            <span className="language-dot"></span>

                            <select
                                value={language}
                                onChange={(e) =>
                                    setLanguage(e.target.value)
                                }
                            >
                                <option value="java">Java</option>
                            </select>
                        </div>

                        <span className="editor-file-name">
                            Main.java
                        </span>

                    </div>

                    {/* MONACO EDITOR */}
                    <div className="monaco-container">

                        <Editor
                            height="430px"
                            language={language}
                            theme="vs-dark"
                            value={code}
                            onChange={(value) =>
                                setCode(value || "")
                            }
                            options={{
                                fontSize: 14,
                                minimap: { enabled: false },
                                automaticLayout: true,
                                scrollBeyondLastLine: false,
                                wordWrap: "on",
                                tabSize: 4,
                                padding: {
                                    top: 16
                                }
                            }}
                        />

                    </div>

                    {/* CUSTOM INPUT */}
                    <div className="input-section">

                        <h3>Custom Input</h3>

                        <textarea
                            value={customInput}
                            onChange={(e) =>
                                setCustomInput(e.target.value)
                            }
                            placeholder="Enter your program input here..."
                        />

                    </div>

                    {/* RUN BUTTON */}
                    <div className="editor-actions">

                        <button
                            className="run-code-button"
                            onClick={handleRun}
                            disabled={isRunning}
                        >
                            {isRunning
                                ? "⏳ Running..."
                                : "▶ Run Code"}
                        </button>

                    </div>

                    {/* OUTPUT */}
                    <div className="output-section">

                        <div className="output-heading">
                            <h3>Console Output</h3>
                            <span>OUTPUT</span>
                        </div>

                        <pre>{output}</pre>

                        {executionError && (
                            <p style={{ color: "#ef4444" }}>
                                {executionError}
                            </p>
                        )}

                        {/* EXECUTION DETAILS */}
                        {executionDetails && (
                            <div style={{
                                display: "flex",
                                gap: "20px",
                                flexWrap: "wrap",
                                marginTop: "15px",
                                fontSize: "13px"
                            }}>

                                <span>
                                    Exit Code:{" "}
                                    {executionDetails.exitCode ?? "N/A"}
                                </span>

                                <span>
                                    CPU Time:{" "}
                                    {executionDetails.executionTime ?? "N/A"}
                                    {" "}ms
                                </span>

                                <span>
                                    Memory:{" "}
                                    {executionDetails.memory != null
                                        ? `${(
                                            executionDetails.memory /
                                            (1024 * 1024)
                                        ).toFixed(2)} MB`
                                        : "N/A"}
                                </span>

                            </div>
                        )}

                    </div>

                </div>

            </div>

        </div>
    );
}

export default CodingPractice;
