package com.bivgroup.repository;

import com.bivgroup.model.Feedback;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@DisplayName("Feedback Repository Tests")
class FeedbackRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private FeedbackRepository repository;

    private Feedback savedFeedback;

    @BeforeEach
    void setUp() {
        // Cleanup before each test
        repository.deleteAll();

        Feedback feedback = Feedback.builder()
                .userEmail("test@example.com")
                .message("Test message")
                .category("general")
                .rating(5)
                .urgent(false)
                .createdAt(LocalDateTime.now())
                .status("NEW")
                .build();

        savedFeedback = entityManager.persistAndFlush(feedback);
    }

    @Test
    @DisplayName("Should save feedback successfully")
    void shouldSaveFeedbackSuccessfully() {
        // Given
        Feedback newFeedback = Feedback.builder()
                .userEmail("new@example.com")
                .message("New message")
                .category("bug")
                .rating(3)
                .urgent(true)
                .createdAt(LocalDateTime.now())
                .status("NEW")
                .build();

        // When
        Feedback result = repository.save(newFeedback);

        // Then
        assertThat(result.getId()).isNotNull();
        assertThat(result.getUserEmail()).isEqualTo("new@example.com");
        assertThat(result.getMessage()).isEqualTo("New message");
        assertThat(result.getCategory()).isEqualTo("bug");
        assertThat(result.getRating()).isEqualTo(3);
        assertThat(result.getUrgent()).isTrue();
    }

    @Test
    @DisplayName("Should find feedback by ID")
    void shouldFindFeedbackById() {
        // When
        Optional<Feedback> result = repository.findById(savedFeedback.getId());

        // Then
        assertThat(result).isPresent();
        assertThat(result.get().getUserEmail()).isEqualTo("test@example.com");
        assertThat(result.get().getMessage()).isEqualTo("Test message");
    }

    @Test
    @DisplayName("Should return empty when feedback not found")
    void shouldReturnEmptyWhenFeedbackNotFound() {
        // When
        Optional<Feedback> result = repository.findById(999L);

        // Then
        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("Should find all feedbacks")
    void shouldFindAllFeedbacks() {
        // Given
        Feedback anotherFeedback = Feedback.builder()
                .userEmail("another@example.com")
                .message("Another message")
                .category("suggestion")
                .rating(4)
                .urgent(false)
                .createdAt(LocalDateTime.now())
                .status("NEW")
                .build();
        entityManager.persistAndFlush(anotherFeedback);

        // When
        List<Feedback> result = repository.findAll();

        // Then
        assertThat(result).hasSize(2);
        assertThat(result)
                .extracting(Feedback::getUserEmail)
                .containsExactlyInAnyOrder("test@example.com", "another@example.com");
    }

    @Test
    @DisplayName("Should update feedback")
    void shouldUpdateFeedback() {
        // Given
        savedFeedback.setStatus("PROCESSED");
        savedFeedback.setMessage("Updated message");

        // When
        Feedback result = repository.save(savedFeedback);

        // Then
        assertThat(result.getStatus()).isEqualTo("PROCESSED");
        assertThat(result.getMessage()).isEqualTo("Updated message");
    }

    @Test
    @DisplayName("Should delete feedback")
    void shouldDeleteFeedback() {
        // When
        repository.deleteById(savedFeedback.getId());
        entityManager.flush();

        // Then
        Optional<Feedback> result = repository.findById(savedFeedback.getId());
        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("Should find feedbacks with pagination")
    void shouldFindFeedbacksWithPagination() {
        // Given
        for (int i = 0; i < 5; i++) {
            Feedback feedback = Feedback.builder()
                    .userEmail("user" + i + "@example.com")
                    .message("Message " + i)
                    .category("general")
                    .rating(i % 5 + 1)
                    .urgent(i % 2 == 0)
                    .createdAt(LocalDateTime.now().minusDays(i))
                    .status("NEW")
                    .build();
            entityManager.persistAndFlush(feedback);
        }

        // When
        Page<Feedback> result = repository.findAll(PageRequest.of(0, 3, Sort.by("createdAt").descending()));

        // Then
        assertThat(result.getContent()).hasSize(3);
        assertThat(result.getTotalElements()).isEqualTo(6); // 1 from setUp + 5 new
        assertThat(result.getTotalPages()).isEqualTo(2);
    }

    @Test
    @DisplayName("Should find urgent feedbacks")
    void shouldFindUrgentFeedbacks() {
        // Given
        Feedback urgentFeedback = Feedback.builder()
                .userEmail("urgent@example.com")
                .message("Urgent message")
                .category("bug")
                .rating(1)
                .urgent(true)
                .createdAt(LocalDateTime.now())
                .status("NEW")
                .build();
        entityManager.persistAndFlush(urgentFeedback);

        // When
        List<Feedback> result = repository.findAll().stream()
                .filter(Feedback::getUrgent)
                .toList();

        // Then
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getUserEmail()).isEqualTo("urgent@example.com");
    }

    @Test
    @DisplayName("Should handle null values correctly")
    void shouldHandleNullValuesCorrectly() {
        // Given
        Feedback feedbackWithNulls = Feedback.builder()
                .userEmail("nulls@example.com")
                .message("Message with nulls")
                .category(null)
                .rating(null)
                .urgent(null)
                .createdAt(LocalDateTime.now())
                .status("NEW")
                .build();

        // When
        Feedback result = repository.save(feedbackWithNulls);

        // Then
        assertThat(result.getId()).isNotNull();
        assertThat(result.getCategory()).isNull();
        assertThat(result.getRating()).isNull();
        assertThat(result.getUrgent()).isNull();
    }
}