package com.example.project.repository;

import static org.assertj.core.api.Assertions.assertThat;
import com.example.project.AbstractIntegrationTest;
import com.example.project.model.Order;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.transaction.annotation.Transactional;

@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Transactional
class OrderRepositoryTest extends AbstractIntegrationTest {

    @Autowired
    private OrderRepository orderRepository;

    @Test
    @DisplayName("Find all orders by user ID with pagination - Valid user ID - Returns list of orders")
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
    void findAllByUserId_ValidUserId_ReturnsOrdersList() {
        Long userId = 1L;
        Pageable pageable = PageRequest.of(0, 10);

        List<Order> orders = orderRepository.findAllByUserId(userId, pageable);

        assertThat(orders)
                .isNotNull()
                .isNotEmpty()
                .hasSize(1);
        assertThat(orders.get(0).getId()).isEqualTo(1L);
        assertThat(orders.get(0).getUser().getId()).isEqualTo(userId);
    }

    @Test
    @DisplayName("Find order by ID and user ID - Valid IDs - Returns order")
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
    void findByIdAndUserId_ValidIds_ReturnsOrder() {
        Long orderId = 1L;
        Long userId = 1L;

        Optional<Order> orderOpt = orderRepository.findByIdAndUserId(orderId, userId);

        assertThat(orderOpt).isPresent();
        assertThat(orderOpt.get().getId()).isEqualTo(orderId);
        assertThat(orderOpt.get().getUser().getId()).isEqualTo(userId);
    }

    @Test
    @DisplayName("Find all orders by user ID - User without orders - Returns empty list")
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
    void findAllByUserId_UserWithoutOrders_ReturnsEmptyList() {
        Pageable pageable = PageRequest.of(0, 10);

        List<Order> orders = orderRepository.findAllByUserId(999L, pageable);

        assertThat(orders).isEmpty();
    }

    @Test
    @DisplayName("Find order by ID and user ID - Wrong user ID - Returns empty Optional")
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
    void findByIdAndUserId_WrongUserId_ReturnsEmpty() {
        Optional<Order> orderOpt = orderRepository.findByIdAndUserId(1L, 999L);

        assertThat(orderOpt).isEmpty();
    }

    @Test
    @DisplayName("Find order by ID and user ID - Non-existent order ID - Returns empty Optional")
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
    void findByIdAndUserId_NonExistentOrderId_ReturnsEmpty() {
        Optional<Order> orderOpt = orderRepository.findByIdAndUserId(999L, 1L);

        assertThat(orderOpt).isEmpty();
    }
}
