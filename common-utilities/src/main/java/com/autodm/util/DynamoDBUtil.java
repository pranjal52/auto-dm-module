package com.autodm.util;

import com.autodm.model.Account;
import com.autodm.model.DailyDM;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import software.amazon.awssdk.core.exception.SdkException;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedClient;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbTable;
import software.amazon.awssdk.enhanced.dynamodb.Key;
import software.amazon.awssdk.enhanced.dynamodb.TableSchema;
import software.amazon.awssdk.enhanced.dynamodb.model.GetItemEnhancedRequest;
import software.amazon.awssdk.enhanced.dynamodb.model.PutItemEnhancedRequest;
import software.amazon.awssdk.enhanced.dynamodb.model.UpdateItemEnhancedRequest;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;

import java.util.Optional;

/**
 * Utility class for DynamoDB operations
 */
public class DynamoDBUtil {
    
    private static final Logger logger = LoggerFactory.getLogger(DynamoDBUtil.class);
    
    private final DynamoDbEnhancedClient enhancedClient;
    private final DynamoDbTable<Account> accountTable;
    private final DynamoDbTable<DailyDM> dailyDMTable;
    
    public DynamoDBUtil(DynamoDbClient dynamoDbClient, String accountsTableName, String dailyDMsTableName) {
        this.enhancedClient = DynamoDbEnhancedClient.builder()
                .dynamoDbClient(dynamoDbClient)
                .build();
        
        this.accountTable = enhancedClient.table(accountsTableName, TableSchema.fromBean(Account.class));
        this.dailyDMTable = enhancedClient.table(dailyDMsTableName, TableSchema.fromBean(DailyDM.class));
    }
    
    /**
     * Get account by account ID
     */
    public Optional<Account> getAccount(String accountId) {
        try {
            Key key = Key.builder().partitionValue(accountId).build();
            
            Account account = accountTable.getItem(GetItemEnhancedRequest.builder()
                    .key(key)
                    .build());
            
            return Optional.ofNullable(account);
            
        } catch (SdkException e) {
            logger.error("Failed to get account: {}", accountId, e);
            return Optional.empty();
        }
    }
    
    /**
     * Put account to table
     */
    public boolean putAccount(Account account) {
        try {
            accountTable.putItem(PutItemEnhancedRequest.builder(Account.class)
                    .item(account)
                    .build());
            
            logger.debug("Successfully saved account: {}", account.getAccountId());
            return true;
            
        } catch (SdkException e) {
            logger.error("Failed to save account: {}", account.getAccountId(), e);
            return false;
        }
    }
    
    /**
     * Update account
     */
    public boolean updateAccount(Account account) {
        try {
            accountTable.updateItem(UpdateItemEnhancedRequest.builder(Account.class)
                    .item(account)
                    .build());
            
            logger.debug("Successfully updated account: {}", account.getAccountId());
            return true;
            
        } catch (SdkException e) {
            logger.error("Failed to update account: {}", account.getAccountId(), e);
            return false;
        }
    }
    
    /**
     * Get daily DM by message ID
     */
    public Optional<DailyDM> getDailyDM(String messageId) {
        try {
            Key key = Key.builder().partitionValue(messageId).build();
            
            DailyDM dailyDM = dailyDMTable.getItem(GetItemEnhancedRequest.builder()
                    .key(key)
                    .build());
            
            return Optional.ofNullable(dailyDM);
            
        } catch (SdkException e) {
            logger.error("Failed to get daily DM: {}", messageId, e);
            return Optional.empty();
        }
    }
    
    /**
     * Put daily DM to table
     */
    public boolean putDailyDM(DailyDM dailyDM) {
        try {
            dailyDMTable.putItem(PutItemEnhancedRequest.builder(DailyDM.class)
                    .item(dailyDM)
                    .build());
            
            logger.debug("Successfully saved daily DM: {}", dailyDM.getMessageId());
            return true;
            
        } catch (SdkException e) {
            logger.error("Failed to save daily DM: {}", dailyDM.getMessageId(), e);
            return false;
        }
    }
    
    /**
     * Update daily DM
     */
    public boolean updateDailyDM(DailyDM dailyDM) {
        try {
            dailyDMTable.updateItem(UpdateItemEnhancedRequest.builder(DailyDM.class)
                    .item(dailyDM)
                    .build());
            
            logger.debug("Successfully updated daily DM: {}", dailyDM.getMessageId());
            return true;
            
        } catch (SdkException e) {
            logger.error("Failed to update daily DM: {}", dailyDM.getMessageId(), e);
            return false;
        }
    }
    
    /**
     * Close the client
     */
    public void close() {
        if (enhancedClient != null) {
            // DynamoDbEnhancedClient doesn't have close method
            // The underlying DynamoDbClient should be closed if managed externally
        }
    }
}