# Auto DM System

## Overview
The Auto DM System is a serverless application built on AWS that enables automated direct message delivery through Meta's messaging API. The system provides rate limiting, retry mechanisms, real-time status tracking, and analytics capabilities.

## Architecture
The system consists of:
- **Ingest DM Lambda**: Processes incoming DM requests and publishes to MSK
- **Send DM Lambda**: Consumes from MSK and sends messages to Meta API
- **Status Update Lambda**: Handles webhooks from Meta and updates message status
- **DynamoDB Tables**: Accounts (rate limiting) and DailyDMs (message tracking)
- **MSK Topics**: Event streaming for DM requests and status updates
- **SQS Delay Queue**: Retry mechanism with exponential backoff
- **S3 + Glue + Redshift**: Data pipeline for analytics

## Prerequisites
- Java 21 or higher
- Gradle 8.5+
- AWS CLI configured
- AWS SAM CLI (for local testing)
- Docker (for local MSK/DynamoDB testing)

## Project Structure
This is a multi-module Gradle project with the following structure:
```
auto-dm-module/
├── common-utilities/          # Shared utilities and common code
│   ├── src/main/java/com/autodm/
│   │   ├── avro/             # Avro Schema Classes
│   │   ├── config/           # Configuration Classes
│   │   ├── dto/              # Data Transfer Objects
│   │   ├── model/            # Domain Models
│   │   ├── service/          # Service Interfaces & Implementations
│   │   └── util/             # Utility Classes
│   └── src/main/resources/
│       ├── avro/             # Avro Schema Files
│       └── config/           # YAML Configuration Files
├── ingest-dm-lambda/         # API Gateway Lambda Handler
│   └── src/main/java/com/autodm/
│       └── IngestDmHandler.java
├── send-dm-lambda/           # Kafka Consumer Lambda Handler
│   └── src/main/java/com/autodm/
│       └── SendDmHandler.java
├── status-update-lambda/     # Status Update Lambda Handler
│   └── src/main/java/com/autodm/
│       └── StatusUpdateHandler.java
├── settings.gradle           # Multi-module Configuration
├── build.gradle             # Root Build Configuration
└── README.md
```

## Setup Instructions

### 1. Build the Project
```bash
cd auto-dm-module

# Build all modules and create Lambda JARs
./gradlew buildAllLambdas

# Run all tests across all modules
./gradlew testAll

# Clean all modules
./gradlew cleanAll

# Build specific module
./gradlew :ingest-dm-lambda:build
./gradlew :send-dm-lambda:shadowJar
./gradlew :status-update-lambda:shadowJar
./gradlew :common-utilities:build
```

#### Output Artifacts
After successful build, the following JAR files will be created:
- `ingest-dm-lambda/build/libs/ingest-dm-lambda-1.0.0.jar` - API Gateway Lambda
- `send-dm-lambda/build/libs/send-dm-lambda-1.0.0.jar` - Kafka Consumer Lambda  
- `status-update-lambda/build/libs/status-update-lambda-1.0.0.jar` - Status Update Lambda
- `common-utilities/build/libs/common-utilities-1.0.0.jar` - Shared utilities library

### 2. Deploy Infrastructure
```bash
# Deploy using SAM
sam build
sam deploy --guided
```

### 3. Configure Environment Variables
Set the following environment variables in your Lambda functions:
- `ACCOUNTS_TABLE_NAME`: DynamoDB Accounts table name
- `DAILY_DMS_TABLE_NAME`: DynamoDB DailyDMs table name
- `MSK_BOOTSTRAP_SERVERS`: MSK cluster bootstrap servers
- `MSK_TOPIC_PUBLISH_DM`: MSK topic for DM requests
- `MSK_TOPIC_STATUS_UPDATE`: MSK topic for status updates
- `SQS_DELAY_QUEUE_URL`: SQS delay queue URL
- `META_API_BASE_URL`: Meta messaging API base URL
- `S3_FAILED_DMS_BUCKET`: S3 bucket for failed messages

### 4. Local Development

#### Start Local Services
```bash
# Start local DynamoDB
docker run -p 8000:8000 amazon/dynamodb-local

# Start local MSK (using Localstack)
docker run -p 4566:4566 localstack/localstack
```

#### Run Tests
```bash
./gradlew test
```

#### Local Lambda Testing
```bash
# Start SAM local
sam local start-api

# Test endpoints
curl -X POST http://localhost:3000/dm/send \
  -H "Content-Type: application/json" \
  -d '{"accountId":"test123","recipientId":"user456","messageText":"Hello World"}'
```

## API Endpoints

### Send DM Request
- **POST** `/dm/send`
- **Body**: 
```json
{
  "accountId": "string",
  "recipientId": "string", 
  "messageText": "string"
}
```

### Status Update Webhook
- **POST** `/dm/status-update`
- **Body**: 
```json
{
  "messageId": "string",
  "status": "string",
  "timestamp": 1234567890,
  "accountId": "string"
}
```

## Configuration

### Rate Limiting
Configure per-account daily rate limits in the Accounts table:
- `rateLimitPerDay`: Maximum messages per day
- `messagesSentToday`: Current day's message count

### Retry Strategy
Failed messages are retried with exponential backoff:
- Initial delay: 1 minute
- Maximum delay: 30 minutes
- Maximum retry attempts: 5

## Monitoring & Logging
- CloudWatch Logs for Lambda execution logs
- CloudWatch Metrics for system performance
- X-Ray tracing for distributed tracing
- DLQ for permanently failed messages

## Troubleshooting

### Common Issues
1. **Rate Limit Exceeded**: Check account's daily limit in DynamoDB
2. **MSK Connection Failed**: Verify security groups and VPC configuration
3. **Meta API Errors**: Check access tokens and API permissions

### Debug Commands
```bash
# Check Lambda logs
aws logs tail /aws/lambda/ingest-dm-lambda --follow

# Query DynamoDB
aws dynamodb scan --table-name Accounts

# Check SQS queue
aws sqs get-queue-attributes --queue-url $SQS_DELAY_QUEUE_URL --attribute-names All
```

## Contributing
1. Follow Java coding standards
2. Add unit tests for new functionality
3. Update documentation for API changes
4. Use meaningful commit messages

## License
Internal use only - Proprietary software