
package com.skillgap.skill_ai.dto;

public class LearningResourceRecommendationResponse {

    private Long roadmapId;
    private String skillName;
    private String title;
    private String description;
    private String resourceType;
    private String resourceUrl;
    private String estimatedDuration;

    public LearningResourceRecommendationResponse() {
    }

    public LearningResourceRecommendationResponse(
            Long roadmapId,
            String skillName,
            String title,
            String description,
            String resourceType,
            String resourceUrl,
            String estimatedDuration) {

        this.roadmapId = roadmapId;
        this.skillName = skillName;
        this.title = title;
        this.description = description;
        this.resourceType = resourceType;
        this.resourceUrl = resourceUrl;
        this.estimatedDuration = estimatedDuration;
    }

    public Long getRoadmapId() {
        return roadmapId;
    }

    public void setRoadmapId(Long roadmapId) {
        this.roadmapId = roadmapId;
    }

    public String getSkillName() {
        return skillName;
    }

    public void setSkillName(String skillName) {
        this.skillName = skillName;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getResourceType() {
        return resourceType;
    }

    public void setResourceType(String resourceType) {
        this.resourceType = resourceType;
    }

    public String getResourceUrl() {
        return resourceUrl;
    }

    public void setResourceUrl(String resourceUrl) {
        this.resourceUrl = resourceUrl;
    }

    public String getEstimatedDuration() {
        return estimatedDuration;
    }

    public void setEstimatedDuration(String estimatedDuration) {
        this.estimatedDuration = estimatedDuration;
    }
}
