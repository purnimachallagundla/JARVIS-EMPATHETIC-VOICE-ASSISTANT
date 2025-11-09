package com.voiceassistant.model;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Request model for incoming messages from the frontend.
 */
public class MessageRequest {
    @JsonProperty("text")
    private String text;
    
    @JsonProperty("sessionId")
    private String sessionId;
    
    public MessageRequest() {
    }
    
    public MessageRequest(String text, String sessionId) {
        this.text = text;
        this.sessionId = sessionId;
    }
    
    public String getText() {
        return text;
    }
    
    public void setText(String text) {
        this.text = text;
    }
    
    public String getSessionId() {
        return sessionId;
    }
    
    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
    }
}

