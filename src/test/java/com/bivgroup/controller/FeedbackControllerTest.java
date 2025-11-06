package com.bivgroup.controller;

import com.bivgroup.exception.FeedbackNotFoundException;
import com.bivgroup.exception.ValidationException;
import com.bivgroup.model.dto.FeedbackDto;
import com.bivgroup.service.FeedbackService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


@WebMvcTest(FeedbackController.class)
@DisplayName("Feedback Controller Tests")
class FeedbackControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private FeedbackService feedbackService;

    private FeedbackDto validDto;

    @BeforeEach
    void setUp() {
        validDto = FeedbackDto.builder()
                .userEmail("test@example.com")
                .message("Great service!")
                .category("general")
                .rating(5)
                .urgent(false)
                .build();
    }

    @Test
    @DisplayName("Should create feedback via POST")
    void shouldCreateFeedback() throws Exception {
        // Given
        when(feedbackService.create(any(FeedbackDto.class))).thenReturn(1L);

        // When & Then
        mockMvc.perform(post("/api/feedback")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""

                                {
                        "userEmail": "test@example.com",
                        "message": "Great service!",
                        "category": "general",
                        "rating": 5,
                        "urgent": false
                    }
                    """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("success"))
                .andExpect(jsonPath("$.message").value("Created"))
                .andExpect(jsonPath("$.data").value(1));

        verify(feedbackService).create(any(FeedbackDto.class));
    }

    @Test
    @DisplayName("Should return validation errors for invalid input")
    void shouldReturnValidationErrors() throws Exception {
        // When & Then
        mockMvc.perform(post("/api/feedback")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                    {
                        "userEmail": "invalid-email",
                        "message": "",
                        "rating": 6
                    }
                    """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value("error"))
                .andExpect(jsonPath("$.data.fieldErrors").isArray())
                .andExpect(jsonPath("$.data.fieldErrors.length()").value(3));

        verifyNoInteractions(feedbackService);
    }

    @Test
    @DisplayName("Should get feedback by ID")
    void shouldGetFeedbackById() throws Exception {
        // Given
        when(feedbackService.findById(1L)).thenReturn(validDto);

        // When & Then
        mockMvc.perform(get("/api/feedback/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("success"))
                .andExpect(jsonPath("$.data.userEmail").value("test@example.com"))
                .andExpect(jsonPath("$.data.message").value("Great service!"));

        verify(feedbackService).findById(1L);
    }

    @Test
    @DisplayName("Should return 404 for non-existent feedback")
    void shouldReturn404ForNonExistentFeedback() throws Exception {
        // Given
        when(feedbackService.findById(999L))
                .thenThrow(new FeedbackNotFoundException(999L));

        // When & Then
        mockMvc.perform(get("/api/feedback/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value("error"))
                .andExpect(jsonPath("$.data.message").value("Feedback not found: 999"));

        verify(feedbackService).findById(999L);
    }

    @Test
    @DisplayName("Should get all feedbacks")
    void shouldGetAllFeedbacks() throws Exception {
        // Given
        List<FeedbackDto> feedbacks = List.of(validDto);
        when(feedbackService.findAll()).thenReturn(feedbacks);

        // When & Then
        mockMvc.perform(get("/api/feedback"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("success"))
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data[0].userEmail").value("test@example.com"));

        verify(feedbackService).findAll();
    }

    @Test
    @DisplayName("Should get paginated feedbacks")
    void shouldGetPaginatedFeedbacks() throws Exception {
        // Given
        Page<FeedbackDto> page = new PageImpl<>(List.of(validDto));
        when(feedbackService.findPage(any(Pageable.class))).thenReturn(page);

        // When & Then
        mockMvc.perform(get("/api/feedback/page?page=0&size=10&sort=createdAt,desc")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("success"))
                .andExpect(jsonPath("$.data.content").isArray())
                .andExpect(jsonPath("$.data.content[0].userEmail").value("test@example.com"))
                .andExpect(jsonPath("$.data.totalElements").value(1))
                .andExpect(jsonPath("$.data.totalPages").value(1));

        verify(feedbackService).findPage(any(Pageable.class));
    }

    @Test
    @DisplayName("Should update feedback status")
    void shouldUpdateFeedbackStatus() throws Exception {
        // Given
        doNothing().when(feedbackService).updateStatus(1L, "PROCESSED");

        // When & Then
        mockMvc.perform(put("/api/feedback/1/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                    {"status": "PROCESSED"}
                    """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("success"))
                .andExpect(jsonPath("$.message").value("Updated"));

        verify(feedbackService).updateStatus(1L, "PROCESSED");
    }

    @Test
    @DisplayName("Should handle service validation exceptions")
    void shouldHandleServiceValidationExceptions() throws Exception {
        // Given
        when(feedbackService.create(any(FeedbackDto.class)))
                .thenThrow(new ValidationException("Business validation failed"));

        // When & Then
        mockMvc.perform(post("/api/feedback")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                    {
                        "userEmail": "test@example.com",
                        "message": "Valid message"
                    }
                    """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value("error"))
                .andExpect(jsonPath("$.data.message").value("Business validation failed"));

        verify(feedbackService).create(any(FeedbackDto.class));
    }

    @Test
    @DisplayName("Should handle malformed JSON")
    void shouldHandleMalformedJson() throws Exception {
        // When & Then
        mockMvc.perform(post("/api/feedback")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                    {
                        "userEmail": "test@example.com",
                        "message": "Valid message",
                    """)) // незакрытый JSON
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value("error"));

        verifyNoInteractions(feedbackService);
    }
}