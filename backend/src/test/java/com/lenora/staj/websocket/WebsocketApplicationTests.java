package com.lenora.staj.websocket;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.lenora.staj.websocket.rest.request.AuthRequest;
import com.lenora.staj.websocket.rest.request.MessageCreateRequest;
import com.lenora.staj.websocket.rest.request.TopicCreateRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.UUID;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class WebsocketApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private String registerAndGetToken(String username, String password) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new AuthRequest(username, password))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.token", not(emptyOrNullString())))
                .andExpect(jsonPath("$.username", is(username)))
                .andReturn();

        JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
        return json.get("token").asText();
    }

    @Test
    void unauthenticatedRequestsShouldReturn401() throws Exception {
        mockMvc.perform(get("/api/forum/topics"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status", is(401)));

        mockMvc.perform(get("/api/forum/topics")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer invalid.jwt.token"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status", is(401)));
    }

    @Test
    void openApiAndHealthEndpointsShouldBeAccessible() throws Exception {
        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("UP")));

        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.info.title", is("TextingApplication API")));
    }

    @Test
    void registerValidationAndDuplicateConflictShouldWork() throws Exception {
        // Invalid short username/password -> 400 with fieldErrors
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new AuthRequest("a", "123"))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.username", notNullValue()))
                .andExpect(jsonPath("$.fieldErrors.password", notNullValue()));

        // Valid register
        registerAndGetToken("alice_val", "secret123");

        // Duplicate username -> 409 Conflict
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new AuthRequest("alice_val", "secret123"))))
                .andExpect(status().isConflict());
    }

    @Test
    void fullTopicAndMessagingLifecycleWithOwnershipCheck() throws Exception {
        String ownerToken = registerAndGetToken("owner_user", "password123");
        String otherToken = registerAndGetToken("other_user", "password123");

        // Login works
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new AuthRequest("owner_user", "password123"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token", not(emptyOrNullString())));

        // Wrong password -> 401
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new AuthRequest("owner_user", "wrongpass"))))
                .andExpect(status().isUnauthorized());

        // Create topic
        MvcResult createTopicResult = mockMvc.perform(post("/api/forum/topics")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + ownerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new TopicCreateRequest("Spring Boot 3", "Modernization discussions"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.topicName", is("Spring Boot 3")))
                .andExpect(jsonPath("$.topicCreatorName", is("owner_user")))
                .andExpect(jsonPath("$.liked", is(true)))
                .andExpect(jsonPath("$.likesCount", is(1)))
                .andReturn();

        UUID topicId = UUID.fromString(
                objectMapper.readTree(createTopicResult.getResponse().getContentAsString()).get("id").asText()
        );

        // Search topic
        mockMvc.perform(get("/api/forum/topics")
                        .param("q", "Modernization")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + otherToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(greaterThanOrEqualTo(1))))
                .andExpect(jsonPath("$.content[0].topicName", is("Spring Boot 3")))
                .andExpect(jsonPath("$.content[0].liked", is(false)));

        // Other user likes topic
        mockMvc.perform(post("/api/forum/topics/{id}/like", topicId)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + otherToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.liked", is(true)))
                .andExpect(jsonPath("$.likesCount", is(2)));

        // Other user dislikes topic
        mockMvc.perform(post("/api/forum/topics/{id}/like", topicId)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + otherToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.liked", is(false)))
                .andExpect(jsonPath("$.likesCount", is(1)));

        // Send message
        mockMvc.perform(post("/api/forum/messages/{topicId}", topicId)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + otherToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new MessageCreateRequest("Hello real-time world!"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.writer", is("other_user")))
                .andExpect(jsonPath("$.text", is("Hello real-time world!")));

        // Fetch messages
        mockMvc.perform(get("/api/forum/messages/{topicId}", topicId)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + ownerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].text", is("Hello real-time world!")));

        // Profile check
        mockMvc.perform(get("/api/auth/me")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + ownerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username", is("owner_user")))
                .andExpect(jsonPath("$.createdTopicsCount", greaterThanOrEqualTo(1)));

        // Non-owner cannot delete topic -> 403 Forbidden
        mockMvc.perform(delete("/api/forum/topics/{id}", topicId)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + otherToken))
                .andExpect(status().isForbidden());

        // Owner deletes topic (cascade deletes messages & likes!) -> 204 No Content
        mockMvc.perform(delete("/api/forum/topics/{id}", topicId)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + ownerToken))
                .andExpect(status().isNoContent());

        // Verify deleted -> 404 Not Found
        mockMvc.perform(get("/api/forum/topics/{id}", topicId)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + ownerToken))
                .andExpect(status().isNotFound());
    }
}
