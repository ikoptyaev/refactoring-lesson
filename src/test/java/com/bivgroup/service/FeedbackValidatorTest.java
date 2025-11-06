package com.bivgroup.service;

import com.bivgroup.exception.ValidationException;
import com.bivgroup.model.dto.FeedbackDto;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThatNoException;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("Feedback Validator Tests")
class FeedbackValidatorTest {

    @Mock
    private Validator beanValidator;

    @InjectMocks
    private FeedbackValidator validator;

    private FeedbackDto validDto;

    @BeforeEach
    void setUp() {
        validDto = FeedbackDto.builder()
                .userEmail("test@example.com")
                .message("Valid message")
                .category("general")
                .rating(4)
                .urgent(false)
                .build();
    }

    @Test
    @DisplayName("Should validate correct feedback")
    void shouldValidateCorrectFeedback() {
        // Given
        when(beanValidator.validate(validDto)).thenReturn(Collections.emptySet());

        // When & Then
        assertThatNoException().isThrownBy(() -> validator.validate(validDto));
        verify(beanValidator).validate(validDto);
    }

    @Test
    @DisplayName("Should throw exception for bean validation errors")
    void shouldThrowExceptionForBeanValidationErrors() {
        // Given
        ConstraintViolation<FeedbackDto> violation1 = mock(ConstraintViolation.class);
        ConstraintViolation<FeedbackDto> violation2 = mock(ConstraintViolation.class);

        when(violation1.getMessage()).thenReturn("Invalid email format");
        when(violation2.getMessage()).thenReturn("Message is required");

        Set<ConstraintViolation<FeedbackDto>> violations = Set.of(violation1, violation2);
        when(beanValidator.validate(validDto)).thenReturn(violations);

        // When & Then
        assertThatThrownBy(() -> validator.validate(validDto))
                .isInstanceOf(ValidationException.class)
                .hasMessage("Message is required, Invalid email format");

        verify(beanValidator).validate(validDto);
    }

/*    @Test
    @DisplayName("Should throw exception for business rule violation - complaint with high rating")
    void shouldThrowExceptionForComplaintWithHighRating() {
        // Given
        when(beanValidator.validate(validDto)).thenReturn(Collections.emptySet());
        validDto.setCategory("complaint");
        validDto.setRating(5);

        // When & Then
        assertThatThrownBy(() -> validator.validate(validDto))
                .isInstanceOf(ValidationException.class)
                .hasMessage("Complaints cannot have high ratings");

        verify(beanValidator).validate(validDto);
    }

 */

    @Test
    @DisplayName("Should accept complaint with low rating")
    void shouldAcceptComplaintWithLowRating() {
        // Given
        when(beanValidator.validate(validDto)).thenReturn(Collections.emptySet());
        validDto.setCategory("complaint");
        validDto.setRating(2);

        // When & Then
        assertThatNoException().isThrownBy(() -> validator.validate(validDto));
        verify(beanValidator).validate(validDto);
    }

    @Test
    @DisplayName("Should accept complaint with null rating")
    void shouldAcceptComplaintWithNullRating() {
        // Given
        when(beanValidator.validate(validDto)).thenReturn(Collections.emptySet());
        validDto.setCategory("complaint");
        validDto.setRating(null);

        // When & Then
        assertThatNoException().isThrownBy(() -> validator.validate(validDto));
        verify(beanValidator).validate(validDto);
    }

    @Test
    @DisplayName("Should accept non-complaint with high rating")
    void shouldAcceptNonComplaintWithHighRating() {
        // Given
        when(beanValidator.validate(validDto)).thenReturn(Collections.emptySet());
        validDto.setCategory("suggestion");
        validDto.setRating(5);

        // When & Then
        assertThatNoException().isThrownBy(() -> validator.validate(validDto));
        verify(beanValidator).validate(validDto);
    }

    @Test
    @DisplayName("Should handle empty violation messages")
    void shouldHandleEmptyViolationMessages() {
        // Given
        ConstraintViolation<FeedbackDto> violation = mock(ConstraintViolation.class);
        when(violation.getMessage()).thenReturn("");

        Set<ConstraintViolation<FeedbackDto>> violations = Set.of(violation);
        when(beanValidator.validate(validDto)).thenReturn(violations);

        // When & Then
        assertThatThrownBy(() -> validator.validate(validDto))
                .isInstanceOf(ValidationException.class)
                .hasMessage("");

        verify(beanValidator).validate(validDto);
    }

    @Test
    @DisplayName("Should handle null violation messages")
    void shouldHandleNullViolationMessages() {
        // Given
        ConstraintViolation<FeedbackDto> violation = mock(ConstraintViolation.class);
        when(violation.getMessage()).thenReturn(null);

        Set<ConstraintViolation<FeedbackDto>> violations = Set.of(violation);
        when(beanValidator.validate(validDto)).thenReturn(violations);

        // When & Then
        assertThatThrownBy(() -> validator.validate(validDto))
                .isInstanceOf(ValidationException.class)
                .hasMessage("null");

        verify(beanValidator).validate(validDto);
    }
}
