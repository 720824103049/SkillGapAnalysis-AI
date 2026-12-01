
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

    @PostMapping("/roadmap/{roadmapId}")
    public LearningResourceResponse addResource(
            @PathVariable Long roadmapId,
            @Valid @RequestBody LearningResource resource) {

        return resourceService.addResource(roadmapId, resource);
    }

    @GetMapping("/roadmap/{roadmapId}")
    public List<LearningResourceResponse> getResources(
            @PathVariable Long roadmapId) {

        return resourceService.getResources(roadmapId);
    }
}
