
package com.skillgap.skill_ai.Service;

import com.skillgap.skill_ai.dto.SkillGapResponse;
import com.skillgap.skill_ai.dto.RoadmapProgressResponse;
import com.skillgap.skill_ai.entity.*;
import com.skillgap.skill_ai.Repository.*;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.ArrayList;
import java.util.List;

@Service
public class LearningRoadmapService {

    private final LearningRoadmapRepository roadmapRepository;
    private final UserRepository userRepository;
    private final SkillGapService skillGapService;

    public LearningRoadmapService(
            LearningRoadmapRepository roadmapRepository,
            UserRepository userRepository,
            SkillGapService skillGapService) {

        this.roadmapRepository = roadmapRepository;
        this.userRepository = userRepository;
        this.skillGapService = skillGapService;
    }

    // Verify that the logged-in user owns the requested user ID
    private void validateUserAccess(Long userId) {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        String loggedInEmail = authentication.getName();

        User loggedInUser = userRepository.findByEmail(loggedInEmail)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Authenticated user not found"
                ));

        if (!loggedInUser.getId().equals(userId)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You are not allowed to access another user's data"
            );
        }
    }

    // Get roadmap progress
    public RoadmapProgressResponse getRoadmapProgress(Long userId) {

        validateUserAccess(userId);

        userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found"));

        long totalTasks = roadmapRepository.countByUserId(userId);

        long completedTasks =
                roadmapRepository.countByUserIdAndStatus(userId, "Completed");

        long pendingTasks =
                roadmapRepository.countByUserIdAndStatus(userId, "Pending");

        long inProgressTasks =
                roadmapRepository.countByUserIdAndStatus(userId, "In Progress");

        double progressPercentage = 0.0;

        if (totalTasks > 0) {
            progressPercentage =
                    (completedTasks * 100.0) / totalTasks;
        }

        return new RoadmapProgressResponse(
                totalTasks,
                completedTasks,
                pendingTasks,
                inProgressTasks,
                progressPercentage
        );
    }

    // Generate roadmap
    public List<LearningRoadmap> generateRoadmap(Long userId) {

        validateUserAccess(userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found"));

        List<LearningRoadmap> existingRoadmap =
                roadmapRepository.findByUserIdOrderBySequenceOrderAsc(userId);

        if (!existingRoadmap.isEmpty()) {
            return existingRoadmap;
        }

        return createRoadmap(user);
    }

    // Regenerate roadmap
    @Transactional
    public List<LearningRoadmap> regenerateRoadmap(Long userId) {

        validateUserAccess(userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found"));

        roadmapRepository.deleteByUserId(userId);

        return createRoadmap(user);
    }

    // Create roadmap based on skill gaps
    private List<LearningRoadmap> createRoadmap(User user) {

        Long userId = user.getId();

        List<SkillGapResponse> gaps =
                skillGapService.analyzeSkillGap(userId);

        List<LearningRoadmap> roadmapList = new ArrayList<>();

        int sequence = 1;

        for (SkillGapResponse gap : gaps) {

            if (!gap.getStatus().equals("Improve")
                    && !gap.getStatus().equals("Missing")) {
                continue;
            }

            LearningRoadmap roadmap = new LearningRoadmap();

            roadmap.setUser(user);
            roadmap.setSkillName(gap.getSkillName());

            roadmap.setCurrentProficiency(
                    gap.getCurrentProficiency());

            roadmap.setRequiredProficiency(
                    gap.getRequiredProficiency());

            roadmap.setPriority(
                    gap.getCurrentProficiency() == null
                            || gap.getCurrentProficiency().equalsIgnoreCase("Beginner")
                            && gap.getRequiredProficiency().equalsIgnoreCase("Advanced")
                            ? "High" : "Medium");

            roadmap.setRecommendedTopics(
                    getRecommendedTopics(gap.getSkillName()));

            roadmap.setSequenceOrder(sequence++);

            roadmap.setStatus("Pending");

            roadmapList.add(roadmap);
        }

        return roadmapRepository.saveAll(roadmapList);
    }

    // Get user's roadmap
    public List<LearningRoadmap> getRoadmap(Long userId) {

        validateUserAccess(userId);

        userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found"));

        return roadmapRepository
                .findByUserIdOrderBySequenceOrderAsc(userId);
    }

    // Update roadmap progress
    public LearningRoadmap updateProgress(Long roadmapId, String status) {

        LearningRoadmap roadmap = roadmapRepository.findById(roadmapId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Roadmap not found"));

        // Check ownership of the roadmap
        validateUserAccess(roadmap.getUser().getId());

        if (status == null ||
                (!status.equals("Pending")
                && !status.equals("In Progress")
                && !status.equals("Completed"))) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid status. Allowed values: Pending, In Progress, Completed"
            );
        }

        roadmap.setStatus(status);

        return roadmapRepository.save(roadmap);
    }

    // Recommended topics for each skill
    private String getRecommendedTopics(String skillName) {

        switch (skillName.toLowerCase()) {

            case "java":
                return "OOP, Collections, Exception Handling, Streams";

            case "spring boot":
                return "REST API, Spring Data JPA, Dependency Injection, Security";

            case "mysql":
                return "Joins, Subqueries, Indexing, Transactions";

            case "html":
                return "Forms, Semantic HTML, Accessibility";

            case "css":
                return "Flexbox, Grid, Responsive Design";

            case "javascript":
                return "DOM, ES6, Promises, Async/Await";

            case "react":
                return "Components, Props, State, Hooks";

            case "python":
                return "Data Structures, Functions, OOP, Modules";

            default:
                return "Fundamentals, Practical Exercises, Mini Projects";
        }
    }
}
