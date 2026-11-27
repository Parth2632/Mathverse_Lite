package com.mathverse.service;

import com.mathverse.dto.SettingsDto;
import com.mathverse.entity.Role;
import com.mathverse.entity.User;
import com.mathverse.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Reads and changes the settings a parent chooses for their child:
 * webcam allowed?, questions per round, seconds per question (or no timer).
 * Concepts: service layer, validation with exceptions, immutable lists of allowed values.
 */
@Service
public class SettingsService {

    public static final List<Integer> ALLOWED_ROUND_LENGTHS = List.of(5, 10, 15);
    public static final List<Integer> ALLOWED_TIMERS = List.of(0, 20, 30, 45, 60); // 0 = no timer

    private final UserRepository userRepository;

    public SettingsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public SettingsDto getSettings(Long studentId) {
        return new SettingsDto(findStudent(studentId));
    }

    public SettingsDto updateSettings(Long studentId, SettingsDto settings) {
        if (!ALLOWED_ROUND_LENGTHS.contains(settings.getQuestionsPerRound())) {
            throw new IllegalArgumentException("Questions per round must be 5, 10 or 15.");
        }
        if (!ALLOWED_TIMERS.contains(settings.getTimerSeconds())) {
            throw new IllegalArgumentException("Timer must be off, 20, 30, 45 or 60 seconds.");
        }
        User student = findStudent(studentId);
        student.setCameraAllowed(settings.isCameraAllowed());
        student.setQuestionsPerRound(settings.getQuestionsPerRound());
        student.setTimerSeconds(settings.getTimerSeconds());
        userRepository.save(student);
        return new SettingsDto(student);
    }

    private User findStudent(Long studentId) {
        User student = userRepository.findById(studentId).orElse(null);
        if (student == null || student.getRole() != Role.STUDENT) {
            throw new IllegalArgumentException("Unknown student id: " + studentId);
        }
        return student;
    }
}
