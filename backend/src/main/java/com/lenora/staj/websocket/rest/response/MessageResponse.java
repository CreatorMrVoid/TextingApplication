package com.lenora.staj.websocket.rest.response;

import com.lenora.staj.websocket.persistence.model.Message;

import java.time.Instant;
import java.util.UUID;

public record MessageResponse(
        UUID id,
        UUID topicId,
        String text,
        String writer,
        Instant createdAt
) {
    public static MessageResponse from(Message message) {
        return new MessageResponse(
                message.getId(),
                message.getTopic().getId(),
                message.getText(),
                message.getWriter(),
                message.getCreatedAt()
        );
    }
}
