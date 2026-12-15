package com.lenora.staj.websocket.persistence.service;

import com.lenora.staj.websocket.persistence.model.Topic;
import com.lenora.staj.websocket.persistence.model.User;
import com.lenora.staj.websocket.persistence.repository.MessageRepository;
import com.lenora.staj.websocket.persistence.repository.TopicRepository;
import com.lenora.staj.websocket.rest.exception.ForbiddenException;
import com.lenora.staj.websocket.rest.exception.NotFoundException;
import com.lenora.staj.websocket.rest.response.PageResponse;
import com.lenora.staj.websocket.rest.response.TopicResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TopicService {

    private final TopicRepository topicRepository;
    private final MessageRepository messageRepository;
    private final UserService userService;

    @Transactional(readOnly = true)
    public PageResponse<TopicResponse> listTopics(String query, int page, int size, String currentUsername) {
        Pageable pageable = PageRequest.of(
                Math.max(page, 0),
                Math.min(Math.max(size, 1), 50),
                Sort.by(Sort.Direction.DESC, "createdAt")
        );
        Page<Topic> topicPage = StringUtils.hasText(query)
                ? topicRepository.searchByNameOrDescription(query.trim(), pageable)
                : topicRepository.findAll(pageable);

        return PageResponse.from(topicPage.map(t -> toTopicResponse(t, currentUsername)));
    }

    @Transactional(readOnly = true)
    public PageResponse<TopicResponse> listCreatedTopics(String username, int page, int size) {
        Pageable pageable = PageRequest.of(
                Math.max(page, 0),
                Math.min(Math.max(size, 1), 50),
                Sort.by(Sort.Direction.DESC, "createdAt")
        );
        Page<Topic> topicPage = topicRepository.findByCreatorUsername(username, pageable);
        return PageResponse.from(topicPage.map(t -> toTopicResponse(t, username)));
    }

    @Transactional(readOnly = true)
    public PageResponse<TopicResponse> listLikedTopics(String username, int page, int size) {
        Pageable pageable = PageRequest.of(
                Math.max(page, 0),
                Math.min(Math.max(size, 1), 50),
                Sort.by(Sort.Direction.DESC, "createdAt")
        );
        Page<Topic> topicPage = topicRepository.findLikedByUsername(username, pageable);
        return PageResponse.from(topicPage.map(t -> toTopicResponse(t, username)));
    }

    @Transactional(readOnly = true)
    public TopicResponse getTopic(UUID topicId, String currentUsername) {
        Topic topic = findEntityOrThrow(topicId);
        return toTopicResponse(topic, currentUsername);
    }

    @Transactional
    public TopicResponse createTopic(String name, String description, String username) {
        User creator = userService.getUserOrThrow(username);
        Topic topic = new Topic();
        topic.setName(name.trim());
        topic.setDescription(description.trim());
        topic.setCreator(creator);
        topic.getMembers().add(creator);
        Topic saved = topicRepository.save(topic);
        return toTopicResponse(saved, username);
    }

    @Transactional
    public void deleteTopic(UUID topicId, String username) {
        Topic topic = findEntityOrThrow(topicId);
        if (!topic.getCreator().getUsername().equals(username)) {
            throw new ForbiddenException("Only the topic creator can delete this topic");
        }
        topicRepository.delete(topic);
    }

    @Transactional
    public TopicResponse toggleLike(UUID topicId, String username) {
        Topic topic = findEntityOrThrow(topicId);
        User user = userService.getUserOrThrow(username);

        boolean alreadyLiked = topic.getMembers().stream()
                .anyMatch(member -> member.getId().equals(user.getId()));

        if (alreadyLiked) {
            topic.getMembers().removeIf(member -> member.getId().equals(user.getId()));
        } else {
            topic.getMembers().add(user);
        }

        Topic saved = topicRepository.save(topic);
        return toTopicResponse(saved, username);
    }

    @Transactional(readOnly = true)
    public Topic findEntityOrThrow(UUID topicId) {
        return topicRepository.findById(topicId)
                .orElseThrow(() -> new NotFoundException("Topic not found: " + topicId));
    }

    private TopicResponse toTopicResponse(Topic topic, String currentUsername) {
        boolean liked = topic.getMembers().stream()
                .anyMatch(member -> member.getUsername().equals(currentUsername));
        long messageCount = messageRepository.countByTopicId(topic.getId());
        return new TopicResponse(
                topic.getId(),
                topic.getName(),
                topic.getDescription(),
                topic.getCreator().getUsername(),
                topic.getMembers().size(),
                liked,
                messageCount,
                topic.getCreatedAt()
        );
    }
}
