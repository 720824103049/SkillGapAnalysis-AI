
package com.skillgap.skill_ai.Service;

import com.skillgap.skill_ai.entity.User;
import com.skillgap.skill_ai.entity.Skill;
import com.skillgap.skill_ai.entity.UserSkill;
import com.skillgap.skill_ai.Repository.UserRepository;
import com.skillgap.skill_ai.Repository.SkillRepository;
import com.skillgap.skill_ai.Repository.UserSkillRepository;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class UserSkillService {

    private final UserSkillRepository userSkillRepository;
    private final UserRepository userRepository;
    private final SkillRepository skillRepository;

    public UserSkillService(
            UserSkillRepository userSkillRepository,
            UserRepository userRepository,
            SkillRepository skillRepository) {

        this.userSkillRepository = userSkillRepository;
        this.userRepository = userRepository;
        this.skillRepository = skillRepository;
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

    public UserSkill addUserSkill(
            Long userId, Long skillId, String proficiency) {

        validateUserAccess(userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found"));

        Skill skill = skillRepository.findById(skillId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Skill not found"));

        String level = proficiency.trim();

        if (!List.of("Beginner", "Intermediate", "Advanced")
                .contains(level)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Proficiency must be Beginner, Intermediate, or Advanced");
        }

        UserSkill userSkill = userSkillRepository
                .findByUserIdAndSkillId(userId, skillId)
                .orElseGet(() -> new UserSkill(user, skill, level));

        userSkill.setProficiency(level);

        return userSkillRepository.save(userSkill);
    }

    public List<UserSkill> getUserSkills(Long userId) {

        validateUserAccess(userId);

        if (!userRepository.existsById(userId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "User not found");
        }

        return userSkillRepository.findByUserId(userId);
    }
}
