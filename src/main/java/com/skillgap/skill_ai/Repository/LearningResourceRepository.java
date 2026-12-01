
package com.skillgap.skill_ai.Repository;

import com.skillgap.skill_ai.entity.LearningResource;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LearningResourceRepository
        extends JpaRepository<LearningResource, Long> {

    List<LearningResource> findByRoadmapId(Long roadmapId);
}
