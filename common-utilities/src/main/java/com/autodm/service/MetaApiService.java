package com.autodm.service;

import com.autodm.dto.SendDMRequest;

/**
 * Service interface for Meta API integration
 */
public interface MetaApiService {
    
    /**
     * Send direct message via Meta API
     * 
     * @param request the send DM request
     * @param accessToken the access token for the account
     * @param messageId the unique message ID
     * @return true if message was sent successfully, false otherwise
     */
    boolean sendDirectMessage(SendDMRequest request, String accessToken, String messageId);
    
    /**
     * Validate Meta API access token
     * 
     * @param accessToken the access token to validate
     * @return true if token is valid, false otherwise
     */
    boolean validateAccessToken(String accessToken);
    
    /**
     * Get user profile information
     * 
     * @param userId the user ID
     * @param accessToken the access token
     * @return user profile as JSON string, null if not found
     */
    String getUserProfile(String userId, String accessToken);
}