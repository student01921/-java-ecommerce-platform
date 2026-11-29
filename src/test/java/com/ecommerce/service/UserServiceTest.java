package com.ecommerce.service;

import com.ecommerce.dto.UserRegistrationDto;
import com.ecommerce.model.Role;
import com.ecommerce.model.User;
import com.ecommerce.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class UserServiceTest {

    @Autowired
    private UserService userService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    void registerUserHashesThePassword() {
        UserRegistrationDto dto = registrationDto("hashed.user@example.com");

        User saved = userService.registerUser(dto);

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getEmail()).isEqualTo(dto.getEmail());
        assertThat(saved.getRole()).isEqualTo(Role.BUYER);
        assertThat(saved.getPasswordHash())
                .isNotBlank()
                .isNotEqualTo(dto.getPassword());
        assertThat(passwordEncoder.matches(dto.getPassword(), saved.getPasswordHash())).isTrue();
    }

    @Test
    void registerUserRejectsDuplicateEmail() {
        UserRegistrationDto first = registrationDto("duplicate.user@example.com");
        userService.registerUser(first);
        userRepository.flush();

        UserRegistrationDto duplicate = registrationDto("duplicate.user@example.com");

        assertThat(userService.emailExists(duplicate.getEmail())).isTrue();
        assertThatThrownBy(() -> userService.registerUser(duplicate))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    private UserRegistrationDto registrationDto(String email) {
        UserRegistrationDto dto = new UserRegistrationDto();
        dto.setName("Test User");
        dto.setEmail(email);
        dto.setPassword("secret123");
        dto.setConfirmPassword("secret123");
        dto.setPhone("1234567890");
        dto.setRole("BUYER");
        return dto;
    }
}
