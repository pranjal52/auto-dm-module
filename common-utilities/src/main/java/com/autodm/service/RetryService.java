package com.autodm.service;

import com.autodm.avro.PublishDMEvent;

/**
 * Service interface for retry logic
 */
public interface RetryService {
    
    /**
     * Calculate exponential backoff delay
     * 
     * @param retryCount the current retry count
     * @return delay in seconds
     */
    int calculateBackoffDelay(int retryCount);
    
    /**
     * Check if message should be retried
     * 
     * @param retryCount the current retry count
     * @return true if should retry, false otherwise
     */
    boolean shouldRetry(int retryCount);
    
    /**
     * Process retry for failed message
     * 
     * @param event the failed DM event
     * @return true if retry was scheduled, false if max retries reached
     */
    boolean processRetry(PublishDMEvent event);
    
    /**
     * Get maximum retry attempts
     * 
     * @return maximum retry attempts
     */
    int getMaxRetryAttempts();
}