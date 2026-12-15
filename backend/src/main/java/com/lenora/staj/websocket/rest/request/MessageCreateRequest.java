package com.lenora.staj.websocket.rest.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record MessageCreateRequest(
        @NotBlank(message = "Message text cannot be blank")
        @Size(max = 2000, message = "Message text must be at most 2000 characters")
        String text
) {}
