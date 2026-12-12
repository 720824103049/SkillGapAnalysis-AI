
package com.skillgap.skill_ai.Controller;

import com.skillgap.skill_ai.Service.OpenAIService;
import com.skillgap.skill_ai.Service.LearningResourceService;
import com.skillgap.skill_ai.dto.LearningResourceRecommendationResponse;
import com.skillgap.skill_ai.dto.LearningResourceResponse;
import com.skillgap.skill_ai.entity.LearningResource;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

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

    // Generate AI learning resource recommendations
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

            return ResponseEntity.ok(recommendations);

        } catch (ResponseStatusException e) {
            return ResponseEntity.status(e.getStatusCode())
                    .body(e.getReason());

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(e.getMessage());

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Failed to generate recommendations: " + e.getMessage());
        }
    }

    // Save AI recommendations
    @PostMapping("/save/{userId}")
    public ResponseEntity<?> saveRecommendations(
            @PathVariable Long userId,
            @RequestBody List<LearningResourceRecommendationResponse> recommendations) {

        try {
            if (userId == null || userId <= 0) {
                return ResponseEntity.badRequest().body("Invalid user ID");
            }

            if (recommendations == null || recommendations.isEmpty()) {
                return ResponseEntity.badRequest()
                        .body("No recommendations provided");
            }

            List<LearningResourceResponse> savedResources = new ArrayList<>();
            List<String> skippedDuplicates = new ArrayList<>();

            for (LearningResourceRecommendationResponse recommendation : recommendations) {

                if (recommendation == null
                        || recommendation.getRoadmapId() == null
                        || recommendation.getTitle() == null
                        || recommendation.getDescription() == null
                        || recommendation.getResourceType() == null
                        || recommendation.getResourceUrl() == null
                        || recommendation.getEstimatedDuration() == null) {

                    return ResponseEntity.badRequest()
                            .body("Invalid recommendation data");
                }

                learningResourceService.validateRoadmapOwnership(
                        recommendation.getRoadmapId(), userId);

                LearningResource resource = new LearningResource();
                resource.setTitle(recommendation.getTitle());
                resource.setDescription(recommendation.getDescription());
                resource.setResourceType(recommendation.getResourceType());
                resource.setResourceUrl(recommendation.getResourceUrl());
                resource.setEstimatedDuration(recommendation.getEstimatedDuration());

                try {
                    LearningResourceResponse saved =
                            learningResourceService.addResource(
                                    recommendation.getRoadmapId(), resource);

                    savedResources.add(saved);

                } catch (ResponseStatusException e) {
                    if (e.getStatusCode() == HttpStatus.CONFLICT) {
                        skippedDuplicates.add(recommendation.getTitle());
                    } else {
                        throw e;
                    }
                }
            }

            Map<String, Object> response = new LinkedHashMap<>();
            response.put("message", "AI recommendations processed successfully");
            response.put("savedCount", savedResources.size());
            response.put("skippedCount", skippedDuplicates.size());
            response.put("savedResources", savedResources);
            response.put("skippedDuplicates", skippedDuplicates);

            HttpStatus status = savedResources.isEmpty()
                    ? HttpStatus.OK
                    : HttpStatus.CREATED;

            return ResponseEntity.status(status).body(response);

        } catch (ResponseStatusException e) {
            return ResponseEntity.status(e.getStatusCode()).body(e.getReason());

        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Failed to save recommendations: " + e.getMessage());
        }
    }
}
