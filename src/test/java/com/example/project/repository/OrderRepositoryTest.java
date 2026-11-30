package com.example.project.repository;

import static org.assertj.core.api.Assertions.assertThat;
import com.example.project.model.Order;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.test.context.jdbc.Sql;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class OrderRepositoryTest {

    @Autowired
    private OrderRepository orderRepository;

    @Test
    @DisplayName("Find all orders by user ID with pagination - Returns list of orders")
    @Sql(scripts = {
            "/database/users/add-user.sql",
            "/database/categories/add-categories.sql",
            "/database/books/add-books.sql",
            "/database/orders/add-order.sql"
    }, executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    @Sql(scripts = {
            "/database/orders/remove-order.sql",
            "/database/books/remove-books.sql",
            "/database/categories/remove-categories.sql",
            "/database/users/remove-user.sql"
    }, executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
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
    @DisplayName("Find order by ID and user ID - Returns order")
    @Sql(scripts = {
            "/database/users/add-user.sql",
            "/database/categories/add-categories.sql",
            "/database/books/add-books.sql",
            "/database/orders/add-order.sql"
    }, executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    @Sql(scripts = {
            "/database/orders/remove-order.sql",
            "/database/books/remove-books.sql",
            "/database/categories/remove-categories.sql",
            "/database/users/remove-user.sql"
    }, executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
    void findByIdAndUserId_ValidIds_ReturnsOrder() {
        Long orderId = 1L;
        Long userId = 1L;

        Optional<Order> orderOpt = orderRepository.findByIdAndUserId(orderId, userId);

        assertThat(orderOpt).isPresent();
        assertThat(orderOpt.get().getId()).isEqualTo(orderId);
        assertThat(orderOpt.get().getUser().getId()).isEqualTo(userId);
    }
}
