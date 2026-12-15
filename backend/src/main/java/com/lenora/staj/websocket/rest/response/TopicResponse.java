package com.lenora.staj.websocket.rest.response;

import java.time.Instant;
import java.util.UUID;

public record TopicResponse(
        UUID id,
        String topicName,
        String topicDescription,
        String topicCreatorName,
        int likesCount,
        boolean liked,
        long messageCount,
        Instant createdAt
) {}
