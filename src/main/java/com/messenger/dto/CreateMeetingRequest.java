package com.messenger.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CreateMeetingRequest {
    @NotBlank(message = "Title is required")
    private String title;
}

