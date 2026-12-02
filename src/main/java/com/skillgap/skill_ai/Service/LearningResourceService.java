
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

    // Add a resource to a roadmap task
   
public LearningResourceResponse addResource(
        Long roadmapId,
        LearningResource resource) {

    LearningRoadmap roadmap = roadmapRepository
            .findById(roadmapId)
            .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Learning roadmap not found"
            ));

    // Check for duplicate resource title
    boolean alreadyExists =
            resourceRepository.existsByRoadmapIdAndTitleIgnoreCase(
                    roadmapId,
                    resource.getTitle()
            );

    if (alreadyExists) {
        throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "A learning resource with this title already exists for this roadmap"
        );
    }

    resource.setRoadmap(roadmap);

    LearningResource savedResource =
            resourceRepository.save(resource);

    return convertToResponse(savedResource);
}


    // Get resources for one roadmap task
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

    // Get all resources belonging to a user's roadmap
    public List<LearningResourceResponse> getResourcesByUser(Long userId) {

        return resourceRepository.findByRoadmap_User_Id(userId)
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    // Update an existing learning resource
    public LearningResourceResponse updateResource(
            Long resourceId, LearningResource updatedResource) {

        LearningResource existingResource =
                resourceRepository.findById(resourceId)
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Learning resource not found"
                        ));

        existingResource.setTitle(updatedResource.getTitle());
        existingResource.setDescription(updatedResource.getDescription());
        existingResource.setResourceType(updatedResource.getResourceType());
        existingResource.setResourceUrl(updatedResource.getResourceUrl());
        existingResource.setEstimatedDuration(
                updatedResource.getEstimatedDuration()
        );

        LearningResource savedResource =
                resourceRepository.save(existingResource);

        return convertToResponse(savedResource);
    }

    // Delete a learning resource by ID
    public void deleteResource(Long resourceId) {

        LearningResource resource = resourceRepository.findById(resourceId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Learning resource not found"
                ));

        resourceRepository.delete(resource);
    }

    // Convert entity into response DTO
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
