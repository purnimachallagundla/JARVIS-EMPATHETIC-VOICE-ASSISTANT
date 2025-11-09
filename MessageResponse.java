package com.voiceassistant.model;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Response model for messages sent to the frontend.
 */
public class MessageResponse {
    @JsonProperty("reply")
    private String reply;
    
    @JsonProperty("speak")
    private boolean speak;
    
    @JsonProperty("isCrisis")
    private boolean isCrisis;
    
    @JsonProperty("crisisResources")
    private CrisisResources crisisResources;
    
    public MessageResponse() {
        this.speak = true;
        this.isCrisis = false;
    }
    
    public MessageResponse(String reply, boolean speak) {
        this.reply = reply;
        this.speak = speak;
        this.isCrisis = false;
    }
    
    public String getReply() {
        return reply;
    }
    
    public void setReply(String reply) {
        this.reply = reply;
    }
    
    public boolean isSpeak() {
        return speak;
    }
    
    public void setSpeak(boolean speak) {
        this.speak = speak;
    }
    
    public boolean isCrisis() {
        return isCrisis;
    }
    
    public void setCrisis(boolean crisis) {
        isCrisis = crisis;
    }
    
    public CrisisResources getCrisisResources() {
        return crisisResources;
    }
    
    public void setCrisisResources(CrisisResources crisisResources) {
        this.crisisResources = crisisResources;
    }
    
    /**
     * Nested class for crisis resource information.
     */
    public static class CrisisResources {
        @JsonProperty("emergencyNumber")
        private String emergencyNumber;
        
        @JsonProperty("crisisHotline")
        private String crisisHotline;
        
        @JsonProperty("country")
        private String country;
        
        public CrisisResources() {
        }
        
        public CrisisResources(String emergencyNumber, String crisisHotline, String country) {
            this.emergencyNumber = emergencyNumber;
            this.crisisHotline = crisisHotline;
            this.country = country;
        }
        
        public String getEmergencyNumber() {
            return emergencyNumber;
        }
        
        public void setEmergencyNumber(String emergencyNumber) {
            this.emergencyNumber = emergencyNumber;
        }
        
        public String getCrisisHotline() {
            return crisisHotline;
        }
        
        public void setCrisisHotline(String crisisHotline) {
            this.crisisHotline = crisisHotline;
        }
        
        public String getCountry() {
            return country;
        }
        
        public void setCountry(String country) {
            this.country = country;
        }
    }
}

