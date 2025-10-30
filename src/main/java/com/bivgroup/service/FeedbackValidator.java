package com.bivgroup.service;

import com.bivgroup.exception.ValidationException;
import com.bivgroup.model.dto.FeedbackDto;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class FeedbackValidator {
    private final Validator validator;

    public void validate(FeedbackDto dto) {
        var violations = validator.validate(dto);
        if (!violations.isEmpty()) {
            var message = violations.stream()
                    .map(ConstraintViolation::getMessage)
                    .collect(Collectors.joining(", "));
            throw new ValidationException(message);
        }
    }
}
