package com.voiceassistant.controller;

import com.voiceassistant.model.MessageRequest;
import com.voiceassistant.model.MessageResponse;
import com.voiceassistant.service.ResponseService;
import com.voiceassistant.service.SafetyService;
import com.voiceassistant.service.SessionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller for handling message requests from the frontend.
 * 
 * Endpoint: POST /api/message
 * Accepts: { "text": "...", "sessionId": "..." }
 * Returns: { "reply": "...", "speak": true/false, "isCrisis": true/false, "crisisResources": {...} }
 */
@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*") // Allow CORS for frontend access
public class MessageController {
    
    @Autowired
    private ResponseService responseService;
    
    @Autowired
    private SafetyService safetyService;
    
    @Autowired
    private SessionService sessionService;
    
    /**
     * Main endpoint for processing user messages.
     * 
     * @param request The message request containing text and sessionId
     * @return MessageResponse with reply and metadata
     */
    @PostMapping("/message")
    public ResponseEntity<MessageResponse> handleMessage(@RequestBody MessageRequest request) {
        try {
            // Validate request
            if (request == null || request.getText() == null || request.getText().trim().isEmpty()) {
                return ResponseEntity.badRequest()
                        .body(new MessageResponse("Please provide a message.", false));
            }
            
            // Get or create session
            String sessionId = sessionService.getOrCreateSession(request.getSessionId());
            
            // Check for crisis situations first
            if (safetyService.isCrisisMessage(request.getText())) {
                MessageResponse crisisResponse = safetyService.getCrisisResponse(request.getText());
                // Store in session
                sessionService.addMessage(sessionId, request.getText(), crisisResponse.getReply());
                return ResponseEntity.ok(crisisResponse);
            }
            
            // Generate normal response
            MessageResponse response = responseService.generateResponse(request.getText());
            
            // Store in session
            sessionService.addMessage(sessionId, request.getText(), response.getReply());
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            System.err.println("[ERROR] Exception in handleMessage: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new MessageResponse("I'm sorry, I encountered an error. Please try again.", false));
        }
    }
    
    /**
     * Health check endpoint.
     */
    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("OK");
    }
}

