package com.bivgroup.service;

import com.bivgroup.dto.FeedbackDto;
import org.springframework.stereotype.Component;

@Component
public class FeedbackValidator {

    public void validate(FeedbackDto feedbackDto) {
        if (!feedbackDto.getUserEmail().contains("@")) {
            throw new IllegalArgumentException("Invalid email format");
        }

        if (feedbackDto.getMessage().length() > 1000) {
            throw new IllegalArgumentException("Message too long");
        }
    }
}
