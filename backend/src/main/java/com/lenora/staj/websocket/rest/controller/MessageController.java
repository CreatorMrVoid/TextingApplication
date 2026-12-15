package com.lenora.staj.websocket.rest.controller;

import com.lenora.staj.websocket.persistence.service.MessageService;
import com.lenora.staj.websocket.rest.request.MessageCreateRequest;
import com.lenora.staj.websocket.rest.response.MessageResponse;
import com.lenora.staj.websocket.rest.response.PageResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/api/forum/messages")
@RequiredArgsConstructor
@Tag(name = "Messages", description = "Topic message history and real-time publishing")
public class MessageController {

    private final MessageService messageService;
    private final SimpMessagingTemplate messagingTemplate;

    @GetMapping("/{topicId}")
    @Operation(summary = "Get paginated message history for a topic")
    public ResponseEntity<PageResponse<MessageResponse>> getMessagesForTopic(
            @PathVariable UUID topicId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "100") int size
    ) {
        return ResponseEntity.ok(messageService.getMessagesForTopic(topicId, page, size));
    }

    @PostMapping("/{topicId}")
    @Operation(summary = "Send a message to a topic and broadcast via WebSocket")
    public ResponseEntity<MessageResponse> sendMessage(
            @PathVariable UUID topicId,
            @Valid @RequestBody MessageCreateRequest request,
            Authentication authentication
    ) {
        MessageResponse saved = messageService.saveMessage(topicId, request.text(), authentication.getName());
        log.debug("Broadcasting message {} to /api/ws/messages/{}", saved.id(), topicId);
        messagingTemplate.convertAndSend("/api/ws/messages/" + topicId, saved);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }
}
