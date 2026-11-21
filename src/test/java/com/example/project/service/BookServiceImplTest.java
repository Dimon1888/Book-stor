package com.example.project.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.project.dto.BookDto;
import com.example.project.dto.BookDtoWithoutCategoryIds;
import com.example.project.dto.BookSearchParametersDto;
import com.example.project.dto.CreateBookRequestDto;
import com.example.project.exception.EntityNotFoundException;
import com.example.project.mapper.BookMapper;
import com.example.project.model.Book;
import com.example.project.repository.BookRepository;
import com.example.project.repository.book.BookSpecificationBuilder;
import com.example.project.service.impl.BookServiceImpl;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

@ExtendWith(MockitoExtension.class)
class BookServiceImplTest {

    @Mock
    private BookRepository bookRepository;

    @Mock
    private BookMapper bookMapper;

    @Mock
    private BookSpecificationBuilder bookSpecificationBuilder;

    @InjectMocks
    private BookServiceImpl bookService;

    @Test
    @DisplayName("Get all books - Returns page of BookDto")
    void getAll_ValidPageable_ReturnsPageBookDto() {
        Pageable pageable = PageRequest.of(0, 10);
        Book book = new Book();
        BookDto bookDto = new BookDto();
        Page<Book> bookPage = new PageImpl<>(List.of(book), pageable, 1);

        when(bookRepository.findAll(pageable)).thenReturn(bookPage);
        when(bookMapper.toDto(book)).thenReturn(bookDto);

        Page<BookDto> result = bookService.getAll(pageable);

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals(bookDto, result.getContent().get(0));
        verify(bookRepository).findAll(pageable);
        verify(bookMapper).toDto(book);
    }

    @Test
    @DisplayName("Search books - Returns page of BookDto")
    void search_ValidParameters_ReturnsPageBookDto() {
        // Given
        Pageable pageable = PageRequest.of(0, 10);
        BookSearchParametersDto searchParams = new BookSearchParametersDto("Java", "Author", "SomeValue");
        Book book = new Book();
        BookDto bookDto = new BookDto();
        Page<Book> bookPage = new PageImpl<>(List.of(book), pageable, 1);
        Specification<Book> spec = (root, query, criteriaBuilder) -> null;

        when(bookSpecificationBuilder.build(searchParams)).thenReturn(spec);
        when(bookRepository.findAll(spec, pageable)).thenReturn(bookPage);
        when(bookMapper.toDto(book)).thenReturn(bookDto);

        Page<BookDto> result = bookService.search(searchParams, pageable);

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals(bookDto, result.getContent().get(0));
        verify(bookSpecificationBuilder).build(searchParams);
        verify(bookRepository).findAll(spec, pageable);
    }

    @Test
    @DisplayName("Get book by valid ID - Returns BookDto")
    void getBookById_ValidId_ReturnsBookDto() {
        Long bookId = 1L;
        Book book = new Book();
        BookDto bookDto = new BookDto();

        when(bookRepository.findById(bookId)).thenReturn(Optional.of(book));
        when(bookMapper.toDto(book)).thenReturn(bookDto);

        BookDto result = bookService.getBookById(bookId);

        assertEquals(bookDto, result, "The returned BookDto should match the expected DTO");
        verify(bookRepository).findById(bookId);
        verify(bookMapper).toDto(book);
    }

    @Test
    @DisplayName("Get book by invalid ID - Throws EntityNotFoundException")
    void getBookById_InvalidId_ThrowsEntityNotFoundException() {
        Long invalidId = 999L;
        when(bookRepository.findById(invalidId)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> bookService.getBookById(invalidId));
        verify(bookRepository).findById(invalidId);
    }

    @Test
    @DisplayName("Create book - Returns saved BookDto")
    void createBook_ValidRequest_ReturnsBookDto() {
        CreateBookRequestDto requestDto = new CreateBookRequestDto();
        Book book = new Book();
        Book savedBook = new Book();
        BookDto bookDto = new BookDto();

        when(bookMapper.toEntity(requestDto)).thenReturn(book);
        when(bookRepository.save(book)).thenReturn(savedBook);
        when(bookMapper.toDto(savedBook)).thenReturn(bookDto);

        BookDto result = bookService.createBook(requestDto);

        assertEquals(bookDto, result);
        verify(bookMapper).toEntity(requestDto);
        verify(bookRepository).save(book);
        verify(bookMapper).toDto(savedBook);
    }

    @Test
    @DisplayName("Update book with valid ID - Returns updated BookDto")
    void update_ValidId_ReturnsUpdatedBookDto() {
        Long bookId = 1L;
        CreateBookRequestDto requestDto = new CreateBookRequestDto();
        Book book = new Book();
        Book updatedBook = new Book();
        BookDto bookDto = new BookDto();

        when(bookRepository.findById(bookId)).thenReturn(Optional.of(book));
        when(bookRepository.save(book)).thenReturn(updatedBook);
        when(bookMapper.toDto(updatedBook)).thenReturn(bookDto);

        BookDto result = bookService.update(bookId, requestDto);

        assertEquals(bookDto, result);
        verify(bookRepository).findById(bookId);
        verify(bookMapper).updateBookFromDto(requestDto, book);
        verify(bookRepository).save(book);
        verify(bookMapper).toDto(updatedBook);
    }

    @Test
    @DisplayName("Update book with invalid ID - Throws EntityNotFoundException")
    void update_InvalidId_ThrowsEntityNotFoundException() {
        Long invalidId = 999L;
        CreateBookRequestDto requestDto = new CreateBookRequestDto();

        when(bookRepository.findById(invalidId)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> bookService.update(invalidId, requestDto));
        verify(bookRepository).findById(invalidId);
        verify(bookRepository, never()).save(any());
    }

    @Test
    @DisplayName("Delete book with valid ID - Success")
    void deleteById_ValidId_Success() {
        Long bookId = 1L;

        when(bookRepository.existsById(bookId)).thenReturn(true);

        bookService.deleteById(bookId);

        verify(bookRepository).existsById(bookId);
        verify(bookRepository).deleteById(bookId);
    }

    @Test
    @DisplayName("Delete book with invalid ID - Throws EntityNotFoundException")
    void deleteById_InvalidId_ThrowsEntityNotFoundException() {
        Long invalidId = 999L;

        when(bookRepository.existsById(invalidId)).thenReturn(false);

        assertThrows(EntityNotFoundException.class, () -> bookService.deleteById(invalidId));
        verify(bookRepository).existsById(invalidId);
        verify(bookRepository, never()).deleteById(any());
    }

    @Test
    @DisplayName("Get books by category ID - Returns page of BookDtoWithoutCategoryIds")
    void getBooksByCategoryId_ValidId_ReturnsPage() {
        Long categoryId = 1L;
        Pageable pageable = PageRequest.of(0, 10);
        Book book = new Book();
        BookDtoWithoutCategoryIds dtoWithoutCategories = new BookDtoWithoutCategoryIds(
                1L, "Test Title", "Test Author", "1234567890",
                java.math.BigDecimal.valueOf(100.0), "Test Description", "Test Image"
        );
        Page<Book> bookPage = new PageImpl<>(List.of(book), pageable, 1);

        when(bookRepository.findAllByCategoriesId(categoryId, pageable)).thenReturn(bookPage);
        when(bookMapper.toDtoWithoutCategories(book)).thenReturn(dtoWithoutCategories);

        Page<BookDtoWithoutCategoryIds> result = bookService.getBooksByCategoryId(categoryId, pageable);

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals(dtoWithoutCategories, result.getContent().get(0));
        verify(bookRepository).findAllByCategoriesId(categoryId, pageable);
        verify(bookMapper).toDtoWithoutCategories(book);
    }
}
