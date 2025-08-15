package com.autodm.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * Request DTO for sending a direct message
 */
public class SendDMRequest {
    
    @NotNull(message = "Account ID is required")
    @NotBlank(message = "Account ID cannot be blank")
    @JsonProperty("accountId")
    private String accountId;
    
    @NotNull(message = "Recipient ID is required")
    @NotBlank(message = "Recipient ID cannot be blank")
    @JsonProperty("recipientId")
    private String recipientId;
    
    @NotNull(message = "Message text is required")
    @NotBlank(message = "Message text cannot be blank")
    @JsonProperty("messageText")
    private String messageText;
    
    public SendDMRequest() {}
    
    public SendDMRequest(String accountId, String recipientId, String messageText) {
        this.accountId = accountId;
        this.recipientId = recipientId;
        this.messageText = messageText;
    }
    
    public String getAccountId() {
        return accountId;
    }
    
    public void setAccountId(String accountId) {
        this.accountId = accountId;
    }
    
    public String getRecipientId() {
        return recipientId;
    }
    
    public void setRecipientId(String recipientId) {
        this.recipientId = recipientId;
    }
    
    public String getMessageText() {
        return messageText;
    }
    
    public void setMessageText(String messageText) {
        this.messageText = messageText;
    }
    
    @Override
    public String toString() {
        return "SendDMRequest{" +
                "accountId='" + accountId + '\'' +
                ", recipientId='" + recipientId + '\'' +
                ", messageText='" + messageText + '\'' +
                '}';
    }
}