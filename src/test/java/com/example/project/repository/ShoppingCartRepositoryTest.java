package com.example.project.repository;

import static org.assertj.core.api.Assertions.assertThat;
import com.example.project.model.ShoppingCart;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.jdbc.Sql;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class ShoppingCartRepositoryTest {

    @Autowired
    private ShoppingCartRepository shoppingCartRepository;

    @Test
    @DisplayName("Find shopping cart by user ID - Returns shopping cart with items")
    @Sql(scripts = {
            "/database/users/add-user.sql",
            "/database/categories/add-categories.sql",
            "/database/books/add-books.sql",
            "/database/shopping-carts/add-shopping-cart.sql"
    }, executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    @Sql(scripts = {
            "/database/shopping-carts/remove-shopping-cart.sql",
            "/database/books/remove-books.sql",
            "/database/categories/remove-categories.sql",
            "/database/users/remove-user.sql"
    }, executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
    void findByUserId_ValidUserId_ReturnsShoppingCart() {
        Long userId = 1L;

        Optional<ShoppingCart> shoppingCartOpt = shoppingCartRepository.findByUserId(userId);

        assertThat(shoppingCartOpt).isPresent();
        assertThat(shoppingCartOpt.get().getUser()).isNotNull();
        assertThat(shoppingCartOpt.get().getUser().getId()).isEqualTo(userId);
    }
}
