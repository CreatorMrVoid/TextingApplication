package com.lenora.staj.websocket.rest.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record TopicCreateRequest(
        @NotBlank(message = "Topic name is required")
        @Size(min = 2, max = 120, message = "Topic name must be between 2 and 120 characters")
        String name,

        @NotBlank(message = "Topic description is required")
        @Size(min = 2, max = 500, message = "Topic description must be between 2 and 500 characters")
        String description
) {}
