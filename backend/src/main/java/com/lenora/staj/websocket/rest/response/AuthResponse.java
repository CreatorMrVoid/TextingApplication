package com.lenora.staj.websocket.rest.response;

public record AuthResponse(
        String token,
        String username,
        long expiresInMs
) {}
