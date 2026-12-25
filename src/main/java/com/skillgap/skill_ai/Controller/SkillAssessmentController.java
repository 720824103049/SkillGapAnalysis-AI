
package com.skillgap.skill_ai.Controller;

import com.skillgap.skill_ai.Service.SkillAssessmentService;
import com.skillgap.skill_ai.dto.SkillAssessmentRequest;
import com.skillgap.skill_ai.dto.SkillAssessmentResponse;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/skill-assessments")
public class SkillAssessmentController {

    private final SkillAssessmentService skillAssessmentService;

    public SkillAssessmentController(
            SkillAssessmentService skillAssessmentService) {
        this.skillAssessmentService = skillAssessmentService;
    }

    @PostMapping("/{userId}")
    @ResponseStatus(HttpStatus.CREATED)
    public SkillAssessmentResponse saveAssessment(
            @PathVariable Long userId,
            @Valid @RequestBody SkillAssessmentRequest request) {

        return skillAssessmentService.saveAssessment(userId, request);
    }

    @GetMapping("/{userId}")
    public List<SkillAssessmentResponse> getAssessments(
            @PathVariable Long userId) {

        return skillAssessmentService.getAssessments(userId);
    }
}
