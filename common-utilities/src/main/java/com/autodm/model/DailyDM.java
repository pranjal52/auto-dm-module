package com.autodm.model;

import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbPartitionKey;

/**
 * DailyDM model for DynamoDB
 */
@DynamoDbBean
public class DailyDM {
    
    private String messageId;
    private String accountId;
    private String recipientId;
    private String messageText;
    private String status;
    private Long timestamp;
    private Integer retryCount;
    
    public DailyDM() {}
    
    public DailyDM(String messageId, String accountId, String recipientId, 
                   String messageText, String status, Long timestamp, Integer retryCount) {
        this.messageId = messageId;
        this.accountId = accountId;
        this.recipientId = recipientId;
        this.messageText = messageText;
        this.status = status;
        this.timestamp = timestamp;
        this.retryCount = retryCount;
    }
    
    @DynamoDbPartitionKey
    public String getMessageId() {
        return messageId;
    }
    
    public void setMessageId(String messageId) {
        this.messageId = messageId;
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
    
    public Integer getRetryCount() {
        return retryCount;
    }
    
    public void setRetryCount(Integer retryCount) {
        this.retryCount = retryCount;
    }
    
    @Override
    public String toString() {
        return "DailyDM{" +
                "messageId='" + messageId + '\'' +
                ", accountId='" + accountId + '\'' +
                ", recipientId='" + recipientId + '\'' +
                ", messageText='" + messageText + '\'' +
                ", status='" + status + '\'' +
                ", timestamp=" + timestamp +
                ", retryCount=" + retryCount +
                '}';
    }
}

/**
 * Status constants for DailyDM
 */
class DMStatus {
    public static final String PENDING = "PENDING";
    public static final String SENT = "SENT";
    public static final String DELIVERED = "DELIVERED";
    public static final String READ = "READ";
    public static final String FAILED = "FAILED";
}