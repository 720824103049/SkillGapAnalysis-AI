
package com.skillgap.skill_ai.Controller;

import com.skillgap.skill_ai.Service.OpenAIService;
import com.skillgap.skill_ai.Service.LearningResourceService;
import com.skillgap.skill_ai.dto.LearningResourceRecommendationResponse;
import com.skillgap.skill_ai.entity.LearningResource;
import com.skillgap.skill_ai.dto.LearningResourceResponse;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/learning-resource-recommendations")
public class LearningResourceRecommendationController {

    private final OpenAIService openAIService;
    private final LearningResourceService learningResourceService;

    public LearningResourceRecommendationController(
            OpenAIService openAIService,
            LearningResourceService learningResourceService) {

        this.openAIService = openAIService;
        this.learningResourceService = learningResourceService;
    }

    // Generate AI recommendations
    @GetMapping("/{userId}")
    public ResponseEntity<?> getRecommendations(
            @PathVariable Long userId) {

        try {
            if (userId == null || userId <= 0) {
                return ResponseEntity.badRequest()
                        .body("Invalid user ID");
            }

            List<LearningResourceRecommendationResponse> recommendations =
                    openAIService.generateLearningResourceRecommendations(userId);

            if (recommendations.isEmpty()) {
                return ResponseEntity.ok(
                        "No pending roadmap tasks found for recommendations."
                );
            }

            return ResponseEntity.ok(recommendations);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(e.getMessage());

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Failed to generate recommendations: " + e.getMessage());
        }
    }

    // Generate and save AI recommendations
    @PostMapping("/save/{userId}")
    public ResponseEntity<?> saveRecommendations(
            @PathVariable Long userId) {

        try {
            if (userId == null || userId <= 0) {
                return ResponseEntity.badRequest()
                        .body("Invalid user ID");
            }

            List<LearningResourceRecommendationResponse> recommendations =
                    openAIService.generateLearningResourceRecommendations(userId);

            if (recommendations.isEmpty()) {
                return ResponseEntity.ok(
                        "No recommendations available to save."
                );
            }

            List<LearningResourceResponse> savedResources =
                    new ArrayList<>();

            for (LearningResourceRecommendationResponse recommendation
                    : recommendations) {

                LearningResource resource = new LearningResource();

                resource.setTitle(recommendation.getTitle());
                resource.setDescription(recommendation.getDescription());
                resource.setResourceType(recommendation.getResourceType());
                resource.setResourceUrl(recommendation.getResourceUrl());
                resource.setEstimatedDuration(
                        recommendation.getEstimatedDuration()
                );

                LearningResourceResponse saved =
                        learningResourceService.addResource(
                                recommendation.getRoadmapId(),
                                resource
                        );

                savedResources.add(saved);
            }

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(savedResources);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(e.getMessage());

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Failed to save recommendations: " + e.getMessage());
        }
    }
}
