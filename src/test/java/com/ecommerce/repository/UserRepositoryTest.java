package com.ecommerce.repository;

import com.ecommerce.model.Role;
import com.ecommerce.model.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class UserRepositoryTest {

    @Autowired
    private UserRepository userRepository;

    @Test
    void saveAndFindUser() {
        User user = User.builder()
                .name("Repository User")
                .email("repo.user@example.com")
                .passwordHash("$2a$10$abcdefghijklmnopqrstuv")
                .role(Role.SELLER)
                .phone("9876543210")
                .build();

        User saved = userRepository.saveAndFlush(user);

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getCreatedAt()).isNotNull();

        assertThat(userRepository.findById(saved.getId()))
                .isPresent()
                .get()
                .satisfies(found -> {
                    assertThat(found.getName()).isEqualTo("Repository User");
                    assertThat(found.getEmail()).isEqualTo("repo.user@example.com");
                    assertThat(found.getRole()).isEqualTo(Role.SELLER);
                });

        assertThat(userRepository.findByEmail("repo.user@example.com"))
                .isPresent()
                .get()
                .extracting(User::getId)
                .isEqualTo(saved.getId());

        assertThat(userRepository.existsByEmail("repo.user@example.com")).isTrue();
        assertThat(userRepository.findByEmail("missing.user@example.com")).isEmpty();
    }
}
