package com.lenora.staj.websocket.persistence.service;

import com.lenora.staj.websocket.persistence.model.User;
import com.lenora.staj.websocket.persistence.repository.TopicRepository;
import com.lenora.staj.websocket.persistence.repository.UserRepository;
import com.lenora.staj.websocket.rest.exception.ConflictException;
import com.lenora.staj.websocket.rest.exception.NotFoundException;
import com.lenora.staj.websocket.rest.exception.UnauthorizedException;
import com.lenora.staj.websocket.rest.response.UserProfileResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final TopicRepository topicRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public User registerUser(String username, String rawPassword) {
        String normalized = username.trim();
        if (userRepository.existsByUsernameIgnoreCase(normalized)) {
            throw new ConflictException("Username is already taken");
        }
        User user = new User();
        user.setUsername(normalized);
        user.setPassword(passwordEncoder.encode(rawPassword));
        return userRepository.save(user);
    }

    @Transactional(readOnly = true)
    public User authenticateUser(String username, String rawPassword) {
        User user = userRepository.findByUsername(username.trim())
                .orElseThrow(() -> new UnauthorizedException("Invalid username or password"));

        if (!passwordEncoder.matches(rawPassword, user.getPassword())) {
            throw new UnauthorizedException("Invalid username or password");
        }
        return user;
    }

    @Transactional(readOnly = true)
    public User getUserOrThrow(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new NotFoundException("User not found"));
    }

    @Transactional(readOnly = true)
    public UserProfileResponse getProfile(String username) {
        User user = getUserOrThrow(username);
        long createdCount = topicRepository.countByCreatorUsername(username);
        long likedCount = topicRepository.countLikedByUsername(username);
        return new UserProfileResponse(
                user.getId(),
                user.getUsername(),
                user.getCreatedAt(),
                createdCount,
                likedCount
        );
    }
}
