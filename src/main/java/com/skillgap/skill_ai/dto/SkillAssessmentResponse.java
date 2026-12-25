
package com.skillgap.skill_ai.dto;

public class SkillAssessmentResponse {

    private Long id;
    private String skillName;
    private String category;
    private String proficiency;

    public SkillAssessmentResponse() {
    }

    public SkillAssessmentResponse(
            Long id,
            String skillName,
            String category,
            String proficiency) {

        this.id = id;
        this.skillName = skillName;
        this.category = category;
        this.proficiency = proficiency;
    }

    public Long getId() {
        return id;
    }

    public String getSkillName() {
        return skillName;
    }

    public String getCategory() {
        return category;
    }

    public String getProficiency() {
        return proficiency;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setSkillName(String skillName) {
        this.skillName = skillName;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public void setProficiency(String proficiency) {
        this.proficiency = proficiency;
    }
}
