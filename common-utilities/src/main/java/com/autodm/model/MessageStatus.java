package com.autodm.model;

/**
 * Enum for message status values
 */
public enum MessageStatus {
    PENDING("PENDING"),
    SENT("SENT"), 
    DELIVERED("DELIVERED"),
    READ("READ"),
    FAILED("FAILED");
    
    private final String status;
    
    MessageStatus(String status) {
        this.status = status;
    }
    
    public String getStatus() {
        return status;
    }
    
    public static MessageStatus fromString(String status) {
        if (status == null) {
            return null;
        }
        
        for (MessageStatus messageStatus : MessageStatus.values()) {
            if (messageStatus.status.equalsIgnoreCase(status)) {
                return messageStatus;
            }
        }
        
        throw new IllegalArgumentException("Unknown message status: " + status);
    }
    
    @Override
    public String toString() {
        return status;
    }
}