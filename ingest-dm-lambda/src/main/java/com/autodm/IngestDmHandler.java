package com.autodm;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.LambdaLogger;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyRequestEvent;
import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyResponseEvent;
import com.autodm.avro.PublishDMEvent;
import com.autodm.config.LambdaConfig;
import com.autodm.dto.SendDMRequest;
import com.autodm.dto.SendDMResponse;
import com.autodm.model.DailyDM;
import com.autodm.model.MessageStatus;
import com.autodm.service.AccountService;
import com.autodm.service.EventPublisher;
import com.autodm.service.MessageService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;

/**
 * Lambda handler for ingesting DM requests
 */
public class IngestDmHandler implements RequestHandler<APIGatewayProxyRequestEvent, APIGatewayProxyResponseEvent> {
    
    private static final Logger logger = LoggerFactory.getLogger(IngestDmHandler.class);
    private static final ObjectMapper objectMapper = new ObjectMapper();
    
    private final LambdaConfig config;
    private final AccountService accountService;
    private final MessageService messageService;
    private final EventPublisher eventPublisher;
    
    public IngestDmHandler() {
        this.config = new LambdaConfig();
        this.accountService = config.getAccountService();
        this.messageService = config.getMessageService();
        this.eventPublisher = config.getEventPublisher();
    }
    
    // Constructor for testing
    public IngestDmHandler(AccountService accountService, MessageService messageService, EventPublisher eventPublisher) {
        this.config = null;
        this.accountService = accountService;
        this.messageService = messageService;
        this.eventPublisher = eventPublisher;
    }
    
    @Override
    public APIGatewayProxyResponseEvent handleRequest(APIGatewayProxyRequestEvent input, Context context) {
        LambdaLogger lambdaLogger = context.getLogger();
        lambdaLogger.log("Processing DM ingest request");
        
        try {
            // Parse request
            SendDMRequest request = objectMapper.readValue(input.getBody(), SendDMRequest.class);
            
            // Validate request
            if (request.getAccountId() == null || request.getRecipientId() == null || request.getMessageText() == null) {
                return createErrorResponse(400, "Invalid request: missing required fields");
            }
            
            // Check rate limit
            if (!accountService.canSendMessage(request.getAccountId())) {
                return createErrorResponse(429, "Rate limit exceeded for account: " + request.getAccountId());
            }
            
            // Generate message ID and timestamp
            String messageId = messageService.generateMessageId();
            long timestamp = System.currentTimeMillis();
            
            // Create and save message
            DailyDM dailyDM = new DailyDM(
                messageId,
                request.getAccountId(),
                request.getRecipientId(),
                request.getMessageText(),
                MessageStatus.PENDING.getStatus(),
                timestamp,
                0
            );
            
            messageService.saveMessage(dailyDM);
            
            // Increment account message count
            accountService.incrementMessageCount(request.getAccountId(), timestamp);
            
            // Create and publish event
            PublishDMEvent event = PublishDMEvent.newBuilder()
                .setMessageId(messageId)
                .setAccountId(request.getAccountId())
                .setRecipientId(request.getRecipientId())
                .setMessageText(request.getMessageText())
                .setTimestamp(timestamp)
                .setRetryCount(0)
                .build();
            
            boolean published = eventPublisher.publishDMEvent(event);
            
            if (published) {
                // Create response
                SendDMResponse response = new SendDMResponse(messageId, MessageStatus.PENDING.getStatus(), timestamp);
                
                lambdaLogger.log("Successfully processed DM request for message: " + messageId);
                return createSuccessResponse(200, response);
            } else {
                logger.error("Failed to publish DM event for message: {}", messageId);
                return createErrorResponse(500, "Failed to process message");
            }
            
        } catch (Exception e) {
            logger.error("Error processing DM ingest request", e);
            lambdaLogger.log("Error: " + e.getMessage());
            return createErrorResponse(500, "Internal server error");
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