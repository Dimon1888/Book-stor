package com.example.project.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import com.example.project.dto.CreateCartItemRequestDto;
import com.example.project.dto.ShoppingCartDto;
import com.example.project.dto.UpdateCartItemRequestDto;
import com.example.project.model.User;
import com.example.project.security.JwtUtil;
import com.example.project.service.ShoppingCartService;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(ShoppingCartController.class)
class ShoppingCartControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ShoppingCartService shoppingCartService;

    @MockBean
    private JwtUtil jwtUtil;

    @MockBean
    private UserDetailsService userDetailsService;

    private static final String PATH = "/cart";

    @Test
    @DisplayName("Get shopping cart - Returns HTTP 200 OK")
    void getShoppingCart_ValidUser_ReturnsOk() throws Exception {
        User mockUser = new User();
        mockUser.setId(1L);
        mockUser.setEmail("test@example.com");

        // Використовуємо конструктор запису ShoppingCartDto (id, userId, cartItems)
        ShoppingCartDto responseDto = new ShoppingCartDto(
                1L,
                1L,
                Set.of()
        );

        when(shoppingCartService.getShoppingCart(eq(1L))).thenReturn(responseDto);

        mockMvc.perform(get(PATH)
                        .with(user(mockUser))
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.userId").value(1L));
    }

    @Test
    @DisplayName("Add item to cart - Returns HTTP 200 OK")
    void addCartItem_ValidRequest_ReturnsOk() throws Exception {
        User mockUser = new User();
        mockUser.setId(1L);
        mockUser.setEmail("test@example.com");

        CreateCartItemRequestDto requestDto = new CreateCartItemRequestDto(10L, 2);

        ShoppingCartDto responseDto = new ShoppingCartDto(
                1L,
                1L,
                Set.of()
        );

        when(shoppingCartService.addCartItem(eq(1L), any(CreateCartItemRequestDto.class)))
                .thenReturn(responseDto);

        mockMvc.perform(post(PATH)
                        .with(csrf())
                        .with(user(mockUser))
                        .content(objectMapper.writeValueAsString(requestDto))
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L));
    }

    @Test
    @DisplayName("Update item quantity - Returns HTTP 200 OK")
    void updateCartItem_ValidRequest_ReturnsOk() throws Exception {
        User mockUser = new User();
        mockUser.setId(1L);
        mockUser.setEmail("test@example.com");

        Long cartItemId = 5L;
        UpdateCartItemRequestDto requestDto = new UpdateCartItemRequestDto(5);

        ShoppingCartDto responseDto = new ShoppingCartDto(
                1L,
                1L,
                Set.of()
        );

        when(shoppingCartService.updateCartItem(eq(1L), eq(cartItemId), any(UpdateCartItemRequestDto.class)))
                .thenReturn(responseDto);

        mockMvc.perform(put(PATH + "/items/{cartItemId}", cartItemId)
                        .with(csrf())
                        .with(user(mockUser))
                        .content(objectMapper.writeValueAsString(requestDto))
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L));
    }

    @Test
    @DisplayName("Remove item from cart - Returns HTTP 200 OK")
    void removeCartItem_ValidId_ReturnsOk() throws Exception {
        User mockUser = new User();
        mockUser.setId(1L);
        mockUser.setEmail("test@example.com");

        Long cartItemId = 5L;

        ShoppingCartDto responseDto = new ShoppingCartDto(
                1L,
                1L,
                Set.of()
        );

        when(shoppingCartService.removeCartItem(eq(1L), eq(cartItemId)))
                .thenReturn(responseDto);

        mockMvc.perform(delete(PATH + "/items/{cartItemId}", cartItemId)
                        .with(csrf())
                        .with(user(mockUser))
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L));
    }
}
