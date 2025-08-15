package com.autodm.service.impl;

import com.autodm.model.Account;
import com.autodm.service.AccountService;
import com.autodm.util.DynamoDBUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Optional;

/**
 * Implementation of AccountService
 */
public class AccountServiceImpl implements AccountService {
    
    private static final Logger logger = LoggerFactory.getLogger(AccountServiceImpl.class);
    
    private final DynamoDBUtil dynamoDBUtil;
    
    public AccountServiceImpl(DynamoDBUtil dynamoDBUtil) {
        this.dynamoDBUtil = dynamoDBUtil;
    }
    
    @Override
    public Optional<Account> getAccount(String accountId) {
        logger.debug("Getting account: {}", accountId);
        return dynamoDBUtil.getAccount(accountId);
    }
    
    @Override
    public void updateAccount(Account account) {
        logger.debug("Updating account: {}", account.getAccountId());
        boolean success = dynamoDBUtil.updateAccount(account);
        if (!success) {
            logger.error("Failed to update account: {}", account.getAccountId());
        }
    }
    
    @Override
    public boolean canSendMessage(String accountId) {
        Optional<Account> accountOpt = getAccount(accountId);
        if (!accountOpt.isPresent()) {
            logger.warn("Account not found: {}", accountId);
            return false;
        }
        
        Account account = accountOpt.get();
        long currentTime = System.currentTimeMillis();
        
        // Reset daily count if it's a new day
        if (account.shouldResetDailyCount(currentTime)) {
            account.setMessagesSentToday(0);
            account.setLastMessageTimestamp(currentTime);
            updateAccount(account);
        }
        
        // Check rate limit
        boolean canSend = !account.hasReachedRateLimit();
        
        logger.debug("Account {} can send message: {} (sent today: {}, limit: {})", 
                    accountId, canSend, account.getMessagesSentToday(), account.getRateLimitPerDay());
        
        return canSend;
    }
    
    @Override
    public void incrementMessageCount(String accountId, long timestamp) {
        Optional<Account> accountOpt = getAccount(accountId);
        if (!accountOpt.isPresent()) {
            logger.error("Cannot increment message count - account not found: {}", accountId);
            return;
        }
        
        Account account = accountOpt.get();
        
        // Reset daily count if it's a new day
        if (account.shouldResetDailyCount(timestamp)) {
            account.setMessagesSentToday(1);
        } else {
            account.setMessagesSentToday(
                (account.getMessagesSentToday() != null ? account.getMessagesSentToday() : 0) + 1
            );
        }
        
        account.setLastMessageTimestamp(timestamp);
        updateAccount(account);
        
        logger.debug("Incremented message count for account {}: {}", 
                    accountId, account.getMessagesSentToday());
    }
    
    @Override
    public Optional<String> getAccessToken(String accountId) {
        Optional<Account> accountOpt = getAccount(accountId);
        if (accountOpt.isPresent()) {
            return Optional.ofNullable(accountOpt.get().getAccessToken());
        }
        return Optional.empty();
    }
}