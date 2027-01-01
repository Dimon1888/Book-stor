package com.example.project.controller;

import com.example.project.AbstractIntegrationTest;
import com.example.project.dto.CreateCategoryRequestDto;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithAnonymousUser;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc
class CategoryControllerIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private static final String PATH = "/categories";


    @Test
    @DisplayName("Get all categories - Valid user - Returns HTTP 200 OK")
    @WithMockUser(username = "user@example.com", roles = "USER")
    @Sql(
            scripts = {
                    "classpath:database/categories/remove-categories.sql",
                    "classpath:database/categories/add-categories.sql"
            },
            executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD
    )
    @Sql(
            scripts = "classpath:database/categories/remove-categories.sql",
            executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD
    )
    void getAll_ValidUser_ReturnsOk() throws Exception {
        mockMvc.perform(get(PATH)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(1))
                .andExpect(jsonPath("$.content[0].name").value("Fiction"));
    }

    @Test
    @DisplayName("Create category - Valid ADMIN request - Returns HTTP 201 Created")
    @WithMockUser(username = "admin@example.com", roles = "ADMIN")
    @Sql(
            scripts = "classpath:database/categories/remove-categories.sql",
            executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD
    )
    @Sql(
            scripts = "classpath:database/categories/remove-categories.sql",
            executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD
    )
    void createCategory_ValidDto_ReturnsCreated() throws Exception {
        CreateCategoryRequestDto requestDto = new CreateCategoryRequestDto(
                "Fantasy",
                "Fantasy books"
        );

        mockMvc.perform(post(PATH)
                        .with(csrf())
                        .content(objectMapper.writeValueAsString(requestDto))
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.name").value("Fantasy"))
                .andExpect(jsonPath("$.description").value("Fantasy books"));
    }

    @Test
    @DisplayName("Create category - Blank name - Returns HTTP 400 Bad Request")
    @WithMockUser(username = "admin@example.com", roles = "ADMIN")
    @Sql(
            scripts = "classpath:database/categories/remove-categories.sql",
            executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD
    )
    @Sql(
            scripts = "classpath:database/categories/remove-categories.sql",
            executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD
    )
    void createCategory_BlankName_ReturnsBadRequest() throws Exception {
        CreateCategoryRequestDto invalidDto = new CreateCategoryRequestDto(
                "",
                "Fantasy books"
        );

        mockMvc.perform(post(PATH)
                        .with(csrf())
                        .content(objectMapper.writeValueAsString(invalidDto))
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Create category - Non-admin user - Returns HTTP 403 Forbidden")
    @WithMockUser(username = "user@example.com", roles = "USER")
    @Sql(
            scripts = "classpath:database/categories/remove-categories.sql",
            executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD
    )
    @Sql(
            scripts = "classpath:database/categories/remove-categories.sql",
            executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD
    )
    void createCategory_UserRole_ReturnsForbidden() throws Exception {
        CreateCategoryRequestDto requestDto = new CreateCategoryRequestDto(
                "Fantasy",
                "Fantasy books"
        );

        mockMvc.perform(post(PATH)
                        .with(csrf())
                        .content(objectMapper.writeValueAsString(requestDto))
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Get all categories - Unauthenticated user - Returns HTTP 403 Forbidden")
    @WithAnonymousUser
    void getAll_Unauthenticated_ReturnsForbidden() throws Exception {
        mockMvc.perform(get(PATH)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isForbidden());
    }
}
