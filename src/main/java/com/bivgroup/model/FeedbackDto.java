package com.bivgroup.model;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@NoArgsConstructor
public class FeedbackDto {
    private String userEmail;
    private String message;
    private String category;
    private Integer rating;
    private Boolean urgent;
}
