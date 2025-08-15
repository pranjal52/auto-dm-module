package com.autodm.service;

import com.autodm.model.DailyDM;
import com.autodm.model.MessageStatus;

import java.util.Optional;

/**
 * Service interface for message operations
 */
public interface MessageService {
    
    /**
     * Save message to database
     * 
     * @param message the message to save
     */
    void saveMessage(DailyDM message);
    
    /**
     * Get message by message ID
     * 
     * @param messageId the message ID
     * @return Optional containing the message if found
     */
    Optional<DailyDM> getMessage(String messageId);
    
    /**
     * Update message status
     * 
     * @param messageId the message ID
     * @param status the new status
     * @param timestamp the timestamp of the status update
     */
    void updateMessageStatus(String messageId, MessageStatus status, long timestamp);
    
    /**
     * Increment retry count for message
     * 
     * @param messageId the message ID
     */
    void incrementRetryCount(String messageId);
    
    /**
     * Generate unique message ID
     * 
     * @return unique message ID
     */
    String generateMessageId();
}