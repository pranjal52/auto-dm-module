package com.autodm.service.impl;

import com.autodm.avro.PublishDMEvent;
import com.autodm.service.EventPublisher;
import com.autodm.service.RetryService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Implementation of RetryService for handling retry logic
 */
public class RetryServiceImpl implements RetryService {
    
    private static final Logger logger = LoggerFactory.getLogger(RetryServiceImpl.class);
    
    private final EventPublisher eventPublisher;
    private final int maxRetryAttempts;
    private final int baseDelaySeconds;
    private final int maxDelaySeconds;
    
    public RetryServiceImpl(EventPublisher eventPublisher, int maxRetryAttempts, 
                           int baseDelaySeconds, int maxDelaySeconds) {
        this.eventPublisher = eventPublisher;
        this.maxRetryAttempts = maxRetryAttempts;
        this.baseDelaySeconds = baseDelaySeconds;
        this.maxDelaySeconds = maxDelaySeconds;
    }
    
    @Override
    public int calculateBackoffDelay(int retryCount) {
        // Exponential backoff: base * 2^retryCount, capped at maxDelay
        int delay = baseDelaySeconds * (int) Math.pow(2, retryCount);
        return Math.min(delay, maxDelaySeconds);
    }
    
    @Override
    public boolean shouldRetry(int retryCount) {
        boolean should = retryCount < maxRetryAttempts;
        logger.debug("Should retry (count: {}, max: {}): {}", retryCount, maxRetryAttempts, should);
        return should;
    }
    
    @Override
    public boolean processRetry(PublishDMEvent event) {
        int currentRetryCount = event.getRetryCount();
        
        if (!shouldRetry(currentRetryCount)) {
            logger.warn("Max retry attempts reached for message: {} (attempts: {})", 
                       event.getMessageId(), currentRetryCount);
            return false;
        }
        
        // Increment retry count
        int newRetryCount = currentRetryCount + 1;
        
        // Create new event with incremented retry count
        PublishDMEvent retryEvent = PublishDMEvent.newBuilder()
            .setMessageId(event.getMessageId())
            .setAccountId(event.getAccountId())
            .setRecipientId(event.getRecipientId())
            .setMessageText(event.getMessageText())
            .setTimestamp(System.currentTimeMillis())
            .setRetryCount(newRetryCount)
            .build();
        
        int delaySeconds = calculateBackoffDelay(newRetryCount);
        boolean success = eventPublisher.sendToDelayQueue(retryEvent, delaySeconds);
        
        if (success) {
            logger.info("Scheduled retry {} for message {} with delay {} seconds", 
                       newRetryCount, event.getMessageId(), delaySeconds);
        } else {
            logger.error("Failed to schedule retry for message: {}", event.getMessageId());
        }
        
        return success;
    }
    
    @Override
    public int getMaxRetryAttempts() {
        return maxRetryAttempts;
    }
}