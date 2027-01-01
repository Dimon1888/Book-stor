package com.example.project.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.example.project.AbstractIntegrationTest;
import com.example.project.dto.CategoryDto;
import com.example.project.dto.CreateCategoryRequestDto;
import com.example.project.exception.EntityNotFoundException;
import com.example.project.repository.CategoryRepository;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.test.context.jdbc.Sql;

class CategoryServiceImplTest extends AbstractIntegrationTest {

    @Autowired
    private CategoryService categoryService;

    @Autowired
    private CategoryRepository categoryRepository;

    @Test
    @DisplayName("Get all categories - Valid pageable - Returns page of CategoryDto")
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
    void findAll_ValidPageable_ReturnsPageCategoryDto() {
        Pageable pageable = PageRequest.of(0, 10);

        Page<CategoryDto> result = categoryService.findAll(pageable);

        assertThat(result).isNotNull();
        assertThat(result.getContent()).isNotEmpty();
    }

    @Test
    @DisplayName("Get category by ID - Existing ID - Returns CategoryDto")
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
    void getById_ValidId_ReturnsCategoryDto() {
        Long categoryId = 1L;

        CategoryDto result = categoryService.getById(categoryId);

        assertThat(result).isNotNull();
        assertThat(result.id()).isEqualTo(categoryId);
    }

    @Test
    @DisplayName("Save new category - Valid request - Saves category in DB and returns CategoryDto")
    @Sql(
            scripts = "classpath:database/clear-all.sql",
            executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD
    )
    @Sql(
            scripts = "classpath:database/clear-all.sql",
            executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD
    )
    void save_ValidDto_ReturnsCategoryDto() {
        CreateCategoryRequestDto requestDto = buildCategoryRequestDto(
                "Fiction",
                "Fiction description"
        );

        CategoryDto actual = categoryService.save(requestDto);

        assertThat(actual).isNotNull();
        assertThat(actual.id()).isNotNull();
        assertThat(actual.name()).isEqualTo("Fiction");
        assertThat(categoryRepository.findById(actual.id())).isPresent();
    }

    @Test
    @DisplayName("Update category - Existing ID - Updates category in DB and returns CategoryDto")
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
    void update_ValidId_ReturnsUpdatedCategoryDto() {
        CreateCategoryRequestDto requestDto = buildCategoryRequestDto(
                "Updated Category",
                "Updated description"
        );

        CategoryDto result = categoryService.update(1L, requestDto);

        assertThat(result).isNotNull();
        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.name()).isEqualTo("Updated Category");
    }

    @Test
    @DisplayName("Delete category by ID - Existing ID - Removes category")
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
    void deleteById_ValidId_Success() {
        categoryService.deleteById(1L);

        assertThat(categoryRepository.findById(1L)).isEmpty();
    }

    @Test
    @DisplayName("Get category by ID - Non-existent ID - Throws EntityNotFoundException")
    @Sql(
            scripts = "classpath:database/clear-all.sql",
            executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD
    )
    void getById_InvalidId_ThrowsEntityNotFoundException() {
        assertThrows(EntityNotFoundException.class, () -> categoryService.getById(9999L));
    }

    @Test
    @DisplayName("Update category - Non-existent ID - Throws EntityNotFoundException")
    @Sql(
            scripts = "classpath:database/clear-all.sql",
            executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD
    )
    void update_InvalidId_ThrowsEntityNotFoundException() {
        CreateCategoryRequestDto requestDto = buildCategoryRequestDto(
                "Updated Category",
                "Updated description"
        );

        assertThrows(EntityNotFoundException.class, () -> categoryService.update(9999L, requestDto));
    }

    @Test
    @DisplayName("Delete category by ID - Non-existent ID - Throws EntityNotFoundException")
    @Sql(
            scripts = "classpath:database/clear-all.sql",
            executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD
    )
    void deleteById_InvalidId_ThrowsEntityNotFoundException() {
        assertThrows(EntityNotFoundException.class, () -> categoryService.deleteById(9999L));
    }

    private CreateCategoryRequestDto buildCategoryRequestDto(String name, String description) {
        return new CreateCategoryRequestDto(name, description);
    }
}
