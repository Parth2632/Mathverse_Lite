package com.mathverse.config;

import com.mathverse.entity.Role;
import com.mathverse.entity.SessionResult;
import com.mathverse.entity.User;
import com.mathverse.repository.SessionResultRepository;
import com.mathverse.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * Puts demo data into the database the first time the app starts.
 * Concepts: interface implementation (CommandLineRunner), constructor dependency injection.
 */
// @Component = Spring creates one object of this class and manages it (a "bean").
@Component
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final SessionResultRepository sessionResultRepository;

    // Constructor injection: Spring sees this constructor and passes in the repositories.
    // With only one constructor, @Autowired is not needed.
    public DataSeeder(UserRepository userRepository, SessionResultRepository sessionResultRepository) {
        this.userRepository = userRepository;
        this.sessionResultRepository = sessionResultRepository;
    }

    // run() is called automatically by Spring Boot once the app has started.
    @Override
    public void run(String... args) {
        if (userRepository.count() > 0) {
            return; // data already exists (the H2 file keeps it between restarts)
        }

        User student = userRepository.save(new User("alex", "1234", Role.STUDENT, null));
        userRepository.save(new User("parent", "1234", Role.PARENT, student.getId()));

        // Two example sessions so the parent dashboard is not empty in the demo.
        SessionResult first = new SessionResult(student.getId(), 5, 8, 4200, 2, 1, 1);
        first.setAccuracy(62.5);
        first.setDate(LocalDateTime.now().minusDays(2));
        sessionResultRepository.save(first);

        SessionResult second = new SessionResult(student.getId(), 7, 8, 3100, 0, 0, 2);
        second.setAccuracy(87.5);
        second.setDate(LocalDateTime.now().minusDays(1));
        sessionResultRepository.save(second);

        System.out.println("Demo users created: alex/1234 (student), parent/1234 (parent)");
    }
}
