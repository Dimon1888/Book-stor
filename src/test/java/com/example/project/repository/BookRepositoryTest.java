package com.example.project.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import com.example.project.model.Book;
import com.example.project.model.Category;
import java.math.BigDecimal;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.ActiveProfiles;

@DataJpaTest
@ActiveProfiles("test")
class BookRepositoryTest {

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private TestEntityManager entityManager;

    @Test
    @DisplayName("Find all books by category ID - Returns page of books")
    void findAllByCategoriesId_ValidCategoryId_ReturnsPage() {
        // Given: створюємо та зберігаємо категорію через EntityManager
        Category category = new Category();
        category.setName("Fantasy");
        category.setDescription("Fantasy books category");
        Category savedCategory = entityManager.persistFlushFind(category);

        // Створюємо та зберігаємо першу книгу, прив'язану до категорії
        Book book1 = new Book();
        book1.setTitle("The Hobbit");
        book1.setAuthor("J.R.R. Tolkien");
        book1.setIsbn("9780261102217");
        book1.setPrice(BigDecimal.valueOf(19.99));
        book1.setCategories(Set.of(savedCategory));
        entityManager.persist(book1);

        // Створюємо та зберігаємо другу книгу, прив'язану до категорії
        Book book2 = new Book();
        book2.setTitle("The Fellowship of the Ring");
        book2.setAuthor("J.R.R. Tolkien");
        book2.setIsbn("9780261102354");
        book2.setPrice(BigDecimal.valueOf(22.99));
        book2.setCategories(Set.of(savedCategory));
        entityManager.persistFlushFind(book2);

        PageRequest pageable = PageRequest.of(0, 10);

        // When: викликаємо метод репозиторію
        Page<Book> result = bookRepository.findAllByCategoriesId(savedCategory.getId(), pageable);

        // Then: перевіряємо результати
        assertFalse(result.isEmpty());
        List<Book> books = result.getContent();
        assertEquals(2, books.size());
    }
}
