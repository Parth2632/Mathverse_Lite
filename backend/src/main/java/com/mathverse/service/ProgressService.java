package com.mathverse.service;

import com.mathverse.entity.SessionResult;
import com.mathverse.entity.User;
import com.mathverse.model.Badge;
import com.mathverse.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * Game rewards: adds XP to the student and unlocks badges.
 * Concepts: service layer, dependency injection, enums, collections.
 */
@Service
public class ProgressService {

    private final UserRepository userRepository;

    public ProgressService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /** Adds the round's XP, checks every badge rule and returns the badges unlocked now. */
    public List<Badge> applyRewards(User student, SessionResult result, long roundsPlayed) {
        student.setXp(student.getXp() + result.getXpEarned());

        List<Badge> newBadges = new ArrayList<>();
        unlockIf(student, Badge.FIRST_STEPS, true, newBadges);
        // a FULL round (5, 10 or 15 questions) with every answer right; leaving early does not count
        unlockIf(student, Badge.PERFECT_ROUND,
                result.isFinishedRound() && result.getTotal() >= 5 && result.getScore() == result.getTotal(), newBadges);
        unlockIf(student, Badge.HOT_STREAK, result.getBestStreak() >= 5, newBadges);
        unlockIf(student, Badge.QUICK_THINKER,
                result.getAvgResponseTime() < 8000 && result.getAccuracy() >= 80, newBadges);
        unlockIf(student, Badge.LASER_FOCUS, result.getFocusScore() >= 90, newBadges);
        unlockIf(student, Badge.LEVEL_MASTER, result.getFinalLevel() == 3, newBadges);
        unlockIf(student, Badge.DEDICATED, roundsPlayed >= 5, newBadges);
        unlockIf(student, Badge.XP_HUNTER, student.getXp() >= 1000, newBadges);

        userRepository.save(student);
        return newBadges;
    }

    private void unlockIf(User student, Badge badge, boolean earned, List<Badge> newBadges) {
        if (earned && !student.getBadges().contains(badge)) {
            student.getBadges().add(badge);
            newBadges.add(badge);
        }
    }
}
