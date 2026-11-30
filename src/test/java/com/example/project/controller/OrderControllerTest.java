package com.example.project.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import com.example.project.dto.order.CreateOrderRequestDto;
import com.example.project.dto.order.OrderResponseDto;
import com.example.project.model.Status;
import com.example.project.model.User;
import com.example.project.security.JwtUtil;
import com.example.project.service.OrderService;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(OrderController.class)
class OrderControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private OrderService orderService;

    @MockBean
    private JwtUtil jwtUtil;

    @MockBean
    private UserDetailsService userDetailsService;

    private static final String PATH = "/orders";

    @Test
    @DisplayName("Place an order - Returns HTTP 201 Created")
    void placeOrder_ValidRequest_ReturnsCreated() throws Exception {
        User mockUser = new User();
        mockUser.setId(1L);
        mockUser.setEmail("test@example.com");

        CreateOrderRequestDto requestDto = new CreateOrderRequestDto();
        requestDto.setShippingAddress("Kyiv, Main st. 1");

        OrderResponseDto responseDto = new OrderResponseDto(
                1L, 1L, Set.of(), null, BigDecimal.valueOf(100.00), Status.PENDING
        );

        when(orderService.placeOrder(eq(1L), any(CreateOrderRequestDto.class))).thenReturn(responseDto);

        mockMvc.perform(post(PATH)
                        .with(csrf())
                        .with(user(mockUser))
                        .content(objectMapper.writeValueAsString(requestDto))
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.status").value("PENDING"));
    }

    @Test
    @DisplayName("Get order history - Returns HTTP 200 OK")
    void getOrderHistory_ValidUser_ReturnsOk() throws Exception {
        User mockUser = new User();
        mockUser.setId(1L);

        OrderResponseDto responseDto = new OrderResponseDto(
                1L,
                1L,
                Set.of(),
                null,
                BigDecimal.valueOf(100.00),
                Status.PENDING // Використовуємо enum замість рядка
        );

        when(orderService.getOrderHistory(eq(1L), any(Pageable.class))).thenReturn(List.of(responseDto));

        mockMvc.perform(get(PATH)
                        .with(user(mockUser))
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1L));
    }
}
