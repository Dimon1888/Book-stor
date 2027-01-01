package com.example.project.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import com.example.project.AbstractIntegrationTest;
import com.example.project.model.Book;
import com.example.project.model.Category;
import java.math.BigDecimal;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.transaction.annotation.Transactional;

@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Transactional
class BookRepositoryTest extends AbstractIntegrationTest {

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Test
    @DisplayName("Find all books by valid category ID - Returns page of books")
    void findAllByCategoriesId_ValidCategoryId_ReturnsPage() {
        Category category = new Category();
        category.setName("Fantasy");
        category.setDescription("Fantasy books category");
        Category savedCategory = categoryRepository.save(category);

        Book book1 = new Book();
        book1.setTitle("The Hobbit");
        book1.setAuthor("J.R.R. Tolkien");
        book1.setIsbn("9780261102217");
        book1.setPrice(BigDecimal.valueOf(19.99));
        book1.setCategories(Set.of(savedCategory));
        bookRepository.save(book1);

        Book book2 = new Book();
        book2.setTitle("The Fellowship of the Ring");
        book2.setAuthor("J.R.R. Tolkien");
        book2.setIsbn("9780261102354");
        book2.setPrice(BigDecimal.valueOf(22.99));
        book2.setCategories(Set.of(savedCategory));
        bookRepository.save(book2);

        PageRequest pageable = PageRequest.of(0, 10);

        Page<Book> result = bookRepository.findAllByCategoriesId(savedCategory.getId(), pageable);

        assertFalse(result.isEmpty());
        List<Book> books = result.getContent();
        assertEquals(2, books.size());
    }

    @Test
    @DisplayName("Find all books by category with no books - Returns empty page")
    void findAllByCategoriesId_EmptyCategory_ReturnsEmptyPage() {
        Category emptyCategory = new Category();
        emptyCategory.setName("Empty Category");
        emptyCategory.setDescription("No books here");
        Category savedCategory = categoryRepository.save(emptyCategory);

        Page<Book> result = bookRepository.findAllByCategoriesId(savedCategory.getId(), PageRequest.of(0, 10));

        assertTrue(result.isEmpty());
        assertEquals(0, result.getTotalElements());
    }

    @Test
    @DisplayName("Find all books by non-existent category ID - Returns empty page")
    void findAllByCategoriesId_NonExistentCategoryId_ReturnsEmptyPage() {
        Page<Book> result = bookRepository.findAllByCategoriesId(999999L, PageRequest.of(0, 10));

        assertTrue(result.isEmpty());
        assertEquals(0, result.getTotalElements());
    }
}
