package com.bivgroup.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
@AllArgsConstructor
public class FieldError {
    String field;
    Object rejectedValue;
    String message;
}