package com.example.project.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import com.example.project.AbstractIntegrationTest;
import com.example.project.dto.BookDto;
import com.example.project.dto.BookDtoWithoutCategoryIds;
import com.example.project.dto.BookSearchParametersDto;
import com.example.project.dto.CreateBookRequestDto;
import com.example.project.exception.EntityNotFoundException;
import com.example.project.repository.BookRepository;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.test.context.jdbc.Sql;

class BookServiceImplTest extends AbstractIntegrationTest {

    @Autowired
    private BookService bookService;

    @Autowired
    private BookRepository bookRepository;

    @Test
    @DisplayName("Get all books - Valid pageable - Returns page of BookDto")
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
    void getAll_ValidPageable_ReturnsPageBookDto() {
        Pageable pageable = PageRequest.of(0, 10);

        Page<BookDto> result = bookService.getAll(pageable);

        assertThat(result).isNotNull();
        assertThat(result.getContent()).hasSize(2);
    }

    @Test
    @DisplayName("Search books - Valid title parameter - Returns matching BookDto")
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
    void search_ValidTitle_ReturnsMatchingBookDto() {
        Pageable pageable = PageRequest.of(0, 10);
        BookSearchParametersDto searchParams = new BookSearchParametersDto("Sample Book 1", null, null);

        Page<BookDto> result = bookService.search(searchParams, pageable);

        assertThat(result).isNotNull();
        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getTitle()).isEqualTo("Sample Book 1");
    }

    @Test
    @DisplayName("Get book by ID - Existing ID - Returns BookDto")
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
    void getBookById_ValidId_ReturnsBookDto() {
        BookDto result = bookService.getBookById(1L);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getTitle()).isEqualTo("Sample Book 1");
    }

    @Test
    @DisplayName("Create book - Valid request - Saves book in DB and returns BookDto")
    @Sql(
            scripts = {
                    "classpath:database/clear-all.sql",
                    "classpath:database/categories/add-categories.sql"
            },
            executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD
    )
    @Sql(
            scripts = "classpath:database/clear-all.sql",
            executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD
    )
    void createBook_ValidRequest_ReturnsBookDto() {
        CreateBookRequestDto requestDto = buildRequestDto(
                "Clean Code",
                "Robert C. Martin",
                "978-0132350884",
                BigDecimal.valueOf(34.99),
                "Agile software craftsmanship",
                "clean-code.jpg",
                List.of(1L)
        );

        BookDto result = bookService.createBook(requestDto);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isNotNull();
        assertThat(result.getTitle()).isEqualTo("Clean Code");
        assertThat(bookRepository.findById(result.getId())).isPresent();
    }

    @Test
    @DisplayName("Update book - Valid ID and request - Updates book in DB and returns BookDto")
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
    void update_ValidId_ReturnsUpdatedBookDto() {
        CreateBookRequestDto requestDto = buildRequestDto(
                "Updated Book Title",
                "Updated Author",
                "978-0132350884",
                BigDecimal.valueOf(49.99),
                "Updated description",
                "updated.jpg",
                List.of(1L)
        );

        BookDto result = bookService.update(1L, requestDto);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getTitle()).isEqualTo("Updated Book Title");
    }

    @Test
    @DisplayName("Delete book by ID - Existing ID - Removes book")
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
    void deleteById_ValidId_Success() {
        bookService.deleteById(1L);

        assertThat(bookRepository.findById(1L)).isEmpty();
    }

    @Test
    @DisplayName("Get books by category ID - Valid ID - Returns page of BookDtoWithoutCategoryIds")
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
    void getBooksByCategoryId_ValidId_ReturnsPage() {
        Pageable pageable = PageRequest.of(0, 10);

        Page<BookDtoWithoutCategoryIds> result = bookService.getBooksByCategoryId(1L, pageable);

        assertThat(result).isNotNull();
        assertThat(result.getContent()).hasSize(2);
    }

    @Test
    @DisplayName("Get all books - Empty database - Returns empty page")
    @Sql(
            scripts = "classpath:database/clear-all.sql",
            executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD
    )
    void getAll_EmptyDatabase_ReturnsEmptyPage() {
        Pageable pageable = PageRequest.of(0, 10);

        Page<BookDto> result = bookService.getAll(pageable);

        assertThat(result).isNotNull();
        assertThat(result.isEmpty()).isTrue();
    }

    @Test
    @DisplayName("Search books - Non-matching title - Returns empty page")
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
    void search_NoMatches_ReturnsEmptyPage() {
        Pageable pageable = PageRequest.of(0, 10);
        BookSearchParametersDto searchParams = new BookSearchParametersDto("NonExistentTitle", null, null);

        Page<BookDto> result = bookService.search(searchParams, pageable);

        assertThat(result).isNotNull();
        assertThat(result.isEmpty()).isTrue();
    }

    @Test
    @DisplayName("Get book by ID - Non-existent ID - Throws EntityNotFoundException")
    @Sql(
            scripts = "classpath:database/clear-all.sql",
            executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD
    )
    void getBookById_InvalidId_ThrowsEntityNotFoundException() {
        assertThrows(EntityNotFoundException.class, () -> bookService.getBookById(9999L));
    }

    @Test
    @DisplayName("Update book - Non-existent ID - Throws EntityNotFoundException")
    @Sql(
            scripts = "classpath:database/clear-all.sql",
            executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD
    )
    void update_InvalidId_ThrowsEntityNotFoundException() {
        CreateBookRequestDto requestDto = buildRequestDto(
                "Updated Book Title",
                "Updated Author",
                "978-0132350884",
                BigDecimal.valueOf(49.99),
                "Updated description",
                "updated.jpg",
                List.of(1L)
        );

        assertThrows(EntityNotFoundException.class, () -> bookService.update(9999L, requestDto));
    }

    @Test
    @DisplayName("Delete book by ID - Non-existent ID - Throws EntityNotFoundException")
    @Sql(
            scripts = "classpath:database/clear-all.sql",
            executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD
    )
    void deleteById_InvalidId_ThrowsEntityNotFoundException() {
        assertThrows(EntityNotFoundException.class, () -> bookService.deleteById(9999L));
    }

    @Test
    @DisplayName("Get books by category ID - Category without books - Returns empty page")
    @Sql(
            scripts = {
                    "classpath:database/clear-all.sql",
                    "classpath:database/categories/add-categories.sql"
            },
            executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD
    )
    @Sql(
            scripts = "classpath:database/clear-all.sql",
            executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD
    )
    void getBooksByCategoryId_EmptyCategory_ReturnsEmptyPage() {
        Pageable pageable = PageRequest.of(0, 10);

        Page<BookDtoWithoutCategoryIds> result = bookService.getBooksByCategoryId(2L, pageable);

        assertThat(result).isNotNull();
        assertThat(result.isEmpty()).isTrue();
    }

    private CreateBookRequestDto buildRequestDto(
            String title,
            String author,
            String isbn,
            BigDecimal price,
            String description,
            String coverImage,
            List<Long> categoryIds
    ) {
        CreateBookRequestDto dto = new CreateBookRequestDto();
        dto.setTitle(title);
        dto.setAuthor(author);
        dto.setIsbn(isbn);
        dto.setPrice(price);
        dto.setDescription(description);
        dto.setCoverImage(coverImage);
        dto.setCategoryIds(categoryIds);
        return dto;
    }
}
