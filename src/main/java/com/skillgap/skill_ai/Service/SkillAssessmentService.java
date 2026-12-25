
package com.skillgap.skill_ai.Service;

import com.skillgap.skill_ai.Repository.SkillRepository;
import com.skillgap.skill_ai.Repository.UserRepository;
import com.skillgap.skill_ai.Repository.UserSkillRepository;
import com.skillgap.skill_ai.dto.SkillAssessmentRequest;
import com.skillgap.skill_ai.dto.SkillAssessmentResponse;
import com.skillgap.skill_ai.entity.Skill;
import com.skillgap.skill_ai.entity.User;
import com.skillgap.skill_ai.entity.UserSkill;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class SkillAssessmentService {

    private final SkillRepository skillRepository;
    private final UserRepository userRepository;
    private final UserSkillRepository userSkillRepository;

    public SkillAssessmentService(
            SkillRepository skillRepository,
            UserRepository userRepository,
            UserSkillRepository userSkillRepository) {

        this.skillRepository = skillRepository;
        this.userRepository = userRepository;
        this.userSkillRepository = userSkillRepository;
    }

    @Transactional
    public SkillAssessmentResponse saveAssessment(
            Long userId,
            SkillAssessmentRequest request) {
        validateUserAccess(userId);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found"));

        String proficiency = request.getProficiency().trim();

        if (!List.of("Beginner", "Intermediate", "Advanced")
                .contains(proficiency)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Proficiency must be Beginner, Intermediate, or Advanced");
        }

        String skillName = request.getSkillName().trim();

        Skill skill = skillRepository.findBySkillNameIgnoreCase(skillName)
                .orElseGet(() -> skillRepository.save(
                        new Skill(skillName, request.getCategory())));

        UserSkill userSkill = userSkillRepository
                .findByUserIdAndSkillId(userId, skill.getId())
                .orElseGet(() -> new UserSkill(user, skill, proficiency));

        userSkill.setProficiency(proficiency);

        UserSkill savedSkill = userSkillRepository.save(userSkill);

        return new SkillAssessmentResponse(
                savedSkill.getId(),
                skill.getSkillName(),
                skill.getCategory(),
                savedSkill.getProficiency());
    }
    private void validateUserAccess(Long userId) {

    Authentication authentication =
            SecurityContextHolder.getContext().getAuthentication();

    String loggedInEmail = authentication.getName();

    User loggedInUser = userRepository.findByEmail(loggedInEmail)
            .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Authenticated user not found"));

    if (!loggedInUser.getId().equals(userId)) {
        throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "You are not allowed to access another user's data");
    }
}

    public List<SkillAssessmentResponse> getAssessments(Long userId) {
        validateUserAccess(userId);
        if (!userRepository.existsById(userId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "User not found");
        }

        return userSkillRepository.findByUserId(userId)
                .stream()
                .map(userSkill -> new SkillAssessmentResponse(
                        userSkill.getId(),
                        userSkill.getSkill().getSkillName(),
                        userSkill.getSkill().getCategory(),
                        userSkill.getProficiency()))
                .toList();
    }
}
