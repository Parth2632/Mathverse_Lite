package com.mathverse.service;

import com.mathverse.dto.RegisterRequest;
import com.mathverse.dto.SettingsDto;
import com.mathverse.entity.Role;
import com.mathverse.entity.User;
import com.mathverse.exception.InvalidLoginException;
import com.mathverse.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Integration tests: the real Spring services + a temporary in-memory database
 * (see src/test/resources/application.properties).
 * Concepts: @SpringBootTest, assertThrows for expected exceptions, password hashing.
 * (In TESTS, @Autowired on fields is normal and simple; the app itself uses constructor injection.)
 */
// @SpringBootTest = start the whole Spring application for these tests.
@SpringBootTest
class AuthServiceTest {

    @Autowired
    private AuthService authService;

    @Autowired
    private SettingsService settingsService;

    @Autowired
    private UserRepository userRepository;

    private RegisterRequest request(String username, String password, String role, String child) {
        RegisterRequest r = new RegisterRequest();
        r.setUsername(username);
        r.setPassword(password);
        r.setRole(role);
        r.setChildUsername(child);
        return r;
    }

    @Test
    void passwordIsStoredAsHashNotPlainText() {
        User user = authService.register(request("hashkid", "secret1", "STUDENT", null));
        assertNotEquals("secret1", user.getPassword());
        assertTrue(user.getPassword().startsWith("$2"), "should be a BCrypt hash");
        assertEquals("hashkid", authService.login("hashkid", "secret1").getUsername());
    }

    @Test
    void wrongPasswordIsRejected() {
        authService.register(request("wrongpw", "right1", "STUDENT", null));
        assertThrows(InvalidLoginException.class, () -> authService.login("wrongpw", "wrong1"));
    }

    @Test
    void usernamesAreUniqueIgnoringCase() {
        authService.register(request("samekid", "abcd", "STUDENT", null));
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> authService.register(request("SameKid", "abcd", "STUDENT", null)));
        assertEquals("That username is already taken.", e.getMessage());
    }

    @Test
    void parentIsLinkedToChildByUsername() {
        User child = authService.register(request("linkkid", "abcd", "STUDENT", null));
        User parent = authService.register(request("linkdad", "abcd", "PARENT", "LinkKid"));
        assertEquals(Role.PARENT, parent.getRole());
        assertEquals(child.getId(), parent.getLinkedStudentId());
    }

    @Test
    void parentCannotLinkToMissingChild() {
        assertThrows(IllegalArgumentException.class,
                () -> authService.register(request("lonelydad", "abcd", "PARENT", "nobody")));
    }

    @Test
    void oldPlainTextPasswordIsUpgradedToHashOnLogin() {
        userRepository.save(new User("oldkid", "1234", Role.STUDENT, null)); // like an account from before hashing
        authService.login("oldkid", "1234");
        String stored = userRepository.findByUsername("oldkid").getPassword();
        assertTrue(stored.startsWith("$2"), "plain text should have been replaced by a hash");
    }

    @Test
    void settingsHaveSafeDefaultsAndAreValidated() {
        User child = authService.register(request("setkid", "abcd", "STUDENT", null));
        SettingsDto settings = settingsService.getSettings(child.getId());
        assertEquals(true, settings.isCameraAllowed(), "the camera is ON by default (the parent can switch it off)");
        assertEquals(10, settings.getQuestionsPerRound());

        settings.setQuestionsPerRound(7); // not one of 5, 10, 15
        assertThrows(IllegalArgumentException.class, () -> settingsService.updateSettings(child.getId(), settings));
    }
}
