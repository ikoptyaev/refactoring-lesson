package com.bivgroup.mapper;

import com.bivgroup.dto.FeedbackDto;
import com.bivgroup.model.Feedback;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface FeedbackMapper {

    Feedback toFeedback(FeedbackDto feedbackDto);
    FeedbackDto toFeedbackDto(Feedback feedback);
}
