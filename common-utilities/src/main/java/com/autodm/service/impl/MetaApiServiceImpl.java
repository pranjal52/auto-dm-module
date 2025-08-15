package com.autodm.service.impl;

import com.autodm.dto.SendDMRequest;
import com.autodm.service.MetaApiService;
import com.autodm.util.HttpUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;

/**
 * Implementation of MetaApiService for Meta Graph API integration
 */
public class MetaApiServiceImpl implements MetaApiService {
    
    private static final Logger logger = LoggerFactory.getLogger(MetaApiServiceImpl.class);
    
    private final String baseUrl;
    private final ObjectMapper objectMapper;
    
    public MetaApiServiceImpl(String baseUrl) {
        this.baseUrl = baseUrl;
        this.objectMapper = new ObjectMapper();
    }
    
    @Override
    public boolean sendDirectMessage(SendDMRequest request, String accessToken, String messageId) {
        try {
            String url = baseUrl + "/" + request.getRecipientId() + "/messages";
            
            // Create message payload for Meta API
            Map<String, Object> messagePayload = new HashMap<>();
            messagePayload.put("message", Map.of("text", request.getMessageText()));
            messagePayload.put("messaging_type", "MESSAGE_TAG");
            messagePayload.put("tag", "HUMAN_AGENT");
            
            // Add custom data for tracking
            Map<String, String> metadata = new HashMap<>();
            metadata.put("message_id", messageId);
            metadata.put("account_id", request.getAccountId());
            messagePayload.put("metadata", metadata);
            
            // Set headers
            Map<String, String> headers = new HashMap<>();
            headers.put("Authorization", "Bearer " + accessToken);
            headers.put("Content-Type", "application/json");
            
            // Send request
            HttpUtil.HttpResponse response = HttpUtil.post(url, messagePayload, headers);
            
            if (response.isSuccess()) {
                logger.info("Successfully sent DM to recipient {} for account {}", 
                           request.getRecipientId(), request.getAccountId());
                return true;
            } else {
                logger.error("Failed to send DM. Status: {}, Body: {}", 
                           response.getStatusCode(), response.getBody());
                return false;
            }
            
        } catch (Exception e) {
            logger.error("Error sending DM to Meta API", e);
            return false;
        }
    }
    
    @Override
    public boolean validateAccessToken(String accessToken) {
        try {
            String url = baseUrl + "/me?access_token=" + accessToken;
            
            HttpUtil.HttpResponse response = HttpUtil.get(url, null);
            
            boolean isValid = response.isSuccess();
            logger.debug("Access token validation result: {}", isValid);
            
            return isValid;
            
        } catch (Exception e) {
            logger.error("Error validating access token", e);
            return false;
        }
    }
    
    @Override
    public String getUserProfile(String userId, String accessToken) {
        try {
            String url = baseUrl + "/" + userId + "?access_token=" + accessToken;
            
            HttpUtil.HttpResponse response = HttpUtil.get(url, null);
            
            if (response.isSuccess()) {
                logger.debug("Retrieved user profile for: {}", userId);
                return response.getBody();
            } else {
                logger.warn("Failed to get user profile for {}. Status: {}", 
                          userId, response.getStatusCode());
                return null;
            }
            
        } catch (Exception e) {
            logger.error("Error getting user profile for: " + userId, e);
            return null;
        }
    }
}