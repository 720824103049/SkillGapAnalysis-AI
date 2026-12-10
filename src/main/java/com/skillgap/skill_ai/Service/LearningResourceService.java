
package com.skillgap.skill_ai.Service;

import com.skillgap.skill_ai.Repository.LearningResourceRepository;
import com.skillgap.skill_ai.Repository.LearningRoadmapRepository;
import com.skillgap.skill_ai.Repository.UserRepository;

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
    private final UserRepository userRepository;

    // Constructor injection
    public LearningResourceService(
            LearningResourceRepository resourceRepository,
            LearningRoadmapRepository roadmapRepository,
            UserRepository userRepository) {

        this.resourceRepository = resourceRepository;
        this.roadmapRepository = roadmapRepository;
        this.userRepository = userRepository;
    }

    // Add a new learning resource
    public LearningResourceResponse addResource(
            Long roadmapId,
            LearningResource resource) {

        LearningRoadmap roadmap = roadmapRepository.findById(roadmapId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Roadmap not found"
                ));

        // Check duplicate title
        if (resourceRepository.existsByRoadmapIdAndTitleIgnoreCase(
                roadmapId, resource.getTitle())) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Resource with this title already exists"
            );
        }

        // Check duplicate URL
        if (resourceRepository.existsByRoadmapIdAndResourceUrlIgnoreCase(
                roadmapId, resource.getResourceUrl())) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Resource with this URL already exists"
            );
        }

        resource.setRoadmap(roadmap);

        LearningResource savedResource =
                resourceRepository.save(resource);

        return convertToResponse(savedResource);
    }

    // Get all resources belonging to a roadmap
    public List<LearningResourceResponse> getResources(Long roadmapId) {

        if (!roadmapRepository.existsById(roadmapId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Roadmap not found"
            );
        }

        return resourceRepository.findByRoadmapId(roadmapId)
                .stream()
                .map(this::convertToResponse)
                .toList();
    }
    // Verify that a roadmap belongs to the requested user
public void validateRoadmapOwnership(Long roadmapId, Long userId) {

    LearningRoadmap roadmap = roadmapRepository.findById(roadmapId)
            .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Roadmap not found"
            ));

    if (roadmap.getUser() == null
            || !roadmap.getUser().getId().equals(userId)) {

        throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "This roadmap does not belong to the requested user"
        );
    }
}

    // Get all resources belonging to a user
    public List<LearningResourceResponse> getResourcesByUser(Long userId) {

        if (!userRepository.existsById(userId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "User not found"
            );
        }

        return resourceRepository.findByRoadmap_User_Id(userId)
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    // Update an existing learning resource
    public LearningResourceResponse updateResource(
            Long resourceId,
            LearningResource updatedResource) {

        LearningResource existingResource =
                resourceRepository.findById(resourceId)
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Learning resource not found"
                        ));

        Long roadmapId = existingResource.getRoadmap().getId();

        // Check duplicate title, excluding current resource
        if (resourceRepository
                .existsByRoadmapIdAndTitleIgnoreCaseAndIdNot(
                        roadmapId,
                        updatedResource.getTitle(),
                        resourceId)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Another resource with this title already exists"
            );
        }

        // Check duplicate URL, excluding current resource
        if (resourceRepository
                .existsByRoadmapIdAndResourceUrlIgnoreCaseAndIdNot(
                        roadmapId,
                        updatedResource.getResourceUrl(),
                        resourceId)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Another resource with this URL already exists"
            );
        }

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

    // Delete a learning resource
    public void deleteResource(Long resourceId) {

        LearningResource resource =
                resourceRepository.findById(resourceId)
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
