
package com.skillgap.skill_ai.dto;

import jakarta.validation.constraints.NotBlank;

public class SkillAssessmentRequest {

    @NotBlank(message = "Skill name cannot be empty")
    private String skillName;

    @NotBlank(message = "Proficiency cannot be empty")
    private String proficiency;

    private String category;

    public SkillAssessmentRequest() {
    }

    public SkillAssessmentRequest(String skillName, String proficiency, String category) {
        this.skillName = skillName;
        this.proficiency = proficiency;
        this.category = category;
    }

    public String getSkillName() {
        return skillName;
    }

    public void setSkillName(String skillName) {
        this.skillName = skillName;
    }

    public String getProficiency() {
        return proficiency;
    }

    public void setProficiency(String proficiency) {
        this.proficiency = proficiency;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }
}
