
package com.skillgap.skill_ai.Controller;

import com.skillgap.skill_ai.Service.LearningResourceService;
import com.skillgap.skill_ai.dto.LearningResourceResponse;
import com.skillgap.skill_ai.entity.LearningResource;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/learning-resources")
public class LearningResourceController {

    private final LearningResourceService resourceService;

    public LearningResourceController(
            LearningResourceService resourceService) {

        this.resourceService = resourceService;
    }

    // Add a learning resource to a roadmap task
    @PostMapping("/roadmap/{roadmapId}")
    public LearningResourceResponse addResource(
            @PathVariable Long roadmapId,
            @Valid @RequestBody LearningResource resource) {

        return resourceService.addResource(roadmapId, resource);
    }

    // Get resources for one roadmap task
    @GetMapping("/roadmap/{roadmapId}")
    public List<LearningResourceResponse> getResources(
            @PathVariable Long roadmapId) {

        return resourceService.getResources(roadmapId);
    }

    // Get all learning resources for one user
    @GetMapping("/user/{userId}")
    public List<LearningResourceResponse> getResourcesByUser(
            @PathVariable Long userId) {

        return resourceService.getResourcesByUser(userId);
    }

    // Update a learning resource
    @PutMapping("/{resourceId}")
    public LearningResourceResponse updateResource(
            @PathVariable Long resourceId,
            @Valid @RequestBody LearningResource resource) {

        return resourceService.updateResource(resourceId, resource);
    }

    // Delete a learning resource
    @DeleteMapping("/{resourceId}")
    public String deleteResource(
            @PathVariable Long resourceId) {

        resourceService.deleteResource(resourceId);

        return "Learning resource deleted successfully";
    }
}
