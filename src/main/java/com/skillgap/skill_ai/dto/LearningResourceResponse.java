package com.skillgap.skill_ai.dto;

public class LearningResourceResponse {

    private Long id;
    private String title;
    private String description;
    private String resourceType;
    private String resourceUrl;
    private String estimatedDuration;
    private Long roadmapId;
    private String skillName;

    public LearningResourceResponse() {
    }

    public LearningResourceResponse(
            Long id,
            String title,
            String description,
            String resourceType,
            String resourceUrl,
            String estimatedDuration,
            Long roadmapId,
            String skillName) {

        this.id = id;
        this.title = title;
        this.description = description;
        this.resourceType = resourceType;
        this.resourceUrl = resourceUrl;
        this.estimatedDuration = estimatedDuration;
        this.roadmapId = roadmapId;
        this.skillName = skillName;
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getResourceType() {
        return resourceType;
    }

    public String getResourceUrl() {
        return resourceUrl;
    }

    public String getEstimatedDuration() {
        return estimatedDuration;
    }

    public Long getRoadmapId() {
        return roadmapId;
    }

    public String getSkillName() {
        return skillName;
    }
}