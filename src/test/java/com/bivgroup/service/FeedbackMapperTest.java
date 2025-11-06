package com.bivgroup.service;

import com.bivgroup.model.Feedback;
import com.bivgroup.model.dto.FeedbackDto;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(MockitoExtension.class)
@DisplayName("Feedback Mapper Tests")
class FeedbackMapperTest {

    private FeedbackMapper mapper = new FeedbackMapper();

    @Test
    @DisplayName("Should map DTO to Entity")
    void shouldMapDtoToEntity() {
        // Given
        FeedbackDto dto = FeedbackDto.builder()
                .userEmail("test@example.com")
                .message("Test message")
                .category("bug")
                .rating(4)
                .urgent(true)
                .build();

        // When
        Feedback entity = mapper.toEntity(dto);

        // Then
        assertThat(entity.getUserEmail()).isEqualTo(dto.getUserEmail());
        assertThat(entity.getMessage()).isEqualTo(dto.getMessage());
        assertThat(entity.getCategory()).isEqualTo(dto.getCategory());
        assertThat(entity.getRating()).isEqualTo(dto.getRating());
        assertThat(entity.getUrgent()).isEqualTo(dto.getUrgent());
        assertThat(entity.getStatus()).isEqualTo("NEW");
        assertThat(entity.getCreatedAt()).isNotNull();
    }

    @Test
    @DisplayName("Should use default values when DTO fields are null")
    void shouldUseDefaultValuesForNullFields() {
        // Given
        FeedbackDto dto = FeedbackDto.builder()
                .userEmail("test@example.com")
                .message("Test message")
                .build(); // category, rating, urgent are null

        // When
        Feedback entity = mapper.toEntity(dto);

        // Then
        assertThat(entity.getCategory()).isEqualTo("general");
        assertThat(entity.getUrgent()).isEqualTo(false);
        assertThat(entity.getRating()).isNull();
    }

    @Test
    @DisplayName("Should map Entity to DTO")
    void shouldMapEntityToDto() {
        // Given
        Feedback entity = Feedback.builder()
                .id(1L)
                .userEmail("test@example.com")
                .message("Test message")
                .category("bug")
                .rating(4)
                .urgent(true)
                .createdAt(LocalDateTime.now())
                .status("NEW")
                .build();

        // When
        FeedbackDto dto = mapper.toDto(entity);

        // Then
        assertThat(dto.getUserEmail()).isEqualTo(entity.getUserEmail());
        assertThat(dto.getMessage()).isEqualTo(entity.getMessage());
        assertThat(dto.getCategory()).isEqualTo(entity.getCategory());
        assertThat(dto.getRating()).isEqualTo(entity.getRating());
        assertThat(dto.getUrgent()).isEqualTo(entity.getUrgent());
    }

    @Test
    @DisplayName("Should map entity list to DTO list")
    void shouldMapEntityListToDtoList() {
        // Given
        List<Feedback> entities = List.of(
                Feedback.builder().userEmail("test1@example.com").message("Message 1").build(),
                Feedback.builder().userEmail("test2@example.com").message("Message 2").build()
        );

        // When
        List<FeedbackDto> dtos = mapper.toDtoList(entities);

        // Then
        assertThat(dtos).hasSize(2);
        assertThat(dtos.get(0).getUserEmail()).isEqualTo("test1@example.com");
        assertThat(dtos.get(1).getUserEmail()).isEqualTo("test2@example.com");
    }
}
