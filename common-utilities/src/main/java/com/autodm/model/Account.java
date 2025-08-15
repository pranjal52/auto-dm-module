package com.autodm.model;

import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbPartitionKey;

/**
 * Account model for DynamoDB
 */
@DynamoDbBean
public class Account {
    
    private String accountId;
    private Integer rateLimitPerDay;
    private Integer messagesSentToday;
    private Long lastMessageTimestamp;
    private String accessToken;
    
    public Account() {}
    
    public Account(String accountId, Integer rateLimitPerDay, Integer messagesSentToday, 
                   Long lastMessageTimestamp, String accessToken) {
        this.accountId = accountId;
        this.rateLimitPerDay = rateLimitPerDay;
        this.messagesSentToday = messagesSentToday;
        this.lastMessageTimestamp = lastMessageTimestamp;
        this.accessToken = accessToken;
    }
    
    @DynamoDbPartitionKey
    public String getAccountId() {
        return accountId;
    }
    
    public void setAccountId(String accountId) {
        this.accountId = accountId;
    }
    
    public Integer getRateLimitPerDay() {
        return rateLimitPerDay;
    }
    
    public void setRateLimitPerDay(Integer rateLimitPerDay) {
        this.rateLimitPerDay = rateLimitPerDay;
    }
    
    public Integer getMessagesSentToday() {
        return messagesSentToday;
    }
    
    public void setMessagesSentToday(Integer messagesSentToday) {
        this.messagesSentToday = messagesSentToday;
    }
    
    public Long getLastMessageTimestamp() {
        return lastMessageTimestamp;
    }
    
    public void setLastMessageTimestamp(Long lastMessageTimestamp) {
        this.lastMessageTimestamp = lastMessageTimestamp;
    }
    
    public String getAccessToken() {
        return accessToken;
    }
    
    public void setAccessToken(String accessToken) {
        this.accessToken = accessToken;
    }
    
    /**
     * Check if account has reached daily rate limit
     */
    public boolean hasReachedRateLimit() {
        if (rateLimitPerDay == null || messagesSentToday == null) {
            return false;
        }
        return messagesSentToday >= rateLimitPerDay;
    }
    
    /**
     * Check if message count needs to be reset (new day)
     */
    public boolean shouldResetDailyCount(long currentTimestamp) {
        if (lastMessageTimestamp == null) {
            return true;
        }
        
        // Check if it's a new day (simplified - assumes UTC)
        long lastDay = lastMessageTimestamp / (24 * 60 * 60 * 1000);
        long currentDay = currentTimestamp / (24 * 60 * 60 * 1000);
        
        return currentDay > lastDay;
    }
    
    @Override
    public String toString() {
        return "Account{" +
                "accountId='" + accountId + '\'' +
                ", rateLimitPerDay=" + rateLimitPerDay +
                ", messagesSentToday=" + messagesSentToday +
                ", lastMessageTimestamp=" + lastMessageTimestamp +
                ", accessToken='***'" + // Don't log access token
                '}';
    }
}