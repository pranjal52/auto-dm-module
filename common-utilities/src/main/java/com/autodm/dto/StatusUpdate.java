package com.autodm.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * DTO for status update webhooks from Meta
 */
public class StatusUpdate {
    
    @NotNull(message = "Message ID is required")
    @NotBlank(message = "Message ID cannot be blank")
    @JsonProperty("messageId")
    private String messageId;
    
    @NotNull(message = "Status is required")
    @NotBlank(message = "Status cannot be blank")
    @JsonProperty("status")
    private String status; // DELIVERED, READ, FAILED
    
    @NotNull(message = "Timestamp is required")
    @JsonProperty("timestamp")
    private Long timestamp;
    
    @NotNull(message = "Account ID is required")
    @NotBlank(message = "Account ID cannot be blank")
    @JsonProperty("accountId")
    private String accountId;
    
    public StatusUpdate() {}
    
    public StatusUpdate(String messageId, String status, Long timestamp, String accountId) {
        this.messageId = messageId;
        this.status = status;
        this.timestamp = timestamp;
        this.accountId = accountId;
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
    
    public String getAccountId() {
        return accountId;
    }
    
    public void setAccountId(String accountId) {
        this.accountId = accountId;
    }
    
    @Override
    public String toString() {
        return "StatusUpdate{" +
                "messageId='" + messageId + '\'' +
                ", status='" + status + '\'' +
                ", timestamp=" + timestamp +
                ", accountId='" + accountId + '\'' +
                '}';
    }
}