package com.analytics.eventproducer;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class EventControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private KafkaTemplate<String, UserEvent> kafkaTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void testValidEvent() throws Exception {
        UserEvent validEvent = new UserEvent(
            "user123",
            "page_view",
            "/home",
            LocalDateTime.now().minusMinutes(5)
        );

        mockMvc.perform(post("/api/event")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(validEvent)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("success"))
                .andExpect(jsonPath("$.message").value("Event received and queued for processing"));

        verify(kafkaTemplate, times(1)).send(eq("user-events"), eq("user123"), any(UserEvent.class));
    }

    @Test
void testInvalidEventType() throws Exception {
    UserEvent invalidEvent = new UserEvent(
        "user123",
        "invalid_type",
        "/home",
        LocalDateTime.now()
    );

    mockMvc.perform(post("/api/event")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(invalidEvent)))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.status").value("error"))
            .andExpect(jsonPath("$.message").value("Validation failed: eventType must be one of: page_view, click, form_submit, custom"));

    verify(kafkaTemplate, times(0)).send(any(), any(), any());
}

    @Test
    void testMissingUserId() throws Exception {
        UserEvent invalidEvent = new UserEvent(
            "",
            "page_view",
            "/home",
            LocalDateTime.now()
        );

        mockMvc.perform(post("/api/event")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidEvent)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testFutureTimestamp() throws Exception {
        UserEvent invalidEvent = new UserEvent(
            "user123",
            "page_view",
            "/home",
            LocalDateTime.now().plusHours(1)
        );

        mockMvc.perform(post("/api/event")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidEvent)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testInvalidJson() throws Exception {
        String invalidJson = "{ invalid json }";

        mockMvc.perform(post("/api/event")
                .contentType(MediaType.APPLICATION_JSON)
                .content(invalidJson))
                .andExpect(status().isBadRequest());
    }
}