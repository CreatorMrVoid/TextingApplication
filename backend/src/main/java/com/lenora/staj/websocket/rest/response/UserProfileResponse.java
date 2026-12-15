package com.lenora.staj.websocket.rest.response;

import java.time.Instant;
import java.util.UUID;

public record UserProfileResponse(
        UUID id,
        String username,
        Instant createdAt,
        long createdTopicsCount,
        long likedTopicsCount
) {}
