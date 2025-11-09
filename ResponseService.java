package com.voiceassistant.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.voiceassistant.model.MessageResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * Service for generating empathetic responses.
 * 
 * If OPENAI_API_KEY is set, this service will attempt to use OpenAI Chat Completions.
 * Otherwise, it falls back to built-in templated empathetic responses.
 * 
 * IMPORTANT: To enable OpenAI integration:
 * 1. Set the OPENAI_API_KEY environment variable: export OPENAI_API_KEY=sk-...
 * 2. The API key will be read from application.properties (which reads from env var)
 * 3. If the key is not set or API call fails, the service automatically falls back to templated responses
 */
@Service
public class ResponseService {
    
    @Value("${openai.api.key:}")
    private String openaiApiKey;
    
    @Value("${openai.api.url:https://api.openai.com/v1/chat/completions}")
    private String openaiApiUrl;
    
    @Value("${openai.api.model:gpt-3.5-turbo}")
    private String openaiModel;
    
    @Value("${openai.api.max-tokens:150}")
    private int maxTokens;
    
    @Value("${openai.api.temperature:0.7}")
    private double temperature;
    
    @Value("${app.max-reply-length:500}")
    private int maxReplyLength;
    
    private final WebClient webClient;
    private final Random random = new Random();
    private final ObjectMapper objectMapper = new ObjectMapper();
    
    /**
     * System prompt for OpenAI to ensure empathetic, supportive responses.
     */
    private static final String SYSTEM_PROMPT = "You are a compassionate, empathetic voice assistant. " +
            "Your role is to provide emotional support and active listening. " +
            "You should respond with warmth, understanding, and validation. " +
            "Keep responses brief (under 150 words), conversational, and supportive. " +
            "Do NOT provide medical advice, diagnosis, or treatment recommendations. " +
            "If someone expresses serious distress, acknowledge their feelings and encourage them to seek professional help. " +
            "Use reflective listening techniques and show genuine care.";
    
    public ResponseService() {
        this.webClient = WebClient.builder().build();
    }
    
    /**
     * Generates a response to the user's message.
     * 
     * @param userMessage The user's message text
     * @return MessageResponse with the generated reply
     */
    public MessageResponse generateResponse(String userMessage) {
        // Try OpenAI if API key is configured
        if (openaiApiKey != null && !openaiApiKey.trim().isEmpty()) {
            try {
                String openaiResponse = callOpenAI(userMessage);
                if (openaiResponse != null && !openaiResponse.trim().isEmpty()) {
                    String truncated = truncateResponse(openaiResponse);
                    return new MessageResponse(truncated, true);
                }
            } catch (Exception e) {
                System.err.println("[WARNING] OpenAI API call failed, falling back to templated responses: " + e.getMessage());
            }
        }
        
        // Fallback to templated empathetic responses
        return generateTemplatedResponse(userMessage);
    }
    
    /**
     * Calls OpenAI Chat Completions API.
     * 
     * IMPORTANT: This method requires OPENAI_API_KEY to be set as an environment variable.
     * The key is read from application.properties which reads from the environment.
     * 
     * @param userMessage The user's message
     * @return The generated response text, or null if the call fails
     */
    private String callOpenAI(String userMessage) {
        try {
            // Build the request body
            String requestBody = buildOpenAIRequestBody(userMessage);
            if (requestBody == null) {
                return null;
            }
            
            // Make the API call
            String response = webClient.post()
                    .uri(openaiApiUrl)
                    .header("Authorization", "Bearer " + openaiApiKey)
                    .header("Content-Type", "application/json")
                    .bodyValue(requestBody)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();
            
            // Parse the response
            return parseOpenAIResponse(response);
            
        } catch (Exception e) {
            System.err.println("[ERROR] OpenAI API call exception: " + e.getMessage());
            return null;
        }
    }
    
    /**
     * Builds the JSON request body for OpenAI API.
     */
    private String buildOpenAIRequestBody(String userMessage) {
        try {
            Map<String, Object> request = new HashMap<>();
            request.put("model", openaiModel);
            
            List<Map<String, String>> messages = Arrays.asList(
                Map.of("role", "system", "content", SYSTEM_PROMPT),
                Map.of("role", "user", "content", userMessage)
            );
            request.put("messages", messages);
            request.put("max_tokens", maxTokens);
            request.put("temperature", temperature);
            
            return objectMapper.writeValueAsString(request);
        } catch (Exception e) {
            System.err.println("[ERROR] Failed to build OpenAI request: " + e.getMessage());
            return null;
        }
    }
    
    /**
     * Parses the OpenAI API response to extract the message content.
     */
    private String parseOpenAIResponse(String response) {
        if (response == null || response.trim().isEmpty()) {
            return null;
        }
        
        try {
            JsonNode root = objectMapper.readTree(response);
            JsonNode choices = root.path("choices");
            if (choices.isArray() && choices.size() > 0) {
                JsonNode firstChoice = choices.get(0);
                JsonNode message = firstChoice.path("message");
                JsonNode content = message.path("content");
                if (content.isTextual()) {
                    return content.asText();
                }
            }
        } catch (Exception e) {
            System.err.println("[ERROR] Failed to parse OpenAI response: " + e.getMessage());
        }
        
        return null;
    }
    
    /**
     * Generates a templated empathetic response when OpenAI is not available.
     * Uses reflective listening and supportive language.
     */
    private MessageResponse generateTemplatedResponse(String userMessage) {
        String lowerMessage = userMessage.toLowerCase();
        
        // Detect emotion keywords and respond accordingly
        if (containsAny(lowerMessage, "sad", "depressed", "down", "unhappy", "miserable")) {
            return new MessageResponse(getRandomResponse(SAD_RESPONSES), true);
        } else if (containsAny(lowerMessage, "anxious", "worried", "nervous", "stressed", "panic")) {
            return new MessageResponse(getRandomResponse(ANXIOUS_RESPONSES), true);
        } else if (containsAny(lowerMessage, "lonely", "alone", "isolated", "empty")) {
            return new MessageResponse(getRandomResponse(LONELY_RESPONSES), true);
        } else if (containsAny(lowerMessage, "angry", "mad", "furious", "frustrated")) {
            return new MessageResponse(getRandomResponse(ANGRY_RESPONSES), true);
        } else if (containsAny(lowerMessage, "happy", "good", "great", "wonderful", "excited")) {
            return new MessageResponse(getRandomResponse(HAPPY_RESPONSES), true);
        } else {
            // Generic empathetic response
            return new MessageResponse(getRandomResponse(GENERIC_RESPONSES), true);
        }
    }
    
    private boolean containsAny(String text, String... keywords) {
        return Arrays.stream(keywords).anyMatch(text::contains);
    }
    
    private String getRandomResponse(List<String> responses) {
        return responses.get(random.nextInt(responses.size()));
    }
    
    private String truncateResponse(String response) {
        if (response.length() <= maxReplyLength) {
            return response;
        }
        return response.substring(0, maxReplyLength - 3) + "...";
    }
    
    // Templated empathetic responses
    private static final List<String> SAD_RESPONSES = Arrays.asList(
        "I hear that you're feeling sad, and I want you to know that your feelings are valid. It's okay to not be okay sometimes. Would you like to talk more about what's making you feel this way?",
        "I'm sorry you're going through this. Feeling sad can be really difficult, and I appreciate you sharing that with me. You're not alone in this.",
        "Thank you for trusting me with your feelings. It sounds like you're going through a tough time. Remember, it's okay to feel sad, and these feelings won't last forever."
    );
    
    private static final List<String> ANXIOUS_RESPONSES = Arrays.asList(
        "I understand that anxiety can feel overwhelming. Take a deep breath with me. You're safe right now, and we can work through this together.",
        "Anxiety is really tough, and I can hear that you're struggling with it. Remember, you've gotten through difficult moments before, and you can get through this one too.",
        "It sounds like you're feeling really anxious right now. That's completely understandable. Would it help to talk about what's making you feel this way?"
    );
    
    private static final List<String> LONELY_RESPONSES = Arrays.asList(
        "I hear that you're feeling lonely, and I want you to know that your feelings matter. Even when you feel alone, there are people who care about you.",
        "Loneliness can be really painful. Thank you for reaching out. I'm here to listen, and I want you to know that you're not as alone as you might feel right now.",
        "I'm sorry you're feeling lonely. That's a really difficult feeling to carry. Would you like to talk about what might help you feel more connected?"
    );
    
    private static final List<String> ANGRY_RESPONSES = Arrays.asList(
        "I can hear that you're feeling angry, and that's a valid emotion. Anger often comes from feeling hurt or frustrated. Would you like to explore what's behind these feelings?",
        "It sounds like you're really frustrated right now. Your anger is understandable. Sometimes talking about what's making us angry can help us process it better.",
        "I hear your anger, and I want you to know that it's okay to feel this way. Anger is a natural response. What do you think might be at the root of these feelings?"
    );
    
    private static final List<String> HAPPY_RESPONSES = Arrays.asList(
        "That's wonderful to hear! I'm so glad you're feeling good. It's great that you're sharing positive moments with me. What's making you feel happy today?",
        "I love hearing that you're feeling happy! Those positive feelings are important to acknowledge and celebrate. What's bringing you joy right now?",
        "That's fantastic! I'm really happy for you. It's wonderful when we can experience positive emotions. Is there something specific that's making you feel this way?"
    );
    
    private static final List<String> GENERIC_RESPONSES = Arrays.asList(
        "Thank you for sharing that with me. I'm here to listen, and I want you to know that your thoughts and feelings matter.",
        "I hear you, and I appreciate you opening up. How are you feeling about what you just shared?",
        "Thank you for trusting me with that. I'm here to support you. Would you like to talk more about it?",
        "I understand, and I want you to know that you're not alone. I'm here to listen whenever you need to talk.",
        "Thank you for sharing. Your feelings are valid, and I'm glad you felt comfortable expressing them. How can I best support you right now?"
    );
}

