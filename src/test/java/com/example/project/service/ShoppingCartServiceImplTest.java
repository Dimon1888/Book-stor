package com.example.project.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.example.project.AbstractIntegrationTest;
import com.example.project.dto.CreateCartItemRequestDto;
import com.example.project.dto.ShoppingCartDto;
import com.example.project.exception.EntityNotFoundException;
import com.example.project.repository.BookRepository;
import com.example.project.repository.CartItemRepository;
import com.example.project.repository.ShoppingCartRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.jdbc.Sql;

class ShoppingCartServiceImplTest extends AbstractIntegrationTest {

    @Autowired
    private ShoppingCartService shoppingCartService;

    @Autowired
    private ShoppingCartRepository shoppingCartRepository;

    @Autowired
    private CartItemRepository cartItemRepository;

    @Autowired
    private BookRepository bookRepository;

    @Test
    @DisplayName("Get shopping cart by valid user ID - Returns ShoppingCartDto")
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
    void getShoppingCart_ValidUserId_ReturnsShoppingCartDto() {
        Long userId = 1L;

        ShoppingCartDto actual = shoppingCartService.getShoppingCart(userId);

        assertThat(actual).isNotNull();
        assertThat(actual.userId()).isEqualTo(userId);
        assertThat(shoppingCartRepository.findByUserId(userId)).isPresent();
    }


    @Test
    @DisplayName("Add item to shopping cart - Valid book ID and quantity - Saves item and returns updated ShoppingCartDto")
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
    void addCartItem_ValidRequest_ReturnsUpdatedShoppingCartDto() {
        Long userId = 1L;
        Long bookId = 1L;
        CreateCartItemRequestDto requestDto = new CreateCartItemRequestDto(bookId, 2);

        ShoppingCartDto result = shoppingCartService.addCartItem(userId, requestDto);

        assertThat(result).isNotNull();
        assertThat(result.userId()).isEqualTo(userId);
        assertThat(result.cartItems()).isNotEmpty();
        assertThat(bookRepository.findById(bookId)).isPresent();
    }

    @Test
    @DisplayName("Get shopping cart for non-existing user - Throws EntityNotFoundException")
    @Sql(
            scripts = "classpath:database/clear-all.sql",
            executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD
    )
    void getShoppingCart_InvalidUserId_ThrowsEntityNotFoundException() {
        Long invalidUserId = 999L;

        assertThrows(
                EntityNotFoundException.class,
                () -> shoppingCartService.getShoppingCart(invalidUserId)
        );
    }

    @Test
    @DisplayName("Add item to shopping cart - Non-existent user ID - Throws EntityNotFoundException")
    @Sql(
            scripts = {
                    "classpath:database/clear-all.sql",
                    "classpath:database/categories/add-categories.sql",
                    "classpath:database/books/add-books.sql"
            },
            executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD
    )
    @Sql(
            scripts = "classpath:database/clear-all.sql",
            executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD
    )
    void addCartItem_InvalidUserId_ThrowsEntityNotFoundException() {
        CreateCartItemRequestDto requestDto = new CreateCartItemRequestDto(1L, 2);

        assertThrows(
                EntityNotFoundException.class,
                () -> shoppingCartService.addCartItem(999L, requestDto)
        );
    }

    @Test
    @DisplayName("Add item to shopping cart - Non-existent book ID - Throws EntityNotFoundException")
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
    void addCartItem_InvalidBookId_ThrowsEntityNotFoundException() {
        CreateCartItemRequestDto requestDto = new CreateCartItemRequestDto(9999L, 1);

        assertThrows(
                EntityNotFoundException.class,
                () -> shoppingCartService.addCartItem(1L, requestDto)
        );
    }
}