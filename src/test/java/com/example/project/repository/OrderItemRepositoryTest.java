package com.example.project.repository;

import static org.assertj.core.api.Assertions.assertThat;
import com.example.project.AbstractIntegrationTest;
import com.example.project.model.OrderItem;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.transaction.annotation.Transactional;

@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Transactional
class OrderItemRepositoryTest extends AbstractIntegrationTest {

    @Autowired
    private OrderItemRepository orderItemRepository;

    @Test
    @DisplayName("Find all order items by order ID and user ID - Valid IDs - Returns list of items")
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
    @DisplayName("Find item by ID, order ID and user ID - Valid IDs - Returns order item")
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
    void findByIdAndOrderIdAndOrderUserId_ValidIds_ReturnsOrderItem() {
        Long itemId = 1L;
        Long orderId = 1L;
        Long userId = 1L;

        Optional<OrderItem> orderItemOpt = orderItemRepository
                .findByIdAndOrderIdAndOrderUserId(itemId, orderId, userId);

        assertThat(orderItemOpt).isPresent();
        assertThat(orderItemOpt.get().getId()).isEqualTo(itemId);
        assertThat(orderItemOpt.get().getOrder().getId()).isEqualTo(orderId);
        assertThat(orderItemOpt.get().getOrder().getUser().getId()).isEqualTo(userId);
    }

    @Test
    @DisplayName("Find item by ID and order ID - Valid IDs - Returns order item")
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
    void findByIdAndOrderId_ValidIds_ReturnsOrderItem() {
        Long itemId = 1L;
        Long orderId = 1L;

        Optional<OrderItem> orderItemOpt = orderItemRepository.findByIdAndOrderId(itemId, orderId);

        assertThat(orderItemOpt).isPresent();
        assertThat(orderItemOpt.get().getId()).isEqualTo(itemId);
        assertThat(orderItemOpt.get().getOrder().getId()).isEqualTo(orderId);
    }

    @Test
    @DisplayName("Find all order items by order ID and user ID - Wrong user ID - Returns empty list")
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
    void findAllByOrderIdAndOrderUserId_WrongUserId_ReturnsEmptyList() {
        List<OrderItem> orderItems = orderItemRepository.findAllByOrderIdAndOrderUserId(1L, 999L);

        assertThat(orderItems).isEmpty();
    }

    @Test
    @DisplayName("Find item by ID, order ID and user ID - Wrong user ID - Returns empty Optional")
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
    void findByIdAndOrderIdAndOrderUserId_WrongUserId_ReturnsEmpty() {
        Optional<OrderItem> orderItemOpt = orderItemRepository
                .findByIdAndOrderIdAndOrderUserId(1L, 1L, 999L);

        assertThat(orderItemOpt).isEmpty();
    }

    @Test
    @DisplayName("Find item by ID and order ID - Non-existent item ID - Returns empty Optional")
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
    void findByIdAndOrderId_NonExistentItemId_ReturnsEmpty() {
        Optional<OrderItem> orderItemOpt = orderItemRepository.findByIdAndOrderId(999L, 1L);

        assertThat(orderItemOpt).isEmpty();
    }
}
