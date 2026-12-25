
package com.skillgap.skill_ai.Service;

import com.skillgap.skill_ai.entity.CareerGoal;
import com.skillgap.skill_ai.Repository.CareerGoalRepository;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CareerGoalService {

    private final CareerGoalRepository careerGoalRepository;

    public CareerGoalService(CareerGoalRepository careerGoalRepository) {
        this.careerGoalRepository = careerGoalRepository;
    }

    // Create a new career goal
    public CareerGoal createCareerGoal(CareerGoal careerGoal) {

        if (careerGoal.getCareerName() == null ||
                careerGoal.getCareerName().isBlank()) {
            throw new IllegalArgumentException("Career name is required.");
        }

        return careerGoalRepository.save(careerGoal);
    }

    // Get all career goals
    public List<CareerGoal> getAllCareerGoals() {

        return careerGoalRepository.findAll();
    }

    // Get career goal by ID
    public CareerGoal getCareerGoalById(Long id) {

        return careerGoalRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Career goal not found with ID: " + id
                        ));
    }

    // Get careers by category
    public List<CareerGoal> getCareersByCategory(String category) {

        if (category == null || category.isBlank()) {
            throw new IllegalArgumentException(
                    "Category cannot be empty."
            );
        }

        return careerGoalRepository.findByCategoryIgnoreCase(
                category.trim()
        );
    }

    // Search careers by name or description
    public List<CareerGoal> searchCareers(String keyword) {

        if (keyword == null || keyword.isBlank()) {
            return getAllCareerGoals();
        }

        String searchKeyword = keyword.trim();

        return careerGoalRepository
                .findByCareerNameContainingIgnoreCaseOrDescriptionContainingIgnoreCase(
                        searchKeyword,
                        searchKeyword
                );
    }
}
