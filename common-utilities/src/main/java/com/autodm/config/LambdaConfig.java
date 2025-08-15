package com.autodm.config;

import com.autodm.service.*;
import com.autodm.service.impl.*;
import com.autodm.util.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.sqs.SqsClient;

import java.util.Map;

/**
 * Configuration class for Lambda dependencies
 */
public class LambdaConfig {
    
    private static final Logger logger = LoggerFactory.getLogger(LambdaConfig.class);
    
    private final Map<String, Object> config;
    
    // Services
    private final AccountService accountService;
    private final MessageService messageService;
    private final MetaApiService metaApiService;
    private final EventPublisher eventPublisher;
    private final RetryService retryService;
    
    // Utilities
    private final DynamoDBUtil dynamoDBUtil;
    private final MSKUtil mskUtil;
    private final SQSUtil sqsUtil;
    
    // AWS Clients
    private final DynamoDbClient dynamoDbClient;
    private final SqsClient sqsClient;
    
    public LambdaConfig() {
        logger.info("Initializing Lambda configuration");
        
        // Load configuration
        this.config = ConfigUtil.loadConfig("lambda-config.yaml");
        
        // Initialize AWS clients
        Region region = Region.of(ConfigUtil.getStringValue(
            "AWS_REGION", "aws.region", config, "us-east-1"));
            
        this.dynamoDbClient = DynamoDbClient.builder()
            .region(region)
            .build();
            
        this.sqsClient = SqsClient.builder()
            .region(region)
            .build();
        
        // Initialize utilities
        String accountsTable = ConfigUtil.getStringValue(
            "ACCOUNTS_TABLE_NAME", "dynamodb.accounts_table", config, "Accounts");
        String dailyDMsTable = ConfigUtil.getStringValue(
            "DAILY_DMS_TABLE_NAME", "dynamodb.daily_dms_table", config, "DailyDMs");
            
        this.dynamoDBUtil = new DynamoDBUtil(dynamoDbClient, accountsTable, dailyDMsTable);
        
        String bootstrapServers = ConfigUtil.getStringValue(
            "MSK_BOOTSTRAP_SERVERS", "msk.bootstrap_servers", config, "localhost:9092");
        this.mskUtil = new MSKUtil(bootstrapServers);
        
        this.sqsUtil = new SQSUtil(sqsClient);
        
        // Initialize services
        this.accountService = new AccountServiceImpl(dynamoDBUtil);
        this.messageService = new MessageServiceImpl(dynamoDBUtil);
        
        String metaApiBaseUrl = ConfigUtil.getStringValue(
            "META_API_BASE_URL", "meta_api.base_url", config, "https://graph.facebook.com/v18.0");
        this.metaApiService = new MetaApiServiceImpl(metaApiBaseUrl);
        
        String publishDMTopic = ConfigUtil.getStringValue(
            "MSK_TOPIC_PUBLISH_DM", "msk.topic.publish_dm", config, "publish-dm-topic");
        String statusUpdateTopic = ConfigUtil.getStringValue(
            "MSK_TOPIC_STATUS_UPDATE", "msk.topic.status_update", config, "status-update-topic");
        String delayQueueUrl = ConfigUtil.getStringValue(
            "SQS_DELAY_QUEUE_URL", "sqs.delay_queue_url", config, "");
            
        this.eventPublisher = new EventPublisherImpl(
            mskUtil, sqsUtil, publishDMTopic, statusUpdateTopic, delayQueueUrl);
        
        int maxRetryAttempts = ConfigUtil.getIntValue(
            "MAX_RETRY_ATTEMPTS", "retry.max_attempts", config, 5);
        int baseDelaySeconds = ConfigUtil.getIntValue(
            "BASE_DELAY_SECONDS", "retry.base_delay_seconds", config, 60);
        int maxDelaySeconds = ConfigUtil.getIntValue(
            "MAX_DELAY_SECONDS", "retry.max_delay_seconds", config, 1800);
            
        this.retryService = new RetryServiceImpl(
            eventPublisher, maxRetryAttempts, baseDelaySeconds, maxDelaySeconds);
        
        logger.info("Lambda configuration initialized successfully");
    }
    
    // Getters
    public AccountService getAccountService() { return accountService; }
    public MessageService getMessageService() { return messageService; }
    public MetaApiService getMetaApiService() { return metaApiService; }
    public EventPublisher getEventPublisher() { return eventPublisher; }
    public RetryService getRetryService() { return retryService; }
    
    public DynamoDBUtil getDynamoDBUtil() { return dynamoDBUtil; }
    public MSKUtil getMskUtil() { return mskUtil; }
    public SQSUtil getSqsUtil() { return sqsUtil; }
    
    // Cleanup method for testing
    public void close() {
        try {
            if (dynamoDBUtil != null) dynamoDBUtil.close();
            if (mskUtil != null) mskUtil.close();
            if (sqsUtil != null) sqsUtil.close();
            if (dynamoDbClient != null) dynamoDbClient.close();
            if (sqsClient != null) sqsClient.close();
        } catch (Exception e) {
            logger.error("Error closing resources", e);
        }
    }
}