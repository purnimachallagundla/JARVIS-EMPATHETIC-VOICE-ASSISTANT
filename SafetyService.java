package com.voiceassistant.service;

import com.voiceassistant.model.MessageResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/**
 * Service for detecting crisis situations and providing appropriate triage responses.
 * 
 * IMPORTANT: Customize the crisis keywords and phone numbers based on your region.
 * Modify the CRISIS_KEYWORDS list and the getCrisisResponse method to match your needs.
 */
@Service
public class SafetyService {
    
    /**
     * Crisis detection keywords.
     * Add or modify these phrases to match common expressions in your region.
     * The detection is case-insensitive.
     */
    private static final List<String> CRISIS_KEYWORDS = Arrays.asList(
        "kill myself",
        "hurt myself",
        "want to die",
        "i will end it",
        "end my life",
        "suicide",
        "suicidal",
        "being abused",
        "rape",
        "abuse",
        "self harm",
        "cutting myself",
        "overdose",
        "jump off",
        "hang myself",
        "crisis",
        "emergency",
        "immediate danger"
    );
    
    @Value("${crisis.emergency.number.us:911}")
    private String emergencyNumberUS;
    
    @Value("${crisis.emergency.number.uk:999}")
    private String emergencyNumberUK;
    
    @Value("${crisis.emergency.number.eu:112}")
    private String emergencyNumberEU;
    
    @Value("${crisis.suicide.hotline.us:988}")
    private String suicideHotlineUS;
    
    @Value("${crisis.suicide.hotline.uk:116123}")
    private String suicideHotlineUK;
    
    @Value("${crisis.suicide.hotline.eu:116123}")
    private String suicideHotlineEU;
    
    /**
     * Detects if the message contains crisis-related keywords.
     * 
     * @param text The message text to analyze
     * @return true if crisis keywords are detected, false otherwise
     */
    public boolean isCrisisMessage(String text) {
        if (text == null || text.trim().isEmpty()) {
            return false;
        }
        
        String lowerText = text.toLowerCase(Locale.ROOT);
        
        return CRISIS_KEYWORDS.stream()
                .anyMatch(keyword -> lowerText.contains(keyword.toLowerCase(Locale.ROOT)));
    }
    
    /**
     * Generates a crisis response with appropriate resources.
     * 
     * IMPORTANT: Customize the country detection and phone numbers based on your needs.
     * This example defaults to US numbers but can be configured via application.properties.
     * 
     * @param text The original message text
     * @return MessageResponse with crisis information
     */
    public MessageResponse getCrisisResponse(String text) {
        // Log crisis detection (server-side only, no personal data stored)
        System.out.println("[CRISIS DETECTED] Crisis keywords detected in message. " +
                "Timestamp: " + System.currentTimeMillis());
        
        // Default to US resources - customize based on your region
        // You can implement geolocation or user preference to determine country
        String country = "US"; // TODO: Implement country detection based on user preference or geolocation
        String emergencyNumber = emergencyNumberUS;
        String crisisHotline = suicideHotlineUS;
        
        // You can customize this logic to detect country from user input or session data
        // For example: if (userCountry.equals("UK")) { emergencyNumber = emergencyNumberUK; ... }
        
        String reply = "I'm sorry you're feeling this way — I'm not a replacement for professional help. " +
                "If you are in immediate danger, please contact local emergency services now. " +
                "If you are thinking about harming yourself, please call your local suicide hotline — " +
                "if you're in " + country + ", try " + crisisHotline + ". " +
                "You are not alone, and there are people who want to help you.";
        
        MessageResponse response = new MessageResponse(reply, true);
        response.setCrisis(true);
        
        MessageResponse.CrisisResources resources = new MessageResponse.CrisisResources(
                emergencyNumber,
                crisisHotline,
                country
        );
        response.setCrisisResources(resources);
        
        return response;
    }
}

