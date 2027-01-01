package com.example.project.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.example.project.AbstractIntegrationTest;
import com.example.project.dto.order.CreateOrderRequestDto;
import com.example.project.dto.order.OrderItemResponseDto;
import com.example.project.dto.order.OrderResponseDto;
import com.example.project.dto.order.UpdateOrderStatusRequestDto;
import com.example.project.exception.EntityNotFoundException;
import com.example.project.model.Status;
import com.example.project.repository.OrderItemRepository;
import com.example.project.repository.OrderRepository;
import com.example.project.repository.ShoppingCartRepository;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.test.context.jdbc.Sql;

class OrderServiceImplTest extends AbstractIntegrationTest {

    @Autowired
    private OrderService orderService;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private OrderItemRepository orderItemRepository;

    @Autowired
    private ShoppingCartRepository shoppingCartRepository;

    @Test
    @DisplayName("Place order - Valid data with cart items - Creates order, clears cart and returns OrderResponseDto")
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
    void placeOrder_ValidData_ReturnsOrderResponseDto() {
        Long userId = 1L;
        CreateOrderRequestDto requestDto = new CreateOrderRequestDto();
        requestDto.setShippingAddress("Kyiv, Main st. 1");

        OrderResponseDto actualDto = orderService.placeOrder(userId, requestDto);

        assertThat(actualDto).isNotNull();
        assertThat(actualDto.getId()).isNotNull();
        assertThat(actualDto.getUserId()).isEqualTo(userId);
        assertThat(actualDto.getStatus()).isEqualTo(Status.PENDING);
        assertThat(orderRepository.findById(actualDto.getId())).isPresent();
        assertThat(shoppingCartRepository.findByUserId(userId))
                .isPresent()
                .get()
                .satisfies(cart -> assertThat(cart.getCartItems()).isEmpty());
    }

    @Test
    @DisplayName("Get order history - Valid user ID - Returns list of OrderResponseDto")
    @Sql(
            scripts = {
                    "classpath:database/clear-all.sql",
                    "classpath:database/users/add-user.sql",
                    "classpath:database/categories/add-categories.sql",
                    "classpath:database/books/add-books.sql",
                    "classpath:database/orders/add-order.sql"
            },
            executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD
    )
    @Sql(
            scripts = "classpath:database/clear-all.sql",
            executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD
    )
    void getOrderHistory_ValidUserId_ReturnsOrderResponseDtoList() {
        Long userId = 1L;
        Pageable pageable = PageRequest.of(0, 10);

        List<OrderResponseDto> result = orderService.getOrderHistory(userId, pageable);

        assertThat(result)
                .isNotNull()
                .isNotEmpty();
        assertThat(result.get(0).getUserId()).isEqualTo(userId);
    }

    @Test
    @DisplayName("Get order items by order ID - Valid IDs - Returns list of OrderItemResponseDto")
    @Sql(
            scripts = {
                    "classpath:database/clear-all.sql",
                    "classpath:database/users/add-user.sql",
                    "classpath:database/categories/add-categories.sql",
                    "classpath:database/books/add-books.sql",
                    "classpath:database/orders/add-order.sql",
                    "classpath:database/order-items/add-order-items.sql"
            },
            executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD
    )
    @Sql(
            scripts = "classpath:database/clear-all.sql",
            executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD
    )
    void getOrderItemsByOrderId_ValidIds_ReturnsOrderItemResponseDtoList() {
        Long userId = 1L;
        Long orderId = 1L;

        List<OrderItemResponseDto> result = orderService.getOrderItemsByOrderId(userId, orderId);

        assertThat(result)
                .isNotNull()
                .isNotEmpty();
        assertThat(result.get(0).getId()).isEqualTo(1L);
    }

    @Test
    @DisplayName("Get specific order item by IDs - Valid IDs - Returns OrderItemResponseDto")
    @Sql(
            scripts = {
                    "classpath:database/clear-all.sql",
                    "classpath:database/users/add-user.sql",
                    "classpath:database/categories/add-categories.sql",
                    "classpath:database/books/add-books.sql",
                    "classpath:database/orders/add-order.sql",
                    "classpath:database/order-items/add-order-items.sql"
            },
            executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD
    )
    @Sql(
            scripts = "classpath:database/clear-all.sql",
            executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD
    )
    void getOrderItemByOrderIdAndItemId_ValidIds_ReturnsOrderItemResponseDto() {
        Long userId = 1L;
        Long orderId = 1L;
        Long itemId = 1L;

        OrderItemResponseDto actualDto = orderService.getOrderItemByOrderIdAndItemId(userId, orderId, itemId);

        assertThat(actualDto).isNotNull();
        assertThat(actualDto.getId()).isEqualTo(itemId);
        assertThat(orderItemRepository.findByIdAndOrderIdAndOrderUserId(itemId, orderId, userId)).isPresent();
    }

    @Test
    @DisplayName("Update order status - Valid order ID - Updates status in DB and returns OrderResponseDto")
    @Sql(
            scripts = {
                    "classpath:database/clear-all.sql",
                    "classpath:database/users/add-user.sql",
                    "classpath:database/categories/add-categories.sql",
                    "classpath:database/books/add-books.sql",
                    "classpath:database/orders/add-order.sql"
            },
            executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD
    )
    @Sql(
            scripts = "classpath:database/clear-all.sql",
            executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD
    )
    void updateOrderStatus_ValidOrderId_ReturnsUpdatedOrderResponseDto() {
        Long orderId = 1L;
        UpdateOrderStatusRequestDto requestDto = new UpdateOrderStatusRequestDto();
        requestDto.setStatus(Status.DELIVERED);

        OrderResponseDto actualDto = orderService.updateOrderStatus(orderId, requestDto);

        assertThat(actualDto).isNotNull();
        assertThat(actualDto.getId()).isEqualTo(orderId);
        assertThat(actualDto.getStatus()).isEqualTo(Status.DELIVERED);
        assertThat(orderRepository.findById(orderId))
                .isPresent()
                .get()
                .satisfies(order -> assertThat(order.getStatus()).isEqualTo(Status.DELIVERED));
    }

    @Test
    @DisplayName("Place order - User not found - Throws EntityNotFoundException")
    @Sql(
            scripts = "classpath:database/clear-all.sql",
            executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD
    )
    void placeOrder_UserNotFound_ThrowsEntityNotFoundException() {
        Long nonExistentUserId = 999L;
        CreateOrderRequestDto requestDto = new CreateOrderRequestDto();
        requestDto.setShippingAddress("Kyiv, Main st. 1");

        EntityNotFoundException exception = assertThrows(
                EntityNotFoundException.class,
                () -> orderService.placeOrder(nonExistentUserId, requestDto)
        );
        assertThat(exception.getMessage()).isEqualTo("Can't find user with id: " + nonExistentUserId);
    }

    @Test
    @DisplayName("Place order - Shopping cart not found - Throws EntityNotFoundException")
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
    void placeOrder_ShoppingCartNotFound_ThrowsEntityNotFoundException() {
        Long userId = 1L;
        CreateOrderRequestDto requestDto = new CreateOrderRequestDto();
        requestDto.setShippingAddress("Kyiv, Main st. 1");

        EntityNotFoundException exception = assertThrows(
                EntityNotFoundException.class,
                () -> orderService.placeOrder(userId, requestDto)
        );
        assertThat(exception.getMessage()).isEqualTo("Can't find shopping cart for user with id: " + userId);
    }

    @Test
    @DisplayName("Place order - Shopping cart is empty - Throws IllegalStateException")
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
            statements = "DELETE FROM cart_items;",
            executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD
    )
    @Sql(
            scripts = "classpath:database/clear-all.sql",
            executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD
    )
    void placeOrder_EmptyShoppingCart_ThrowsIllegalStateException() {
        Long userId = 1L;
        CreateOrderRequestDto requestDto = new CreateOrderRequestDto();
        requestDto.setShippingAddress("Kyiv, Main st. 1");

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> orderService.placeOrder(userId, requestDto)
        );
        assertThat(exception.getMessage()).isEqualTo("Shopping cart is empty");
    }

    @Test
    @DisplayName("Get order items by order ID - Order not found - Throws EntityNotFoundException")
    @Sql(
            scripts = "classpath:database/clear-all.sql",
            executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD
    )
    void getOrderItemsByOrderId_OrderNotFound_ThrowsEntityNotFoundException() {
        Long userId = 1L;
        Long invalidOrderId = 999L;

        EntityNotFoundException exception = assertThrows(
                EntityNotFoundException.class,
                () -> orderService.getOrderItemsByOrderId(userId, invalidOrderId)
        );
        assertThat(exception.getMessage())
                .isEqualTo("Can't find order with id: " + invalidOrderId + " for user: " + userId);
    }

    @Test
    @DisplayName("Get specific order item by IDs - Item not found - Throws EntityNotFoundException")
    @Sql(
            scripts = "classpath:database/clear-all.sql",
            executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD
    )
    void getOrderItemByOrderIdAndItemId_ItemNotFound_ThrowsEntityNotFoundException() {
        Long userId = 1L;
        Long orderId = 10L;
        Long invalidItemId = 999L;

        EntityNotFoundException exception = assertThrows(
                EntityNotFoundException.class,
                () -> orderService.getOrderItemByOrderIdAndItemId(userId, orderId, invalidItemId)
        );
        assertThat(exception.getMessage())
                .isEqualTo("Can't find order item with id: " + invalidItemId
                        + " for order: " + orderId + " and user: " + userId);
    }

    @Test
    @DisplayName("Update order status - Order not found - Throws EntityNotFoundException")
    @Sql(
            scripts = "classpath:database/clear-all.sql",
            executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD
    )
    void updateOrderStatus_OrderNotFound_ThrowsEntityNotFoundException() {
        Long invalidOrderId = 999L;
        UpdateOrderStatusRequestDto requestDto = new UpdateOrderStatusRequestDto();
        requestDto.setStatus(Status.DELIVERED);

        EntityNotFoundException exception = assertThrows(
                EntityNotFoundException.class,
                () -> orderService.updateOrderStatus(invalidOrderId, requestDto)
        );
        assertThat(exception.getMessage()).isEqualTo("Can't find order with id: " + invalidOrderId);
    }
}
