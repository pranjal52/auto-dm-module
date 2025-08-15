package com.autodm.service.impl;

import com.autodm.avro.PublishDMEvent;
import com.autodm.avro.StatusUpdateEvent;
import com.autodm.service.EventPublisher;
import com.autodm.util.MSKUtil;
import com.autodm.util.SQSUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;

/**
 * Implementation of EventPublisher for MSK and SQS operations
 */
public class EventPublisherImpl implements EventPublisher {
    
    private static final Logger logger = LoggerFactory.getLogger(EventPublisherImpl.class);
    
    private final MSKUtil mskUtil;
    private final SQSUtil sqsUtil;
    private final String publishDMTopic;
    private final String statusUpdateTopic;
    private final String delayQueueUrl;
    
    public EventPublisherImpl(MSKUtil mskUtil, SQSUtil sqsUtil, 
                             String publishDMTopic, String statusUpdateTopic, String delayQueueUrl) {
        this.mskUtil = mskUtil;
        this.sqsUtil = sqsUtil;
        this.publishDMTopic = publishDMTopic;
        this.statusUpdateTopic = statusUpdateTopic;
        this.delayQueueUrl = delayQueueUrl;
    }
    
    @Override
    public boolean publishDMEvent(PublishDMEvent event) {
        try {
            String key = event.getAccountId() + "-" + event.getMessageId();
            boolean success = mskUtil.publishMessage(publishDMTopic, key, event);
            
            if (success) {
                logger.info("Published DM event for message: {}", event.getMessageId());
            } else {
                logger.error("Failed to publish DM event for message: {}", event.getMessageId());
            }
            
            return success;
            
        } catch (Exception e) {
            logger.error("Error publishing DM event for message: " + event.getMessageId(), e);
            return false;
        }
    }
    
    @Override
    public boolean publishStatusUpdateEvent(StatusUpdateEvent event) {
        try {
            String key = event.getAccountId() + "-" + event.getMessageId();
            boolean success = mskUtil.publishMessage(statusUpdateTopic, key, event);
            
            if (success) {
                logger.info("Published status update event for message: {}", event.getMessageId());
            } else {
                logger.error("Failed to publish status update event for message: {}", event.getMessageId());
            }
            
            return success;
            
        } catch (Exception e) {
            logger.error("Error publishing status update event for message: " + event.getMessageId(), e);
            return false;
        }
    }
    
    @Override
    public boolean sendToDelayQueue(PublishDMEvent event, int delaySeconds) {
        try {
            // Create a simplified message for SQS
            Map<String, Object> queueMessage = new HashMap<>();
            queueMessage.put("messageId", event.getMessageId().toString());
            queueMessage.put("accountId", event.getAccountId().toString());
            queueMessage.put("recipientId", event.getRecipientId().toString());
            queueMessage.put("messageText", event.getMessageText().toString());
            queueMessage.put("timestamp", event.getTimestamp());
            queueMessage.put("retryCount", event.getRetryCount());
            
            boolean success = sqsUtil.sendMessageWithDelay(delayQueueUrl, queueMessage, delaySeconds);
            
            if (success) {
                logger.info("Sent message {} to delay queue with {} seconds delay", 
                           event.getMessageId(), delaySeconds);
            } else {
                logger.error("Failed to send message {} to delay queue", event.getMessageId());
            }
            
            return success;
            
        } catch (Exception e) {
            logger.error("Error sending message to delay queue: " + event.getMessageId(), e);
            return false;
        }
    }
}