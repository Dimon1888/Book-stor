package com.example.project.controller;

import com.example.project.AbstractIntegrationTest;
import com.example.project.dto.CreateCartItemRequestDto;
import com.example.project.dto.UpdateCartItemRequestDto;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithAnonymousUser;
import org.springframework.security.test.context.support.WithUserDetails;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc
class ShoppingCartControllerIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private static final String PATH = "/cart";

    // ==================== ПОЗИТИВНІ СЦЕНАРІЇ ====================

    @Test
    @DisplayName("Get shopping cart - Valid user - Returns HTTP 200 OK")
    @WithUserDetails("test@example.com")
    @Sql(
            scripts = {
                    "classpath:database/clear-all.sql",
                    "classpath:database/users/add-user.sql",
                    "classpath:database/shopping-carts/add-shopping-cart.sql"
            },
            executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD
    )
    @Sql(
            scripts = "classpath:database/clear-all.sql",
            executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD
    )
    void getShoppingCart_ValidUser_ReturnsOk() throws Exception {
        mockMvc.perform(get(PATH)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.userId").value(1L));
    }

    @Test
    @DisplayName("Add item to cart - Valid request - Returns HTTP 200 OK")
    @WithUserDetails("test@example.com")
    @Sql(
            scripts = {
                    "classpath:database/clear-all.sql",
                    "classpath:database/users/add-user.sql",
                    "classpath:database/categories/add-categories.sql",
                    "classpath:database/books/add-books.sql",
                    "classpath:database/shopping-carts/add-shopping-cart.sql"
            },
            executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD
    )
    @Sql(
            scripts = "classpath:database/clear-all.sql",
            executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD
    )
    void addCartItem_ValidRequest_ReturnsOk() throws Exception {
        CreateCartItemRequestDto requestDto = new CreateCartItemRequestDto(1L, 2);

        mockMvc.perform(post(PATH)
                        .with(csrf())
                        .content(objectMapper.writeValueAsString(requestDto))
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.userId").value(1L));
    }

    @Test
    @DisplayName("Update item quantity - Valid request - Returns HTTP 200 OK")
    @WithUserDetails("test@example.com")
    @Sql(
            scripts = {
                    "classpath:database/clear-all.sql",
                    "classpath:database/users/add-user.sql",
                    "classpath:database/shopping-carts/add-shopping-cart.sql"
            },
            executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD
    )
    @Sql(
            scripts = "classpath:database/clear-all.sql",
            executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD
    )
    void updateCartItem_ValidRequest_ReturnsOk() throws Exception {
        Long cartItemId = 1L;
        UpdateCartItemRequestDto requestDto = new UpdateCartItemRequestDto(5);

        mockMvc.perform(put(PATH + "/items/{cartItemId}", cartItemId)
                        .with(csrf())
                        .content(objectMapper.writeValueAsString(requestDto))
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").exists());
    }

    @Test
    @DisplayName("Remove item from cart - Valid id - Returns HTTP 200 OK")
    @WithUserDetails("test@example.com")
    @Sql(
            scripts = {
                    "classpath:database/clear-all.sql",
                    "classpath:database/users/add-user.sql",
                    "classpath:database/shopping-carts/add-shopping-cart.sql"
            },
            executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD
    )
    @Sql(
            scripts = "classpath:database/clear-all.sql",
            executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD
    )
    void removeCartItem_ValidId_ReturnsOk() throws Exception {
        Long cartItemId = 1L;

        mockMvc.perform(delete(PATH + "/items/{cartItemId}", cartItemId)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").exists());
    }

    // ==================== НЕГАТИВНІ СЦЕНАРІЇ ====================

    @Test
    @DisplayName("Add item to cart - Invalid quantity (zero) - Returns HTTP 400 Bad Request")
    @WithUserDetails("test@example.com")
    @Sql(
            scripts = {
                    "classpath:database/clear-all.sql",
                    "classpath:database/users/add-user.sql",
                    "classpath:database/shopping-carts/add-shopping-cart.sql"
            },
            executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD
    )
    @Sql(
            scripts = "classpath:database/clear-all.sql",
            executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD
    )
    void addCartItem_ZeroQuantity_ReturnsBadRequest() throws Exception {
        CreateCartItemRequestDto invalidRequest = new CreateCartItemRequestDto(1L, 0);

        mockMvc.perform(post(PATH)
                        .with(csrf())
                        .content(objectMapper.writeValueAsString(invalidRequest))
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Add item to cart - Non-existent book - Returns 4xx error")
    @WithUserDetails("test@example.com")
    @Sql(
            scripts = {
                    "classpath:database/clear-all.sql",
                    "classpath:database/users/add-user.sql",
                    "classpath:database/shopping-carts/add-shopping-cart.sql"
            },
            executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD
    )
    @Sql(
            scripts = "classpath:database/clear-all.sql",
            executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD
    )
    void addCartItem_NonExistentBook_ReturnsClientError() throws Exception {
        CreateCartItemRequestDto requestDto = new CreateCartItemRequestDto(99999L, 1);

        mockMvc.perform(post(PATH)
                        .with(csrf())
                        .content(objectMapper.writeValueAsString(requestDto))
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().is4xxClientError());
    }

    @Test
    @DisplayName("Update item quantity - Non-existent cart item - Returns 4xx error")
    @WithUserDetails("test@example.com")
    @Sql(
            scripts = {
                    "classpath:database/clear-all.sql",
                    "classpath:database/users/add-user.sql",
                    "classpath:database/shopping-carts/add-shopping-cart.sql"
            },
            executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD
    )
    @Sql(
            scripts = "classpath:database/clear-all.sql",
            executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD
    )
    void updateCartItem_NonExistentId_ReturnsClientError() throws Exception {
        UpdateCartItemRequestDto requestDto = new UpdateCartItemRequestDto(3);

        mockMvc.perform(put(PATH + "/items/{cartItemId}", 99999L)
                        .with(csrf())
                        .content(objectMapper.writeValueAsString(requestDto))
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().is4xxClientError());
    }

    @Test
    @DisplayName("Get shopping cart - Unauthenticated user - Returns HTTP 403 Forbidden")
    @WithAnonymousUser
    void getShoppingCart_Unauthenticated_ReturnsForbidden() throws Exception {
        mockMvc.perform(get(PATH)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isForbidden());
    }
}
