package com.sharath.studentmanagementsystem.config;

import com.sharath.studentmanagementsystem.entity.User;
import com.sharath.studentmanagementsystem.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class DataInitializerTests {

    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Test
    void resetUpdatesExistingAdminPasswordAndStoresBcrypt() {
        UserRepository userRepository = mock(UserRepository.class);
        User admin = new User();
        admin.setUsername("admin");
        admin.setRole("ROLE_ADMIN");
        String password = UUID.randomUUID().toString();
        when(userRepository.findByUsername("admin")).thenReturn(Optional.of(admin));

        new DataInitializer(userRepository, passwordEncoder, password).run();

        assertEquals("admin", admin.getUsername());
        assertEquals("ROLE_ADMIN", admin.getRole());
        assertFalse(password.equals(admin.getPassword()));
        assertTrue(passwordEncoder.matches(password, admin.getPassword()));
        verify(userRepository).save(admin);
    }

    @Test
    void createsAdminWhenMissingWithAdminRoleAndBcryptPassword() {
        UserRepository userRepository = mock(UserRepository.class);
        String password = UUID.randomUUID().toString().substring(0, 11);
        when(userRepository.findByUsername("admin")).thenReturn(Optional.empty());

        new DataInitializer(userRepository, passwordEncoder, password).run();

        org.mockito.ArgumentCaptor<User> savedUser =
                org.mockito.ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(savedUser.capture());
        assertEquals("admin", savedUser.getValue().getUsername());
        assertEquals("ROLE_ADMIN", savedUser.getValue().getRole());
        assertTrue(passwordEncoder.matches(password, savedUser.getValue().getPassword()));
    }

    @Test
    void missingPasswordDoesNotAccessOrModifyUsers() {
        UserRepository userRepository = mock(UserRepository.class);

        new DataInitializer(userRepository, passwordEncoder, " ").run();

        verifyNoInteractions(userRepository);
    }

    @Test
    void passwordTooShortFailsWithoutModifyingUsers() {
        UserRepository userRepository = mock(UserRepository.class);

        assertThrows(IllegalArgumentException.class,
                () -> new DataInitializer(userRepository, passwordEncoder,
                        UUID.randomUUID().toString().substring(0, 10)).run());

        verifyNoInteractions(userRepository);
    }

    @Test
    void initializerIsRestrictedToDevelopmentProfile() {
        assertArrayEquals(new String[]{"dev & !prod & !production"}, DataInitializer.class
                .getAnnotation(Profile.class).value());
    }
}
