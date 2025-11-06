package com.bivgroup.annotation;

import jakarta.validation.Payload;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.lang.annotation.Annotation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNoException;

@ExtendWith(MockitoExtension.class)
@DisplayName("Rating Validator Tests")
class RatingValidatorTest {

    private RatingValidator validator;

    @BeforeEach
    void setUp() {
        validator = new RatingValidator();
    }

    @Test
    @DisplayName("Should initialize validator")
    void shouldInitializeValidator() {
        // Given
        ValidRating annotation = createValidRatingAnnotation();

        // When & Then
        assertThatNoException().isThrownBy(() -> validator.initialize(annotation));
    }

    @Test
    @DisplayName("Should accept null rating")
    void shouldAcceptNullRating() {
        // When
        boolean isValid = validator.isValid(null, null);

        // Then
        assertThat(isValid).isTrue();
    }

    @Test
    @DisplayName("Should accept valid ratings")
    void shouldAcceptValidRatings() {
        // When & Then
        assertThat(validator.isValid(1, null)).isTrue();
        assertThat(validator.isValid(2, null)).isTrue();
        assertThat(validator.isValid(3, null)).isTrue();
        assertThat(validator.isValid(4, null)).isTrue();
        assertThat(validator.isValid(5, null)).isTrue();
    }

    @Test
    @DisplayName("Should reject rating less than 1")
    void shouldRejectRatingLessThan1() {
        // When & Then
        assertThat(validator.isValid(0, null)).isFalse();
        assertThat(validator.isValid(-1, null)).isFalse();
        assertThat(validator.isValid(Integer.MIN_VALUE, null)).isFalse();
    }

    @Test
    @DisplayName("Should reject rating greater than 5")
    void shouldRejectRatingGreaterThan5() {
        // When & Then
        assertThat(validator.isValid(6, null)).isFalse();
        assertThat(validator.isValid(10, null)).isFalse();
        assertThat(validator.isValid(Integer.MAX_VALUE, null)).isFalse();
    }

    @Test
    @DisplayName("Should handle edge cases")
    void shouldHandleEdgeCases() {
        // When & Then
        assertThat(validator.isValid(1, null)).isTrue();  // Lower bound
        assertThat(validator.isValid(5, null)).isTrue();  // Upper bound
        assertThat(validator.isValid(0, null)).isFalse(); // Just below lower bound
        assertThat(validator.isValid(6, null)).isFalse(); // Just above upper bound
    }

    private ValidRating createValidRatingAnnotation() {
        return new ValidRating() {
            @Override
            public Class<? extends Annotation> annotationType() {
                return null;
            }

            @Override
            public String message() {
                return "Rating must be between 1 and 5";
            }

            @Override
            public Class<?>[] groups() {
                return new Class[]{};
            }

            @Override
            public Class<? extends Payload>[] payload() {
                return new Class[]{};
            }
        };
    }
}
