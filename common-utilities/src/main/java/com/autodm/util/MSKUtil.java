package com.autodm.util;

import org.apache.avro.io.BinaryEncoder;
import org.apache.avro.io.DatumWriter;
import org.apache.avro.io.EncoderFactory;
import org.apache.avro.specific.SpecificDatumWriter;
import org.apache.avro.specific.SpecificRecordBase;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.clients.producer.RecordMetadata;
import org.apache.kafka.common.serialization.ByteArraySerializer;
import org.apache.kafka.common.serialization.StringSerializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Properties;
import java.util.concurrent.Future;

/**
 * Utility class for MSK (Kafka) operations
 */
public class MSKUtil {
    
    private static final Logger logger = LoggerFactory.getLogger(MSKUtil.class);
    
    private final KafkaProducer<String, byte[]> producer;
    
    public MSKUtil(String bootstrapServers) {
        Properties props = createProducerProperties(bootstrapServers);
        this.producer = new KafkaProducer<>(props);
        
        logger.info("MSK producer initialized with bootstrap servers: {}", bootstrapServers);
    }
    
    /**
     * Create Kafka producer properties
     */
    private Properties createProducerProperties(String bootstrapServers) {
        Properties props = new Properties();
        
        props.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        props.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class.getName());
        props.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, ByteArraySerializer.class.getName());
        
        // Producer configuration for reliability
        props.put(ProducerConfig.ACKS_CONFIG, "all");
        props.put(ProducerConfig.RETRIES_CONFIG, 3);
        props.put(ProducerConfig.MAX_IN_FLIGHT_REQUESTS_PER_CONNECTION, 1);
        props.put(ProducerConfig.ENABLE_IDEMPOTENCE_CONFIG, true);
        
        // Performance tuning
        props.put(ProducerConfig.BATCH_SIZE_CONFIG, 16384);
        props.put(ProducerConfig.LINGER_MS_CONFIG, 5);
        props.put(ProducerConfig.BUFFER_MEMORY_CONFIG, 33554432);
        
        // Timeout configuration
        props.put(ProducerConfig.REQUEST_TIMEOUT_MS_CONFIG, 30000);
        props.put(ProducerConfig.DELIVERY_TIMEOUT_MS_CONFIG, 120000);
        
        return props;
    }
    
    /**
     * Publish Avro message to Kafka topic
     */
    public <T extends SpecificRecordBase> boolean publishMessage(String topic, String key, T avroRecord) {
        try {
            byte[] avroData = serializeAvroRecord(avroRecord);
            
            ProducerRecord<String, byte[]> record = new ProducerRecord<>(topic, key, avroData);
            
            Future<RecordMetadata> future = producer.send(record, (metadata, exception) -> {
                if (exception != null) {
                    logger.error("Failed to send message to topic {}: {}", topic, exception.getMessage(), exception);
                } else {
                    logger.debug("Message sent successfully to topic {} at offset {}", 
                               metadata.topic(), metadata.offset());
                }
            });
            
            // Wait for the result (synchronous for reliability)
            RecordMetadata metadata = future.get();
            logger.info("Message published to topic {} at partition {} offset {}", 
                       metadata.topic(), metadata.partition(), metadata.offset());
            
            return true;
            
        } catch (Exception e) {
            logger.error("Failed to publish message to topic {}: {}", topic, e.getMessage(), e);
            return false;
        }
    }
    
    /**
     * Publish message asynchronously
     */
    public <T extends SpecificRecordBase> void publishMessageAsync(String topic, String key, T avroRecord) {
        try {
            byte[] avroData = serializeAvroRecord(avroRecord);
            
            ProducerRecord<String, byte[]> record = new ProducerRecord<>(topic, key, avroData);
            
            producer.send(record, (metadata, exception) -> {
                if (exception != null) {
                    logger.error("Failed to send async message to topic {}: {}", topic, exception.getMessage(), exception);
                } else {
                    logger.debug("Async message sent successfully to topic {} at offset {}", 
                               metadata.topic(), metadata.offset());
                }
            });
            
        } catch (Exception e) {
            logger.error("Failed to publish async message to topic {}: {}", topic, e.getMessage(), e);
        }
    }
    
    /**
     * Serialize Avro record to byte array
     */
    private <T extends SpecificRecordBase> byte[] serializeAvroRecord(T avroRecord) throws IOException {
        DatumWriter<T> datumWriter = new SpecificDatumWriter<>(avroRecord.getSchema());
        
        try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            BinaryEncoder encoder = EncoderFactory.get().binaryEncoder(outputStream, null);
            datumWriter.write(avroRecord, encoder);
            encoder.flush();
            
            return outputStream.toByteArray();
        }
    }
    
    /**
     * Flush any pending messages
     */
    public void flush() {
        producer.flush();
        logger.debug("Producer flushed");
    }
    
    /**
     * Close the producer
     */
    public void close() {
        if (producer != null) {
            producer.close();
            logger.info("MSK producer closed");
        }
    }
}