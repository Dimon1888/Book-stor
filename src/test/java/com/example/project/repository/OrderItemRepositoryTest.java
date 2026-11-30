package com.example.project.repository;

import static org.assertj.core.api.Assertions.assertThat;
import com.example.project.model.OrderItem;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.jdbc.Sql;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class OrderItemRepositoryTest {

    @Autowired
    private OrderItemRepository orderItemRepository;

    @Test
    @DisplayName("Find all order items by order ID and user ID - Returns list of items")
    @Sql(scripts = {
            "/database/users/add-user.sql",
            "/database/categories/add-categories.sql",
            "/database/books/add-books.sql",
            "/database/orders/add-order.sql",
            "/database/order-items/add-order-items.sql"
    }, executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    @Sql(scripts = {
            "/database/order-items/remove-order-items.sql",
            "/database/orders/remove-order.sql",
            "/database/books/remove-books.sql",
            "/database/categories/remove-categories.sql",
            "/database/users/remove-user.sql"
    }, executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
    void findAllByOrderIdAndOrderUserId_ValidIds_ReturnsItemsList() {
        Long orderId = 1L;
        Long userId = 1L;

        List<OrderItem> orderItems = orderItemRepository.findAllByOrderIdAndOrderUserId(orderId, userId);

        assertThat(orderItems)
                .isNotNull()
                .isNotEmpty()
                .hasSize(1);
        assertThat(orderItems.get(0).getId()).isEqualTo(1L);
        assertThat(orderItems.get(0).getOrder().getId()).isEqualTo(orderId);
        assertThat(orderItems.get(0).getOrder().getUser().getId()).isEqualTo(userId);
    }

    @Test
    @DisplayName("Find item by ID, order ID and user ID - Returns order item")
    @Sql(scripts = {
            "/database/users/add-user.sql",
            "/database/categories/add-categories.sql",
            "/database/books/add-books.sql",
            "/database/orders/add-order.sql",
            "/database/order-items/add-order-items.sql"
    }, executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    @Sql(scripts = {
            "/database/order-items/remove-order-items.sql",
            "/database/orders/remove-order.sql",
            "/database/books/remove-books.sql",
            "/database/categories/remove-categories.sql",
            "/database/users/remove-user.sql"
    }, executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
    void findByIdAndOrderIdAndOrderUserId_ValidIds_ReturnsOrderItem() {
        Long itemId = 1L;
        Long orderId = 1L;
        Long userId = 1L;

        Optional<OrderItem> orderItemOpt = orderItemRepository.findByIdAndOrderIdAndOrderUserId(itemId, orderId, userId);

        assertThat(orderItemOpt).isPresent();
        assertThat(orderItemOpt.get().getId()).isEqualTo(itemId);
        assertThat(orderItemOpt.get().getOrder().getId()).isEqualTo(orderId);
        assertThat(orderItemOpt.get().getOrder().getUser().getId()).isEqualTo(userId);
    }

    @Test
    @DisplayName("Find item by ID and order ID - Returns order item")
    @Sql(scripts = {
            "/database/users/add-user.sql",
            "/database/categories/add-categories.sql",
            "/database/books/add-books.sql",
            "/database/orders/add-order.sql",
            "/database/order-items/add-order-items.sql"
    }, executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    @Sql(scripts = {
            "/database/order-items/remove-order-items.sql",
            "/database/orders/remove-order.sql",
            "/database/books/remove-books.sql",
            "/database/categories/remove-categories.sql",
            "/database/users/remove-user.sql"
    }, executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
    void findByIdAndOrderId_ValidIds_ReturnsOrderItem() {
        Long itemId = 1L;
        Long orderId = 1L;

        Optional<OrderItem> orderItemOpt = orderItemRepository.findByIdAndOrderId(itemId, orderId);

        assertThat(orderItemOpt).isPresent();
        assertThat(orderItemOpt.get().getId()).isEqualTo(itemId);
        assertThat(orderItemOpt.get().getOrder().getId()).isEqualTo(orderId);
    }
}
