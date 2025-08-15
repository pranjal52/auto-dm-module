package com.autodm.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Response DTO for send DM operation
 */
public class SendDMResponse {
    
    @JsonProperty("messageId")
    private String messageId;
    
    @JsonProperty("status")
    private String status;
    
    @JsonProperty("timestamp")
    private Long timestamp;
    
    @JsonProperty("message")
    private String message;
    
    public SendDMResponse() {}
    
    public SendDMResponse(String messageId, String status, Long timestamp) {
        this.messageId = messageId;
        this.status = status;
        this.timestamp = timestamp;
    }
    
    public SendDMResponse(String messageId, String status, Long timestamp, String message) {
        this.messageId = messageId;
        this.status = status;
        this.timestamp = timestamp;
        this.message = message;
    }
    
    public String getMessageId() {
        return messageId;
    }
    
    public void setMessageId(String messageId) {
        this.messageId = messageId;
    }
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
    
    public Long getTimestamp() {
        return timestamp;
    }
    
    public void setTimestamp(Long timestamp) {
        this.timestamp = timestamp;
    }
    
    public String getMessage() {
        return message;
    }
    
    public void setMessage(String message) {
        this.message = message;
    }
    
    @Override
    public String toString() {
        return "SendDMResponse{" +
                "messageId='" + messageId + '\'' +
                ", status='" + status + '\'' +
                ", timestamp=" + timestamp +
                ", message='" + message + '\'' +
                '}';
    }
}