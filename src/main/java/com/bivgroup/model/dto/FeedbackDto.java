package com.bivgroup.model.dto;

import com.bivgroup.annotation.ValidRating;
import com.bivgroup.model.FeedbackConstants;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FeedbackDto {

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    private String userEmail;

    @NotBlank(message = "Message is required")
    @Size(max = FeedbackConstants.MAX_MESSAGE_LENGTH, message = "Message too long")
    private String message;

    private String category;

    @ValidRating
    private Integer rating;

    private Boolean urgent;
}
