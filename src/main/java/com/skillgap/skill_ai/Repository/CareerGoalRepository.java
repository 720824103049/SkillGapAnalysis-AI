
package com.skillgap.skill_ai.Repository;

import com.skillgap.skill_ai.entity.CareerGoal;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CareerGoalRepository extends JpaRepository<CareerGoal, Long> {

    // Find careers belonging to a category
    List<CareerGoal> findByCategoryIgnoreCase(String category);

    // Search careers by name or description
    List<CareerGoal> findByCareerNameContainingIgnoreCaseOrDescriptionContainingIgnoreCase(
            String careerName,
            String description
    );

}
