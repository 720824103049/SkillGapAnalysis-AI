
package com.skillgap.skill_ai.Repository;

import com.skillgap.skill_ai.entity.LearningResource;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LearningResourceRepository
        extends JpaRepository<LearningResource, Long> {

    // Get resources belonging to one roadmap task
    List<LearningResource> findByRoadmapId(Long roadmapId);

    // Get all resources belonging to a user's roadmap
    List<LearningResource> findByRoadmap_User_Id(Long userId);

    // Check whether a resource with the same title exists
    boolean existsByRoadmapIdAndTitleIgnoreCase(
            Long roadmapId,
            String title
    );
}
