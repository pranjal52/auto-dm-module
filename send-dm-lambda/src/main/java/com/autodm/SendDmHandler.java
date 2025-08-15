package com.autodm;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.LambdaLogger;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import com.amazonaws.services.lambda.runtime.events.KafkaEvent;
import com.autodm.avro.PublishDMEvent;
import com.autodm.config.LambdaConfig;
import com.autodm.dto.SendDMRequest;
import com.autodm.model.MessageStatus;
import com.autodm.service.AccountService;
import com.autodm.service.MessageService;
import com.autodm.service.MetaApiService;
import com.autodm.service.RetryService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.avro.io.BinaryDecoder;
import org.apache.avro.io.DatumReader;
import org.apache.avro.io.DecoderFactory;
import org.apache.avro.specific.SpecificDatumReader;
import org.slf4j.Logger;
import java.util.List;
import java.util.Map;
import org.slf4j.LoggerFactory;

import java.io.ByteArrayInputStream;
import java.util.Base64;
import java.util.Optional;

/**
 * Lambda handler for sending DMs via Meta API
 */
public class SendDmHandler implements RequestHandler<KafkaEvent, String> {
    
    private static final Logger logger = LoggerFactory.getLogger(SendDmHandler.class);
    private static final ObjectMapper objectMapper = new ObjectMapper();
    
    private final LambdaConfig config;
    private final AccountService accountService;
    private final MessageService messageService;
    private final MetaApiService metaApiService;
    private final RetryService retryService;
    
    public SendDmHandler() {
        this.config = new LambdaConfig();
        this.accountService = config.getAccountService();
        this.messageService = config.getMessageService();
        this.metaApiService = config.getMetaApiService();
        this.retryService = config.getRetryService();
    }
    
    // Constructor for testing
    public SendDmHandler(AccountService accountService, MessageService messageService,
                        MetaApiService metaApiService, RetryService retryService) {
        this.config = null;
        this.accountService = accountService;
        this.messageService = messageService;
        this.metaApiService = metaApiService;
        this.retryService = retryService;
    }
    
    @Override
    public String handleRequest(KafkaEvent input, Context context) {
        LambdaLogger lambdaLogger = context.getLogger();
        lambdaLogger.log("Processing Kafka event with " + input.getRecords().size() + " records");
        
        int processedCount = 0;
        int errorCount = 0;
        
        for (Map.Entry<String, List<KafkaEvent.KafkaEventRecord>> topicEntry : input.getRecords().entrySet()) {
            for (KafkaEvent.KafkaEventRecord eventRecord : topicEntry.getValue()) {
                try {
                    PublishDMEvent event = deserializeEvent(eventRecord.getValue());
                    
                    if (event != null) {
                        boolean success = processMessage(event, lambdaLogger);
                        if (success) {
                            processedCount++;
                        } else {
                            errorCount++;
                        }
                    } else {
                        logger.error("Failed to deserialize Kafka record");
                        errorCount++;
                    }
                    
                } catch (Exception e) {
                    logger.error("Error processing Kafka record", e);
                    errorCount++;
                }
            }
        }
        
        String result = String.format("Processed: %d, Errors: %d", processedCount, errorCount);
        lambdaLogger.log(result);
        return result;
    }
    
    private boolean processMessage(PublishDMEvent event, LambdaLogger lambdaLogger) {
        try {
            String messageId = event.getMessageId().toString();
            String accountId = event.getAccountId().toString();
            
            lambdaLogger.log("Processing message: " + messageId);
            
            // Get access token
            Optional<String> accessTokenOpt = accountService.getAccessToken(accountId);
            if (!accessTokenOpt.isPresent()) {
                logger.error("Access token not found for account: {}", accountId);
                messageService.updateMessageStatus(messageId, MessageStatus.FAILED, System.currentTimeMillis());
                return false;
            }
            
            String accessToken = accessTokenOpt.get();
            
            // Create request
            SendDMRequest request = new SendDMRequest(
                event.getAccountId().toString(),
                event.getRecipientId().toString(),
                event.getMessageText().toString()
            );
            
            // Send message via Meta API
            boolean sent = metaApiService.sendDirectMessage(request, accessToken, messageId);
            
            if (sent) {
                // Update message status to SENT
                messageService.updateMessageStatus(messageId, MessageStatus.SENT, System.currentTimeMillis());
                logger.info("Successfully sent message: {}", messageId);
                return true;
            } else {
                // Failed to send, handle retry
                logger.warn("Failed to send message: {}, attempting retry", messageId);
                
                // Update message status to FAILED (temporarily)
                messageService.updateMessageStatus(messageId, MessageStatus.FAILED, System.currentTimeMillis());
                
                // Increment retry count
                messageService.incrementRetryCount(messageId);
                
                // Process retry
                boolean retryScheduled = retryService.processRetry(event);
                if (!retryScheduled) {
                    logger.error("Max retry attempts exceeded for message: {}", messageId);
                }
                
                return false;
            }
            
        } catch (Exception e) {
            logger.error("Error processing message: " + event.getMessageId(), e);
            
            try {
                messageService.updateMessageStatus(
                    event.getMessageId().toString(), 
                    MessageStatus.FAILED, 
                    System.currentTimeMillis()
                );
            } catch (Exception updateError) {
                logger.error("Error updating message status after failure", updateError);
            }
            
            return false;
        }
    }
    
    private PublishDMEvent deserializeEvent(String base64Data) {
        try {
            byte[] data = Base64.getDecoder().decode(base64Data);
            
            DatumReader<PublishDMEvent> datumReader = new SpecificDatumReader<>(PublishDMEvent.class);
            BinaryDecoder decoder = DecoderFactory.get().binaryDecoder(
                new ByteArrayInputStream(data), null);
            
            return datumReader.read(null, decoder);
            
        } catch (Exception e) {
            logger.error("Error deserializing PublishDMEvent", e);
            return null;
        }
    }
}