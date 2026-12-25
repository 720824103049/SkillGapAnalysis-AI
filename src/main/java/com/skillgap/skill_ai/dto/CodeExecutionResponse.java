
package com.skillgap.skill_ai.dto;

public class CodeExecutionResponse {

    private String output;
    private String error;
    private Integer exitCode;
    private Long executionTime;
    private Long memory;

    public CodeExecutionResponse() {
    }

    public CodeExecutionResponse(String output, String error,
                                 Integer exitCode,
                                 Long executionTime, Long memory) {
        this.output = output;
        this.error = error;
        this.exitCode = exitCode;
        this.executionTime = executionTime;
        this.memory = memory;
    }

    public String getOutput() {
        return output;
    }

    public void setOutput(String output) {
        this.output = output;
    }

    public String getError() {
        return error;
    }

    public void setError(String error) {
        this.error = error;
    }

    public Integer getExitCode() {
        return exitCode;
    }

    public void setExitCode(Integer exitCode) {
        this.exitCode = exitCode;
    }

    public Long getExecutionTime() {
        return executionTime;
    }

    public void setExecutionTime(Long executionTime) {
        this.executionTime = executionTime;
    }

    public Long getMemory() {
        return memory;
    }

    public void setMemory(Long memory) {
        this.memory = memory;
    }
}
