package com.autodm.avro;

import org.apache.avro.specific.SpecificRecordBase;

/**
 * Temporary manual implementation of StatusUpdateEvent Avro class
 * TODO: Replace with generated Avro class
 */
public class StatusUpdateEvent extends SpecificRecordBase {
    
    private String messageId;
    private String status;
    private long timestamp;
    private String accountId;
    
    public StatusUpdateEvent() {}
    
    public static Builder newBuilder() {
        return new Builder();
    }
    
    // Getters
    public CharSequence getMessageId() { return messageId; }
    public CharSequence getStatus() { return status; }
    public long getTimestamp() { return timestamp; }
    public CharSequence getAccountId() { return accountId; }
    
    // Setters
    public void setMessageId(CharSequence messageId) { this.messageId = messageId.toString(); }
    public void setStatus(CharSequence status) { this.status = status.toString(); }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }
    public void setAccountId(CharSequence accountId) { this.accountId = accountId.toString(); }
    
    @Override
    public org.apache.avro.Schema getSchema() {
        return new org.apache.avro.Schema.Parser().parse(
            "{\"type\":\"record\",\"name\":\"StatusUpdateEvent\",\"namespace\":\"com.autodm.avro\"," +
            "\"fields\":[" +
            "{\"name\":\"messageId\",\"type\":\"string\"}," +
            "{\"name\":\"status\",\"type\":\"string\"}," +
            "{\"name\":\"timestamp\",\"type\":\"long\"}," +
            "{\"name\":\"accountId\",\"type\":\"string\"}" +
            "]}"
        );
    }
    
    @Override
    public Object get(int field) {
        switch (field) {
            case 0: return messageId;
            case 1: return status;
            case 2: return timestamp;
            case 3: return accountId;
            default: throw new org.apache.avro.AvroRuntimeException("Bad index");
        }
    }
    
    @Override
    public void put(int field, Object value) {
        switch (field) {
            case 0: messageId = value.toString(); break;
            case 1: status = value.toString(); break;
            case 2: timestamp = (Long) value; break;
            case 3: accountId = value.toString(); break;
            default: throw new org.apache.avro.AvroRuntimeException("Bad index");
        }
    }
    
    public static class Builder {
        private StatusUpdateEvent record = new StatusUpdateEvent();
        
        public Builder setMessageId(CharSequence messageId) {
            record.setMessageId(messageId);
            return this;
        }
        
        public Builder setStatus(CharSequence status) {
            record.setStatus(status);
            return this;
        }
        
        public Builder setTimestamp(long timestamp) {
            record.setTimestamp(timestamp);
            return this;
        }
        
        public Builder setAccountId(CharSequence accountId) {
            record.setAccountId(accountId);
            return this;
        }
        
        public StatusUpdateEvent build() {
            return record;
        }
    }
}