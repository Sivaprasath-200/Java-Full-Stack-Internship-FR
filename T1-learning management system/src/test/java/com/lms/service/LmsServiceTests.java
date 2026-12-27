package com.lms.service;

import com.lms.model.User;
import com.lms.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LmsServiceTests {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    @Test
    void registerUser_encodesPasswordAndDefaultsRole() {
        User user = User.builder()
                .email("test@learnhub.com")
                .password("plain123")
                .name("Test User")
                .build();

        when(userRepository.existsByEmail("test@learnhub.com")).thenReturn(false);
        when(passwordEncoder.encode("plain123")).thenReturn("encoded123");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        User saved = userService.registerUser(user);

        assertEquals("encoded123", saved.getPassword());
        assertEquals("STUDENT", saved.getRole());
        verify(userRepository).save(user);
    }

    @Test
    void registerUser_duplicateEmail_throwsException() {
        User user = User.builder().email("dup@learnhub.com").password("123").name("Dup").build();
        when(userRepository.existsByEmail("dup@learnhub.com")).thenReturn(true);

        assertThrows(IllegalArgumentException.class, () -> userService.registerUser(user));
    }
}
