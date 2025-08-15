package com.autodm.service;

import com.autodm.avro.PublishDMEvent;
import com.autodm.avro.StatusUpdateEvent;

/**
 * Service interface for publishing events to MSK
 */
public interface EventPublisher {
    
    /**
     * Publish DM event to MSK
     * 
     * @param event the DM event to publish
     * @return true if published successfully, false otherwise
     */
    boolean publishDMEvent(PublishDMEvent event);
    
    /**
     * Publish status update event to MSK
     * 
     * @param event the status update event to publish
     * @return true if published successfully, false otherwise
     */
    boolean publishStatusUpdateEvent(StatusUpdateEvent event);
    
    /**
     * Send message to SQS delay queue for retry
     * 
     * @param event the DM event to retry
     * @param delaySeconds the delay in seconds before retry
     * @return true if sent successfully, false otherwise
     */
    boolean sendToDelayQueue(PublishDMEvent event, int delaySeconds);
}