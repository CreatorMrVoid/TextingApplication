package com.lenora.staj.websocket.rest.controller;

import com.lenora.staj.websocket.persistence.service.TopicService;
import com.lenora.staj.websocket.rest.request.TopicCreateRequest;
import com.lenora.staj.websocket.rest.response.PageResponse;
import com.lenora.staj.websocket.rest.response.TopicResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/forum/topics")
@RequiredArgsConstructor
@Tag(name = "Topics", description = "Manage discussion topics, likes, and search")
public class TopicController {

    private final TopicService topicService;

    @GetMapping
    @Operation(summary = "List all topics with optional search and pagination")
    public ResponseEntity<PageResponse<TopicResponse>> getAllTopics(
            @RequestParam(required = false) String q,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size,
            Authentication authentication
    ) {
        return ResponseEntity.ok(topicService.listTopics(q, page, size, authentication.getName()));
    }

    @GetMapping("/{topicId}")
    @Operation(summary = "Get topic details by ID")
    public ResponseEntity<TopicResponse> getTopic(
            @PathVariable UUID topicId,
            Authentication authentication
    ) {
        return ResponseEntity.ok(topicService.getTopic(topicId, authentication.getName()));
    }

    @GetMapping("/created")
    @Operation(summary = "List topics created by the authenticated user")
    public ResponseEntity<PageResponse<TopicResponse>> getCreatedTopics(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size,
            Authentication authentication
    ) {
        return ResponseEntity.ok(topicService.listCreatedTopics(authentication.getName(), page, size));
    }

    @GetMapping("/liked")
    @Operation(summary = "List topics liked by the authenticated user")
    public ResponseEntity<PageResponse<TopicResponse>> getLikedTopics(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size,
            Authentication authentication
    ) {
        return ResponseEntity.ok(topicService.listLikedTopics(authentication.getName(), page, size));
    }

    @PostMapping
    @Operation(summary = "Create a new topic")
    public ResponseEntity<TopicResponse> createTopic(
            @Valid @RequestBody TopicCreateRequest request,
            Authentication authentication
    ) {
        TopicResponse created = topicService.createTopic(request.name(), request.description(), authentication.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @DeleteMapping("/{topicId}")
    @Operation(summary = "Delete a topic owned by the authenticated user")
    public ResponseEntity<Void> deleteTopic(
            @PathVariable UUID topicId,
            Authentication authentication
    ) {
        topicService.deleteTopic(topicId, authentication.getName());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{topicId}/like")
    @Operation(summary = "Toggle like/unlike on a topic")
    public ResponseEntity<TopicResponse> toggleLike(
            @PathVariable UUID topicId,
            Authentication authentication
    ) {
        return ResponseEntity.ok(topicService.toggleLike(topicId, authentication.getName()));
    }
}
