
package com.skillgap.skill_ai.Service;

import com.skillgap.skill_ai.Repository.LearningResourceRepository;
import com.skillgap.skill_ai.Repository.LearningRoadmapRepository;
import com.skillgap.skill_ai.Repository.UserRepository;

import com.skillgap.skill_ai.dto.LearningResourceResponse;
import com.skillgap.skill_ai.entity.LearningResource;
import com.skillgap.skill_ai.entity.LearningRoadmap;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class LearningResourceService {

    private final LearningResourceRepository resourceRepository;
    private final LearningRoadmapRepository roadmapRepository;
    private final UserRepository userRepository;

    public LearningResourceService(
            LearningResourceRepository resourceRepository,
            LearningRoadmapRepository roadmapRepository,
            UserRepository userRepository) {

        this.resourceRepository = resourceRepository;
        this.roadmapRepository = roadmapRepository;
        this.userRepository = userRepository;
    }

    // Get the currently authenticated user's ID
    private Long getAuthenticatedUserId() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()
                || "anonymousUser".equals(authentication.getName())) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Please log in to access this resource"
            );
        }

        return userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Authenticated user not found"
                )).getId();
    }

    // Verify that a roadmap belongs to the logged-in user
    // Verify that the roadmap belongs to the authenticated user
public void validateRoadmapOwnership(Long roadmapId, Long userId) {

    // Get logged-in user's ID
    Long authenticatedUserId = getAuthenticatedUserId();

    // Verify requested user ID
    if (!authenticatedUserId.equals(userId)) {
        throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "You are not allowed to access another user's data"
        );
    }

    // Verify roadmap ownership
    LearningRoadmap roadmap = roadmapRepository.findById(roadmapId)
            .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Roadmap not found"
            ));

    if (roadmap.getUser() == null
            || !roadmap.getUser().getId().equals(authenticatedUserId)) {

        throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "You are not allowed to access this roadmap"
        );
    }
}
// Verify that the requested user is the logged-in user
private void validateUserAccess(Long userId) {

    Long authenticatedUserId = getAuthenticatedUserId();

    if (!authenticatedUserId.equals(userId)) {
        throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "You are not allowed to access another user's data"
        );
    }
}
    // Verify ownership of a learning resource
    private void validateResourceOwnership(LearningResource resource) {

        Long userId = getAuthenticatedUserId();

        if (resource.getRoadmap() == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Resource roadmap not found"
            );
        }

        validateRoadmapOwnership(
                resource.getRoadmap().getId(),
                userId
        );
    }

    // Add a learning resource
    public LearningResourceResponse addResource(
            Long roadmapId,
            LearningResource resource) {

        Long userId = getAuthenticatedUserId();

        validateRoadmapOwnership(roadmapId, userId);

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

    // Get resources belonging to a roadmap
    public List<LearningResourceResponse> getResources(Long roadmapId) {

        Long userId = getAuthenticatedUserId();

        validateRoadmapOwnership(roadmapId, userId);

        return resourceRepository.findByRoadmapId(roadmapId)
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    // Get all resources belonging to a user
    public List<LearningResourceResponse> getResourcesByUser(Long userId) {

        validateUserAccess(userId);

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

        // Verify ownership before updating
        validateResourceOwnership(existingResource);

        Long roadmapId = existingResource.getRoadmap().getId();

        // Check duplicate title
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

        // Check duplicate URL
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

        // Verify ownership before deleting
        validateResourceOwnership(resource);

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
