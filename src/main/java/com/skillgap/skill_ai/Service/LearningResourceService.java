
package com.skillgap.skill_ai.Service;

import com.skillgap.skill_ai.Repository.LearningResourceRepository;
import com.skillgap.skill_ai.Repository.LearningRoadmapRepository;
import com.skillgap.skill_ai.dto.LearningResourceResponse;
import com.skillgap.skill_ai.entity.LearningResource;
import com.skillgap.skill_ai.entity.LearningRoadmap;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class LearningResourceService {

    private final LearningResourceRepository resourceRepository;
    private final LearningRoadmapRepository roadmapRepository;

    public LearningResourceService(
            LearningResourceRepository resourceRepository,
            LearningRoadmapRepository roadmapRepository) {

        this.resourceRepository = resourceRepository;
        this.roadmapRepository = roadmapRepository;
    }

    public LearningResourceResponse addResource(
            Long roadmapId, LearningResource resource) {

        LearningRoadmap roadmap = roadmapRepository.findById(roadmapId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Roadmap task not found"
                ));

        resource.setRoadmap(roadmap);

        LearningResource savedResource =
                resourceRepository.save(resource);

        return convertToResponse(savedResource);
    }

    public List<LearningResourceResponse> getResources(Long roadmapId) {

        if (!roadmapRepository.existsById(roadmapId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Roadmap task not found"
            );
        }

        return resourceRepository.findByRoadmapId(roadmapId)
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    private LearningResourceResponse convertToResponse(
            LearningResource resource) {

        return new LearningResourceResponse(
                resource.getId(),
                resource.getTitle(),
                resource.getDescription(),
                resource.getResourceType(),
                resource.getResourceUrl(),
                resource.getEstimatedDuration(),
                resource.getRoadmap().getId(),
                resource.getRoadmap().getSkillName()
        );
    }
}
