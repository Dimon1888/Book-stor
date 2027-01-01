package com.example.project.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.example.project.AbstractIntegrationTest;
import com.example.project.dto.UserRegistrationRequestDto;
import com.example.project.dto.UserResponseDto;
import com.example.project.exception.RegistrationException;
import com.example.project.repository.ShoppingCartRepository;
import com.example.project.repository.user.UserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.jdbc.Sql;

class UserServiceImplTest extends AbstractIntegrationTest {

    @Autowired
    private UserService userService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ShoppingCartRepository shoppingCartRepository;

    @Test
    @DisplayName("Register user successfully - Saves user, creates shopping cart and returns UserResponseDto")
    @Sql(
            scripts = "classpath:database/clear-all.sql",
            executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD
    )
    @Sql(
            statements = "INSERT IGNORE INTO roles (id, name) VALUES (1, 'ROLE_ADMIN'), (2, 'ROLE_USER');",
            executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD
    )
    @Sql(
            scripts = "classpath:database/clear-all.sql",
            executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD
    )
    void register_ValidRequest_ReturnsUserResponseDto() throws RegistrationException {
        UserRegistrationRequestDto requestDto = new UserRegistrationRequestDto();
        requestDto.setEmail("newuser@example.com");
        requestDto.setPassword("password123");
        requestDto.setRepeatPassword("password123");
        requestDto.setFirstName("John");
        requestDto.setLastName("Doe");
        requestDto.setShippingAddress("Kyiv, Main st. 1");

        UserResponseDto actual = userService.register(requestDto);

        assertThat(actual).isNotNull();
        assertThat(actual.getId()).isNotNull();
        assertThat(actual.getEmail()).isEqualTo("newuser@example.com");
        assertThat(userRepository.findByEmail("newuser@example.com")).isPresent();
        assertThat(shoppingCartRepository.findByUserId(actual.getId())).isPresent();
    }

    @Test
    @DisplayName("Register user with existing email - Throws RegistrationException")
    @Sql(
            scripts = {
                    "classpath:database/clear-all.sql",
                    "classpath:database/users/add-user.sql"
            },
            executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD
    )
    @Sql(
            scripts = "classpath:database/clear-all.sql",
            executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD
    )
    void register_ExistingEmail_ThrowsRegistrationException() {
        UserRegistrationRequestDto requestDto = new UserRegistrationRequestDto();
        requestDto.setEmail("test@example.com");
        requestDto.setPassword("password123");
        requestDto.setRepeatPassword("password123");
        requestDto.setFirstName("Test");
        requestDto.setLastName("User");

        assertThrows(RegistrationException.class, () -> userService.register(requestDto));
    }
}
