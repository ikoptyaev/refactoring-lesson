package com.bivgroup.service;

import com.bivgroup.model.Feedback;
import com.bivgroup.model.dto.FeedbackDto;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class FeedbackMapper {

    public Feedback toEntity(FeedbackDto dto) {
        return Feedback.builder()
                .userEmail(dto.getUserEmail())
                .message(dto.getMessage())
                .category(dto.getCategory()!=null?dto.getCategory():"general")
                .rating(dto.getRating())
                .urgent(Boolean.TRUE.equals(dto.getUrgent()))
                .build();
    }

    public FeedbackDto toDto(Feedback entity) {
        return FeedbackDto.builder()
                .userEmail(entity.getUserEmail())
                .message(entity.getMessage())
                .category(entity.getCategory())
                .rating(entity.getRating())
                .urgent(entity.getUrgent())
                .build();
    }

    public List<FeedbackDto> toDtoList(List<Feedback> entities) {
        return entities.stream().map(this::toDto).toList();
    }
}
