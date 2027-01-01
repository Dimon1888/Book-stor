package com.example.project.repository;

import static org.assertj.core.api.Assertions.assertThat;
import com.example.project.AbstractIntegrationTest;
import com.example.project.model.ShoppingCart;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.transaction.annotation.Transactional;

@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Transactional
class ShoppingCartRepositoryTest extends AbstractIntegrationTest {

    @Autowired
    private ShoppingCartRepository shoppingCartRepository;

    @Test
    @DisplayName("Find shopping cart by user ID - Valid user ID - Returns shopping cart with items")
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
    void findByUserId_ValidUserId_ReturnsShoppingCart() {
        Long userId = 1L;

        Optional<ShoppingCart> shoppingCartOpt = shoppingCartRepository.findByUserId(userId);

        assertThat(shoppingCartOpt).isPresent();
        assertThat(shoppingCartOpt.get().getUser()).isNotNull();
        assertThat(shoppingCartOpt.get().getUser().getId()).isEqualTo(userId);
    }

    @Test
    @DisplayName("Find shopping cart by user ID - Non-existent user ID - Returns empty Optional")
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
    void findByUserId_NonExistentUserId_ReturnsEmpty() {
        Optional<ShoppingCart> shoppingCartOpt = shoppingCartRepository.findByUserId(999L);

        assertThat(shoppingCartOpt).isEmpty();
    }

    @Test
    @DisplayName("Find shopping cart by user ID - Null user ID - Returns empty Optional")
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
    void findByUserId_NullUserId_ReturnsEmpty() {
        Optional<ShoppingCart> shoppingCartOpt = shoppingCartRepository.findByUserId(null);

        assertThat(shoppingCartOpt).isEmpty();
    }
}
