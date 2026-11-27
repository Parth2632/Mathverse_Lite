package com.mathverse.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Creates the password encoder that the whole app shares.
 * Concepts: @Configuration + @Bean (we tell Spring how to build an object it should manage),
 * programming to an interface (PasswordEncoder), password hashing.
 *
 * BCrypt turns "1234" into something like "$2a$10$N9qo8uLOickgx2ZMRZoMye..." :
 *   - it is ONE-WAY: the password cannot be calculated back from the hash
 *   - it adds a random "salt", so two users with the same password get different hashes
 *   - it is deliberately slow, which makes guessing millions of passwords impractical
 */
// @Configuration = this class contains @Bean methods that create objects for Spring.
@Configuration
public class PasswordConfig {

    // @Bean = Spring calls this once and injects the result wherever a PasswordEncoder is needed.
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
