package com.mathverse.config;

import com.mathverse.entity.Role;
import com.mathverse.entity.SessionResult;
import com.mathverse.entity.User;
import com.mathverse.model.Badge;
import com.mathverse.repository.SessionResultRepository;
import com.mathverse.repository.UserRepository;
import com.mathverse.service.AttentionService;
import com.mathverse.service.BktService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * OPTIONAL: puts demo data into an EMPTY database (only when mathverse.demo-data=true): a student with 6 past rounds
 * (attention slowly improving, so the parent chart shows a trend) and a parent linked to them.
 * Concepts: interface implementation (CommandLineRunner), constructor dependency injection.
 */
// @Component = Spring creates one object of this class and manages it (a "bean").
@Component
// @ConditionalOnProperty = only create this bean if mathverse.demo-data=true in application.properties.
@ConditionalOnProperty(name = "mathverse.demo-data", havingValue = "true")
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final SessionResultRepository sessionResultRepository;
    private final AttentionService attentionService;
    private final BktService bktService;
    private final PasswordEncoder passwordEncoder;

    // Constructor injection: Spring sees this constructor and passes in the beans.
    // With only one constructor, @Autowired is not needed.
    public DataSeeder(UserRepository userRepository, SessionResultRepository sessionResultRepository,
                      AttentionService attentionService, BktService bktService,
                      PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.sessionResultRepository = sessionResultRepository;
        this.attentionService = attentionService;
        this.bktService = bktService;
        this.passwordEncoder = passwordEncoder;
    }

    // run() is called automatically by Spring Boot once the app has started.
    @Override
    public void run(String... args) {
        if (userRepository.count() > 0) {
            return; // data already exists (the H2 file keeps it between restarts)
        }

        User student = new User("alex", passwordEncoder.encode("1234"), Role.STUDENT, null);
        student.setXp(560);
        student.getBadges().add(Badge.FIRST_STEPS);
        student.getBadges().add(Badge.HOT_STREAK);
        student.getBadges().add(Badge.DEDICATED);
        student = userRepository.save(student);
        userRepository.save(new User("parent", passwordEncoder.encode("1234"), Role.PARENT, student.getId()));

        Long id = student.getId();
        // daysAgo, score, avgMs, variability, idle, switches, impulsive, slow, timeouts, early%, late%, streak, xp, level
        addDemoRound(id, 6, 5, 9800, 62, 3, 2, 2, 2, 1, 80, 20, 3, 60, 1);
        addDemoRound(id, 5, 6, 9100, 55, 2, 1, 2, 1, 1, 80, 40, 3, 75, 1);
        addDemoRound(id, 4, 6, 8700, 50, 2, 1, 1, 1, 0, 60, 60, 4, 80, 2);
        addDemoRound(id, 3, 7, 8200, 44, 1, 1, 1, 1, 0, 80, 60, 4, 95, 2);
        addDemoRound(id, 2, 8, 7600, 38, 1, 0, 1, 0, 0, 80, 80, 5, 120, 2);
        addDemoRound(id, 1, 8, 7400, 35, 0, 0, 0, 1, 0, 80, 80, 5, 130, 2);

        // Past answers per topic for BKT ("1" = correct, "0" = wrong), so the skill map has data.
        addDemoAnswers(id, "Integers", "1101111011");
        addDemoAnswers(id, "Fractions", "0100110");
        addDemoAnswers(id, "Decimals", "1101110");
        addDemoAnswers(id, "Percentages", "10110");
        addDemoAnswers(id, "BODMAS", "0110");
        addDemoAnswers(id, "Equations", "111111111");

        System.out.println("Demo users created: alex/1234 (student), parent/1234 (parent)");
    }

    private void addDemoAnswers(Long studentId, String topic, String pattern) {
        for (int i = 0; i < pattern.length(); i++) {
            bktService.recordAnswer(studentId, topic, pattern.charAt(i) == '1');
        }
    }

    private void addDemoRound(Long studentId, int daysAgo, int score, int avgMs, int variability,
                              int idle, int switches, int impulsive, int slow, int timeouts,
                              int early, int late, int bestStreak, int xp, int level) {
        SessionResult r = new SessionResult();
        r.setStudentId(studentId);
        r.setDate(LocalDateTime.now().minusDays(daysAgo));
        r.setScore(score);
        r.setTotal(10);
        r.setAccuracy(score * 10.0);
        r.setAvgResponseTime(avgMs);
        r.setResponseVariability(variability);
        r.setIdleEvents(idle);
        r.setFocusLostEvents(switches);
        r.setImpulsiveAnswers(impulsive);
        r.setSlowAnswers(slow);
        r.setTimeouts(timeouts);
        r.setEarlyAccuracy(early);
        r.setLateAccuracy(late);
        r.setBestStreak(bestStreak);
        r.setXpEarned(xp);
        r.setFinalLevel(level);
        r.setFocusScore(attentionService.calculateFocusScore(r));
        sessionResultRepository.save(r);
    }
}
