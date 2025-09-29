package com.analytics.eventproducer;

import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class UserEventTest {

    @Test
    void testValidUserEvent() {
        UserEvent event = new UserEvent(
            "user123",
            "page_view",
            "/home",
            LocalDateTime.now().minusMinutes(5)
        );
        
        assertTrue(event.isValid());
        assertEquals(0, event.validate().size());
    }

    @Test
    void testNullUserId() {
        UserEvent event = new UserEvent(
            null,
            "page_view", 
            "/home",
            LocalDateTime.now()
        );
        
        assertFalse(event.isValid());
        List<String> errors = event.validate();
        assertTrue(errors.contains("userId is required"));
    }

    @Test
    void testBlankUserId() {
        UserEvent event = new UserEvent(
            "   ",
            "page_view",
            "/home", 
            LocalDateTime.now()
        );
        
        assertFalse(event.isValid());
        List<String> errors = event.validate();
        assertTrue(errors.contains("userId is required"));
    }

    @Test
    void testUserIdTooLong() {
        String longUserId = "a".repeat(101);
        UserEvent event = new UserEvent(
            longUserId,
            "page_view",
            "/home",
            LocalDateTime.now()
        );
        
        assertFalse(event.isValid());
        List<String> errors = event.validate();
        assertTrue(errors.contains("userId must not exceed 100 characters"));
    }

    @Test
    void testInvalidEventType() {
        UserEvent event = new UserEvent(
            "user123",
            "invalid_event_type",
            "/home",
            LocalDateTime.now()
        );
        
        assertFalse(event.isValid());
        List<String> errors = event.validate();
        assertTrue(errors.contains("eventType must be one of: page_view, click, form_submit, custom"));
    }

    @Test
    void testValidEventTypes() {
        String[] validTypes = {"page_view", "click", "form_submit", "custom"};
        
        for (String eventType : validTypes) {
            UserEvent event = new UserEvent(
                "user123",
                eventType,
                "/home",
                LocalDateTime.now()
            );
            
            assertTrue(event.isValid(), "Should be valid for eventType: " + eventType);
        }
    }

    @Test
    void testNullPageUrl() {
        UserEvent event = new UserEvent(
            "user123",
            "page_view",
            null,
            LocalDateTime.now()
        );
        
        assertFalse(event.isValid());
        List<String> errors = event.validate();
        assertTrue(errors.contains("pageUrl is required"));
    }

    @Test
    void testInvalidPageUrlFormat() {
        UserEvent event = new UserEvent(
            "user123",
            "page_view", 
            "invalid-url-without-slash",
            LocalDateTime.now()
        );
        
        assertFalse(event.isValid());
        List<String> errors = event.validate();
        assertTrue(errors.contains("pageUrl must be a valid path starting with /"));
    }

    @Test
    void testPageUrlTooLong() {
        String longUrl = "/" + "a".repeat(500);
        UserEvent event = new UserEvent(
            "user123",
            "page_view",
            longUrl,
            LocalDateTime.now()
        );
        
        assertFalse(event.isValid());
        List<String> errors = event.validate();
        assertTrue(errors.contains("pageUrl must not exceed 500 characters"));
    }

    @Test
    void testNullTimestamp() {
        UserEvent event = new UserEvent(
            "user123",
            "page_view",
            "/home",
            null
        );
        
        assertFalse(event.isValid());
        List<String> errors = event.validate();
        assertTrue(errors.contains("timestamp is required"));
    }

    @Test
    void testFutureTimestamp() {
        UserEvent event = new UserEvent(
            "user123",
            "page_view",
            "/home", 
            LocalDateTime.now().plusHours(1)
        );
        
        assertFalse(event.isValid());
        List<String> errors = event.validate();
        assertTrue(errors.contains("timestamp cannot be in the future"));
    }

    @Test
    void testSanitization() {
        UserEvent event = new UserEvent();
        event.setUserId("  user123\r\n\t");
        event.setEventType("  PAGE_VIEW  ");
        event.setPageUrl("home");
        event.setTimestamp(LocalDateTime.now());
        
        event.sanitize();
        
        assertEquals("user123", event.getUserId());
        assertEquals("page_view", event.getEventType());
        assertEquals("/home", event.getPageUrl());
    }

    @Test
    void testMultipleValidationErrors() {
        UserEvent event = new UserEvent(
            "",
            "invalid_type",
            "invalid-url",
            LocalDateTime.now().plusYears(1)
        );
        
        List<String> errors = event.validate();
        assertEquals(4, errors.size());
        assertTrue(errors.contains("userId is required"));
        assertTrue(errors.contains("eventType must be one of: page_view, click, form_submit, custom"));
        assertTrue(errors.contains("pageUrl must be a valid path starting with /"));
        assertTrue(errors.contains("timestamp cannot be in the future"));
    }
}