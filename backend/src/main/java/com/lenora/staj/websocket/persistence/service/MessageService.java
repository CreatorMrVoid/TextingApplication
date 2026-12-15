package com.lenora.staj.websocket.persistence.service;

import com.lenora.staj.websocket.persistence.model.Message;
import com.lenora.staj.websocket.persistence.model.Topic;
import com.lenora.staj.websocket.persistence.repository.MessageRepository;
import com.lenora.staj.websocket.rest.response.MessageResponse;
import com.lenora.staj.websocket.rest.response.PageResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class MessageService {

    private final MessageRepository messageRepository;
    private final TopicService topicService;
    private final UserService userService;

    @Transactional(readOnly = true)
    public PageResponse<MessageResponse> getMessagesForTopic(UUID topicId, int page, int size) {
        topicService.findEntityOrThrow(topicId);
        Pageable pageable = PageRequest.of(
                Math.max(page, 0),
                Math.min(Math.max(size, 1), 200)
        );
        Page<Message> messages = messageRepository.findByTopicIdOrderByCreatedAtAsc(topicId, pageable);
        return PageResponse.from(messages.map(MessageResponse::from));
    }

    @Transactional
    public MessageResponse saveMessage(UUID topicId, String text, String username) {
        userService.getUserOrThrow(username);
        Topic topic = topicService.findEntityOrThrow(topicId);

        Message message = new Message();
        message.setText(text.trim());
        message.setWriter(username);
        message.setTopic(topic);

        Message saved = messageRepository.save(message);
        return MessageResponse.from(saved);
    }
}
