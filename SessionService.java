package com.voiceassistant.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Service for managing user sessions and conversation history.
 * 
 * Sessions are stored in memory and will be cleared when the server restarts.
 * For production, consider using a persistent storage solution.
 */
@Service
public class SessionService {
    
    @Value("${app.session.timeout-minutes:30}")
    private int sessionTimeoutMinutes;
    
    @Value("${app.max-sessions:1000}")
    private int maxSessions;
    
    /**
     * In-memory storage for sessions.
     * Key: sessionId, Value: List of conversation messages (user message, assistant reply pairs)
     */
    private final Map<String, SessionData> sessions = new ConcurrentHashMap<>();
    
    /**
     * Creates or retrieves a session.
     * 
     * @param sessionId The session identifier
     * @return The session ID (creates new one if null or invalid)
     */
    public String getOrCreateSession(String sessionId) {
        if (sessionId == null || sessionId.trim().isEmpty()) {
            sessionId = generateSessionId();
        }
        
        // Clean up old sessions periodically
        cleanupExpiredSessions();
        
        // Check if session exists and is valid
        SessionData session = sessions.get(sessionId);
        if (session == null || isExpired(session)) {
            if (sessions.size() >= maxSessions) {
                // Remove oldest session
                removeOldestSession();
            }
            sessions.put(sessionId, new SessionData(sessionId));
        } else {
            session.setLastAccess(LocalDateTime.now());
        }
        
        return sessionId;
    }
    
    /**
     * Adds a message to the session history.
     * 
     * @param sessionId The session identifier
     * @param userMessage The user's message
     * @param assistantReply The assistant's reply
     */
    public void addMessage(String sessionId, String userMessage, String assistantReply) {
        SessionData session = sessions.get(sessionId);
        if (session != null) {
            session.addMessage(userMessage, assistantReply);
            session.setLastAccess(LocalDateTime.now());
        }
    }
    
    /**
     * Gets the conversation history for a session.
     * 
     * @param sessionId The session identifier
     * @return List of message pairs (user message, assistant reply)
     */
    public List<MessagePair> getHistory(String sessionId) {
        SessionData session = sessions.get(sessionId);
        if (session != null && !isExpired(session)) {
            return new ArrayList<>(session.getMessages());
        }
        return new ArrayList<>();
    }
    
    /**
     * Gets the last N messages from a session.
     * 
     * @param sessionId The session identifier
     * @param count The number of recent messages to retrieve
     * @return List of recent message pairs
     */
    public List<MessagePair> getRecentMessages(String sessionId, int count) {
        List<MessagePair> history = getHistory(sessionId);
        if (history.size() <= count) {
            return history;
        }
        return history.subList(history.size() - count, history.size());
    }
    
    private String generateSessionId() {
        return UUID.randomUUID().toString();
    }
    
    private boolean isExpired(SessionData session) {
        return session.getLastAccess()
                .plusMinutes(sessionTimeoutMinutes)
                .isBefore(LocalDateTime.now());
    }
    
    private void cleanupExpiredSessions() {
        // Clean up every 100th access (simple optimization)
        if (sessions.size() > 0 && sessions.size() % 100 == 0) {
            sessions.entrySet().removeIf(entry -> isExpired(entry.getValue()));
        }
    }
    
    private void removeOldestSession() {
        sessions.entrySet().stream()
                .min(Comparator.comparing(entry -> entry.getValue().getLastAccess()))
                .ifPresent(entry -> sessions.remove(entry.getKey()));
    }
    
    /**
     * Inner class to store session data.
     */
    private static class SessionData {
        private final String sessionId;
        private final List<MessagePair> messages;
        private LocalDateTime lastAccess;
        
        public SessionData(String sessionId) {
            this.sessionId = sessionId;
            this.messages = new ArrayList<>();
            this.lastAccess = LocalDateTime.now();
        }
        
        public void addMessage(String userMessage, String assistantReply) {
            messages.add(new MessagePair(userMessage, assistantReply));
        }
        
        public String getSessionId() {
            return sessionId;
        }
        
        public List<MessagePair> getMessages() {
            return messages;
        }
        
        public LocalDateTime getLastAccess() {
            return lastAccess;
        }
        
        public void setLastAccess(LocalDateTime lastAccess) {
            this.lastAccess = lastAccess;
        }
    }
    
    /**
     * Represents a pair of user message and assistant reply.
     */
    public static class MessagePair {
        private final String userMessage;
        private final String assistantReply;
        
        public MessagePair(String userMessage, String assistantReply) {
            this.userMessage = userMessage;
            this.assistantReply = assistantReply;
        }
        
        public String getUserMessage() {
            return userMessage;
        }
        
        public String getAssistantReply() {
            return assistantReply;
        }
    }
}

