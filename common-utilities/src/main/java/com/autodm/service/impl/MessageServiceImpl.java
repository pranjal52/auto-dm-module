package com.autodm.service.impl;

import com.autodm.model.DailyDM;
import com.autodm.model.MessageStatus;
import com.autodm.service.MessageService;
import com.autodm.util.DynamoDBUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Optional;
import java.util.UUID;

/**
 * Implementation of MessageService
 */
public class MessageServiceImpl implements MessageService {
    
    private static final Logger logger = LoggerFactory.getLogger(MessageServiceImpl.class);
    
    private final DynamoDBUtil dynamoDBUtil;
    
    public MessageServiceImpl(DynamoDBUtil dynamoDBUtil) {
        this.dynamoDBUtil = dynamoDBUtil;
    }
    
    @Override
    public void saveMessage(DailyDM message) {
        logger.debug("Saving message: {}", message.getMessageId());
        boolean success = dynamoDBUtil.putDailyDM(message);
        if (!success) {
            logger.error("Failed to save message: {}", message.getMessageId());
        }
    }
    
    @Override
    public Optional<DailyDM> getMessage(String messageId) {
        logger.debug("Getting message: {}", messageId);
        return dynamoDBUtil.getDailyDM(messageId);
    }
    
    @Override
    public void updateMessageStatus(String messageId, MessageStatus status, long timestamp) {
        Optional<DailyDM> messageOpt = getMessage(messageId);
        if (!messageOpt.isPresent()) {
            logger.error("Cannot update status - message not found: {}", messageId);
            return;
        }
        
        DailyDM message = messageOpt.get();
        message.setStatus(status.getStatus());
        message.setTimestamp(timestamp);
        
        boolean success = dynamoDBUtil.updateDailyDM(message);
        if (success) {
            logger.info("Updated message {} status to {}", messageId, status);
        } else {
            logger.error("Failed to update message {} status to {}", messageId, status);
        }
    }
    
    @Override
    public void incrementRetryCount(String messageId) {
        Optional<DailyDM> messageOpt = getMessage(messageId);
        if (!messageOpt.isPresent()) {
            logger.error("Cannot increment retry count - message not found: {}", messageId);
            return;
        }
        
        DailyDM message = messageOpt.get();
        int currentRetryCount = message.getRetryCount() != null ? message.getRetryCount() : 0;
        message.setRetryCount(currentRetryCount + 1);
        
        boolean success = dynamoDBUtil.updateDailyDM(message);
        if (success) {
            logger.debug("Incremented retry count for message {}: {}", messageId, message.getRetryCount());
        } else {
            logger.error("Failed to increment retry count for message: {}", messageId);
        }
    }
    
    @Override
    public String generateMessageId() {
        return UUID.randomUUID().toString();
    }
}