package com.autodm.avro;

import org.apache.avro.specific.SpecificRecordBase;

/**
 * Temporary manual implementation of PublishDMEvent Avro class
 * TODO: Replace with generated Avro class
 */
public class PublishDMEvent extends SpecificRecordBase {
    
    private String messageId;
    private String accountId;
    private String recipientId;
    private String messageText;
    private long timestamp;
    private int retryCount;
    
    public PublishDMEvent() {}
    
    public static Builder newBuilder() {
        return new Builder();
    }
    
    // Getters
    public CharSequence getMessageId() { return messageId; }
    public CharSequence getAccountId() { return accountId; }
    public CharSequence getRecipientId() { return recipientId; }
    public CharSequence getMessageText() { return messageText; }
    public long getTimestamp() { return timestamp; }
    public int getRetryCount() { return retryCount; }
    
    // Setters
    public void setMessageId(CharSequence messageId) { this.messageId = messageId.toString(); }
    public void setAccountId(CharSequence accountId) { this.accountId = accountId.toString(); }
    public void setRecipientId(CharSequence recipientId) { this.recipientId = recipientId.toString(); }
    public void setMessageText(CharSequence messageText) { this.messageText = messageText.toString(); }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }
    public void setRetryCount(int retryCount) { this.retryCount = retryCount; }
    
    @Override
    public org.apache.avro.Schema getSchema() {
        return new org.apache.avro.Schema.Parser().parse(
            "{\"type\":\"record\",\"name\":\"PublishDMEvent\",\"namespace\":\"com.autodm.avro\"," +
            "\"fields\":[" +
            "{\"name\":\"messageId\",\"type\":\"string\"}," +
            "{\"name\":\"accountId\",\"type\":\"string\"}," +
            "{\"name\":\"recipientId\",\"type\":\"string\"}," +
            "{\"name\":\"messageText\",\"type\":\"string\"}," +
            "{\"name\":\"timestamp\",\"type\":\"long\"}," +
            "{\"name\":\"retryCount\",\"type\":\"int\"}" +
            "]}"
        );
    }
    
    @Override
    public Object get(int field) {
        switch (field) {
            case 0: return messageId;
            case 1: return accountId;
            case 2: return recipientId;
            case 3: return messageText;
            case 4: return timestamp;
            case 5: return retryCount;
            default: throw new org.apache.avro.AvroRuntimeException("Bad index");
        }
    }
    
    @Override
    public void put(int field, Object value) {
        switch (field) {
            case 0: messageId = value.toString(); break;
            case 1: accountId = value.toString(); break;
            case 2: recipientId = value.toString(); break;
            case 3: messageText = value.toString(); break;
            case 4: timestamp = (Long) value; break;
            case 5: retryCount = (Integer) value; break;
            default: throw new org.apache.avro.AvroRuntimeException("Bad index");
        }
    }
    
    public static class Builder {
        private PublishDMEvent record = new PublishDMEvent();
        
        public Builder setMessageId(CharSequence messageId) {
            record.setMessageId(messageId);
            return this;
        }
        
        public Builder setAccountId(CharSequence accountId) {
            record.setAccountId(accountId);
            return this;
        }
        
        public Builder setRecipientId(CharSequence recipientId) {
            record.setRecipientId(recipientId);
            return this;
        }
        
        public Builder setMessageText(CharSequence messageText) {
            record.setMessageText(messageText);
            return this;
        }
        
        public Builder setTimestamp(long timestamp) {
            record.setTimestamp(timestamp);
            return this;
        }
        
        public Builder setRetryCount(int retryCount) {
            record.setRetryCount(retryCount);
            return this;
        }
        
        public PublishDMEvent build() {
            return record;
        }
    }
}