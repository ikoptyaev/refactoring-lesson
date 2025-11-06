package com.bivgroup.service;

import com.bivgroup.exception.ValidationException;
import com.bivgroup.model.dto.FeedbackDto;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThatNoException;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@DisplayName("Feedback Validator Integration Test")
class FeedbackValidatorIntegrationTest {

    @Autowired
    private FeedbackValidator validator;

    @Test
    @DisplayName("Should integrate with real bean validation")
    void shouldIntegrateWithRealBeanValidation() {
        // Given
        FeedbackDto invalidDto = FeedbackDto.builder()
                .userEmail("invalid-email")
                .message("") // пустое сообщение
                .rating(6) // рейтинг вне диапазона
                .build();

        // When & Then
        assertThatThrownBy(() -> validator.validate(invalidDto))
                .isInstanceOf(ValidationException.class)
                .hasMessageContaining("Invalid email format")
                .hasMessageContaining("Message is required")
                .hasMessageContaining("Rating must be between 1 and 5");
    }

    @Test
    @DisplayName("Should pass real validation for correct DTO")
    void shouldPassRealValidationForCorrectDto() {
        // Given
        FeedbackDto validDto = FeedbackDto.builder()
                .userEmail("valid@example.com")
                .message("Valid message")
                .category("general")
                .rating(4)
                .urgent(false)
                .build();

        // When & Then
        assertThatNoException().isThrownBy(() -> validator.validate(validDto));
    }
}
