package com.autodm.service;

import com.autodm.model.Account;

import java.util.Optional;

/**
 * Service interface for account operations
 */
public interface AccountService {
    
    /**
     * Get account by account ID
     * 
     * @param accountId the account ID
     * @return Optional containing the account if found
     */
    Optional<Account> getAccount(String accountId);
    
    /**
     * Update account information
     * 
     * @param account the account to update
     */
    void updateAccount(Account account);
    
    /**
     * Check if account can send message (rate limit check)
     * 
     * @param accountId the account ID
     * @return true if account can send message, false otherwise
     */
    boolean canSendMessage(String accountId);
    
    /**
     * Increment message count for account
     * 
     * @param accountId the account ID
     * @param timestamp the timestamp of the message
     */
    void incrementMessageCount(String accountId, long timestamp);
    
    /**
     * Get access token for account
     * 
     * @param accountId the account ID
     * @return Optional containing the access token if found
     */
    Optional<String> getAccessToken(String accountId);
}