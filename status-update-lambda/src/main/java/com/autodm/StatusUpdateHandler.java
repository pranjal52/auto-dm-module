package com.autodm;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.LambdaLogger;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyRequestEvent;
import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyResponseEvent;
import com.autodm.avro.StatusUpdateEvent;
import com.autodm.config.LambdaConfig;
import com.autodm.dto.StatusUpdate;
import com.autodm.model.MessageStatus;
import com.autodm.service.EventPublisher;
import com.autodm.service.MessageService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;

/**
 * Lambda handler for processing status updates from Meta webhooks
 */
public class StatusUpdateHandler implements RequestHandler<APIGatewayProxyRequestEvent, APIGatewayProxyResponseEvent> {
    
    private static final Logger logger = LoggerFactory.getLogger(StatusUpdateHandler.class);
    private static final ObjectMapper objectMapper = new ObjectMapper();
    
    private final LambdaConfig config;
    private final MessageService messageService;
    private final EventPublisher eventPublisher;
    
    public StatusUpdateHandler() {
        this.config = new LambdaConfig();
        this.messageService = config.getMessageService();
        this.eventPublisher = config.getEventPublisher();
    }
    
    // Constructor for testing
    public StatusUpdateHandler(MessageService messageService, EventPublisher eventPublisher) {
        this.config = null;
        this.messageService = messageService;
        this.eventPublisher = eventPublisher;
    }
    
    @Override
    public APIGatewayProxyResponseEvent handleRequest(APIGatewayProxyRequestEvent input, Context context) {
        LambdaLogger lambdaLogger = context.getLogger();
        lambdaLogger.log("Processing status update webhook");
        
        try {
            // Handle webhook verification (Meta requires this)
            String queryMode = input.getQueryStringParameters() != null ? 
                input.getQueryStringParameters().get("hub.mode") : null;
                
            if ("subscribe".equals(queryMode)) {
                return handleWebhookVerification(input);
            }
            
            // Parse status update request
            StatusUpdate statusUpdate = objectMapper.readValue(input.getBody(), StatusUpdate.class);
            
            // Validate request
            if (statusUpdate.getMessageId() == null || statusUpdate.getStatus() == null) {
                return createErrorResponse(400, "Invalid status update: missing required fields");
            }
            
            lambdaLogger.log("Processing status update for message: " + statusUpdate.getMessageId());
            
            // Update message status
            MessageStatus messageStatus;
            try {
                messageStatus = MessageStatus.fromString(statusUpdate.getStatus());
            } catch (IllegalArgumentException e) {
                logger.warn("Unknown status received: {}", statusUpdate.getStatus());
                return createErrorResponse(400, "Invalid status: " + statusUpdate.getStatus());
            }
            
            // Update in database
            messageService.updateMessageStatus(
                statusUpdate.getMessageId(),
                messageStatus,
                statusUpdate.getTimestamp()
            );
            
            // Create and publish status update event
            StatusUpdateEvent event = StatusUpdateEvent.newBuilder()
                .setMessageId(statusUpdate.getMessageId())
                .setStatus(statusUpdate.getStatus())
                .setTimestamp(statusUpdate.getTimestamp())
                .setAccountId(statusUpdate.getAccountId())
                .build();
            
            boolean published = eventPublisher.publishStatusUpdateEvent(event);
            
            if (published) {
                logger.info("Successfully processed status update for message: {}", statusUpdate.getMessageId());
                return createSuccessResponse(200, Map.of("status", "success"));
            } else {
                logger.error("Failed to publish status update event for message: {}", statusUpdate.getMessageId());
                return createErrorResponse(500, "Failed to process status update");
            }
            
        } catch (Exception e) {
            logger.error("Error processing status update", e);
            lambdaLogger.log("Error: " + e.getMessage());
            return createErrorResponse(500, "Internal server error");
        }
    }
    
    private APIGatewayProxyResponseEvent handleWebhookVerification(APIGatewayProxyRequestEvent input) {
        try {
            String challenge = input.getQueryStringParameters().get("hub.challenge");
            String verifyToken = input.getQueryStringParameters().get("hub.verify_token");
            
            // In production, you should verify the token matches your webhook secret
            // For now, we'll just return the challenge
            
            if (challenge != null) {
                logger.info("Webhook verification successful");
                return new APIGatewayProxyResponseEvent()
                    .withStatusCode(200)
                    .withBody(challenge);
            } else {
                return createErrorResponse(400, "Missing challenge parameter");
            }
            
        } catch (Exception e) {
            logger.error("Error handling webhook verification", e);
            return createErrorResponse(500, "Webhook verification failed");
        }
    }
    
    private APIGatewayProxyResponseEvent createSuccessResponse(int statusCode, Object body) {
        try {
            Map<String, String> headers = new HashMap<>();
            headers.put("Content-Type", "application/json");
            headers.put("Access-Control-Allow-Origin", "*");
            
            return new APIGatewayProxyResponseEvent()
                .withStatusCode(statusCode)
                .withHeaders(headers)
                .withBody(objectMapper.writeValueAsString(body));
        } catch (Exception e) {
            logger.error("Error creating success response", e);
            return createErrorResponse(500, "Error creating response");
        }
    }
    
    private APIGatewayProxyResponseEvent createErrorResponse(int statusCode, String message) {
        Map<String, String> headers = new HashMap<>();
        headers.put("Content-Type", "application/json");
        headers.put("Access-Control-Allow-Origin", "*");
        
        Map<String, String> errorBody = new HashMap<>();
        errorBody.put("error", message);
        errorBody.put("timestamp", String.valueOf(System.currentTimeMillis()));
        
        try {
            return new APIGatewayProxyResponseEvent()
                .withStatusCode(statusCode)
                .withHeaders(headers)
                .withBody(objectMapper.writeValueAsString(errorBody));
        } catch (Exception e) {
            logger.error("Error creating error response", e);
            return new APIGatewayProxyResponseEvent()
                .withStatusCode(500)
                .withHeaders(headers)
                .withBody("{\"error\":\"Internal server error\"}");
        }
    }
}