package com.autodm.util;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import software.amazon.awssdk.core.exception.SdkException;
import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.SendMessageRequest;
import software.amazon.awssdk.services.sqs.model.SendMessageResponse;

/**
 * Utility class for SQS operations
 */
public class SQSUtil {
    
    private static final Logger logger = LoggerFactory.getLogger(SQSUtil.class);
    
    private final SqsClient sqsClient;
    private final ObjectMapper objectMapper;
    
    public SQSUtil(SqsClient sqsClient) {
        this.sqsClient = sqsClient;
        this.objectMapper = new ObjectMapper();
    }
    
    /**
     * Send message to SQS queue with delay
     */
    public boolean sendMessageWithDelay(String queueUrl, Object messageBody, int delaySeconds) {
        try {
            String messageBodyJson = objectMapper.writeValueAsString(messageBody);
            
            SendMessageRequest request = SendMessageRequest.builder()
                    .queueUrl(queueUrl)
                    .messageBody(messageBodyJson)
                    .delaySeconds(delaySeconds)
                    .build();
            
            SendMessageResponse response = sqsClient.sendMessage(request);
            
            logger.info("Message sent to SQS queue {} with delay {} seconds. MessageId: {}", 
                       queueUrl, delaySeconds, response.messageId());
            
            return true;
            
        } catch (JsonProcessingException e) {
            logger.error("Failed to serialize message body to JSON", e);
            return false;
        } catch (SdkException e) {
            logger.error("Failed to send message to SQS queue {}: {}", queueUrl, e.getMessage(), e);
            return false;
        }
    }
    
    /**
     * Send message to SQS queue without delay
     */
    public boolean sendMessage(String queueUrl, Object messageBody) {
        return sendMessageWithDelay(queueUrl, messageBody, 0);
    }
    
    /**
     * Send raw string message to SQS queue
     */
    public boolean sendRawMessage(String queueUrl, String messageBody, int delaySeconds) {
        try {
            SendMessageRequest request = SendMessageRequest.builder()
                    .queueUrl(queueUrl)
                    .messageBody(messageBody)
                    .delaySeconds(delaySeconds)
                    .build();
            
            SendMessageResponse response = sqsClient.sendMessage(request);
            
            logger.info("Raw message sent to SQS queue {} with delay {} seconds. MessageId: {}", 
                       queueUrl, delaySeconds, response.messageId());
            
            return true;
            
        } catch (SdkException e) {
            logger.error("Failed to send raw message to SQS queue {}: {}", queueUrl, e.getMessage(), e);
            return false;
        }
    }
    
    /**
     * Calculate exponential backoff delay
     */
    public static int calculateExponentialBackoff(int retryCount, int baseDelaySeconds, int maxDelaySeconds) {
        int delay = baseDelaySeconds * (int) Math.pow(2, retryCount);
        return Math.min(delay, maxDelaySeconds);
    }
    
    /**
     * Close SQS client
     */
    public void close() {
        if (sqsClient != null) {
            sqsClient.close();
            logger.info("SQS client closed");
        }
    }
}