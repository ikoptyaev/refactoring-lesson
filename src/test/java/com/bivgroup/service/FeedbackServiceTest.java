package com.bivgroup.service;

import com.bivgroup.exception.FeedbackNotFoundException;
import com.bivgroup.model.Feedback;
import com.bivgroup.model.dto.FeedbackDto;
import com.bivgroup.repository.FeedbackRepository;
import org.junit.jupiter.api.BeforeEach;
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

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("Feedback Service Tests")
class FeedbackServiceTest {

    @Mock
    private FeedbackRepository repository;

    @Mock
    private FeedbackMapper mapper;

    @Mock
    private EmailNotifier notifier;

    @Mock
    private FeedbackValidator validator;

    @InjectMocks
    private FeedbackService service;

    private FeedbackDto validDto;
    private Feedback entity;
    private Feedback savedEntity;

    @BeforeEach
    void setUp() {
        validDto = FeedbackDto.builder()
                .userEmail("test@example.com")
                .message("Great service!")
                .category("general")
                .rating(5)
                .urgent(false)
                .build();

        entity = Feedback.builder()
                .id(1L)
                .userEmail("test@example.com")
                .message("Great service!")
                .category("general")
                .rating(5)
                .urgent(false)
                .createdAt(LocalDateTime.now())
                .status("NEW")
                .build();

        savedEntity = Feedback.builder()
                .id(1L)
                .userEmail("test@example.com")
                .message("Great service!")
                .category("general")
                .rating(5)
                .urgent(false)
                .createdAt(LocalDateTime.now())
                .status("NEW")
                .build();
    }

    @Test
    @DisplayName("Should create feedback successfully")
    void shouldCreateFeedback() {
        // Given
        when(mapper.toEntity(validDto)).thenReturn(entity);
        when(repository.save(entity)).thenReturn(savedEntity);
        doNothing().when(notifier).notify(savedEntity);

        // When
        Long result = service.create(validDto);

        // Then
        assertThat(result).isEqualTo(1L);
        verify(mapper).toEntity(validDto);
        verify(repository).save(entity);
        verify(notifier).notify(savedEntity);
        verify(validator).validate(validDto);
    }

    @Test
    @DisplayName("Should find feedback by ID")
    void shouldFindFeedbackById() {
        // Given
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        when(mapper.toDto(entity)).thenReturn(validDto);

        // When
        FeedbackDto result = service.findById(1L);

        // Then
        assertThat(result).isEqualTo(validDto);
        verify(repository).findById(1L);
        verify(mapper).toDto(entity);
    }

    @Test
    @DisplayName("Should throw exception when feedback not found")
    void shouldThrowWhenFeedbackNotFound() {
        // Given
        when(repository.findById(999L)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> service.findById(999L))
                .isInstanceOf(FeedbackNotFoundException.class)
                .hasMessage("Feedback not found: 999");
    }

    @Test
    @DisplayName("Should find all feedbacks")
    void shouldFindAllFeedbacks() {
        // Given
        List<Feedback> entities = List.of(entity);
        when(repository.findAll()).thenReturn(entities);
        when(mapper.toDtoList(entities)).thenReturn(List.of(validDto));

        // When
        List<FeedbackDto> result = service.findAll();

        // Then
        assertThat(result).hasSize(1).contains(validDto);
        verify(repository).findAll();
        verify(mapper).toDtoList(entities);
    }

    @Test
    @DisplayName("Should update feedback status")
    void shouldUpdateFeedbackStatus() {
        // Given
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        when(repository.save(entity)).thenReturn(entity);

        // When
        service.updateStatus(1L, "PROCESSED");

        // Then
        assertThat(entity.getStatus()).isEqualTo("PROCESSED");
        verify(repository).findById(1L);
        verify(repository).save(entity);
    }

    @Test
    @DisplayName("Should return paginated feedbacks")
    void shouldReturnPaginatedFeedbacks() {
        // Given
        Pageable pageable = PageRequest.of(0, 10);
        Page<Feedback> entityPage = new PageImpl<>(List.of(entity));
        when(repository.findAll(pageable)).thenReturn(entityPage);
        when(mapper.toDto(entity)).thenReturn(validDto);

        // When
        Page<FeedbackDto> result = service.findPage(pageable);

        // Then
        assertThat(result.getContent()).hasSize(1).contains(validDto);
        verify(repository).findAll(pageable);
    }
}
