package com.autodm.util;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

/**
 * Utility class for configuration management
 */
public class ConfigUtil {
    
    private static final Logger logger = LoggerFactory.getLogger(ConfigUtil.class);
    private static final ObjectMapper yamlMapper = new ObjectMapper(new YAMLFactory());
    
    private static Map<String, Object> configCache = new HashMap<>();
    
    /**
     * Load configuration from YAML file
     */
    @SuppressWarnings("unchecked")
    public static Map<String, Object> loadConfig(String configFileName) {
        if (configCache.containsKey(configFileName)) {
            return (Map<String, Object>) configCache.get(configFileName);
        }
        
        try (InputStream inputStream = ConfigUtil.class.getClassLoader()
                .getResourceAsStream("config/" + configFileName)) {
            
            if (inputStream == null) {
                logger.warn("Configuration file not found: {}", configFileName);
                return new HashMap<>();
            }
            
            @SuppressWarnings("unchecked")
            Map<String, Object> config = yamlMapper.readValue(inputStream, Map.class);
            
            configCache.put(configFileName, config);
            logger.info("Loaded configuration from: {}", configFileName);
            
            return config;
            
        } catch (IOException e) {
            logger.error("Failed to load configuration from file: {}", configFileName, e);
            return new HashMap<>();
        }
    }
    
    /**
     * Get string value from environment or config
     */
    public static String getStringValue(String envKey, String configKey, Map<String, Object> config, String defaultValue) {
        // Check environment variable first
        String envValue = System.getenv(envKey);
        if (envValue != null && !envValue.trim().isEmpty()) {
            return envValue;
        }
        
        // Check configuration file
        Object configValue = getNestedValue(config, configKey);
        if (configValue != null) {
            return configValue.toString();
        }
        
        return defaultValue;
    }
    
    /**
     * Get integer value from environment or config
     */
    public static int getIntValue(String envKey, String configKey, Map<String, Object> config, int defaultValue) {
        String stringValue = getStringValue(envKey, configKey, config, String.valueOf(defaultValue));
        
        try {
            return Integer.parseInt(stringValue);
        } catch (NumberFormatException e) {
            logger.warn("Invalid integer value for {}: {}, using default: {}", envKey, stringValue, defaultValue);
            return defaultValue;
        }
    }
    
    /**
     * Get boolean value from environment or config
     */
    public static boolean getBooleanValue(String envKey, String configKey, Map<String, Object> config, boolean defaultValue) {
        String stringValue = getStringValue(envKey, configKey, config, String.valueOf(defaultValue));
        return Boolean.parseBoolean(stringValue);
    }
    
    /**
     * Get nested value from config map using dot notation
     */
    @SuppressWarnings("unchecked")
    private static Object getNestedValue(Map<String, Object> config, String key) {
        if (key == null || key.isEmpty()) {
            return null;
        }
        
        String[] keys = key.split("\\.");
        Object value = config;
        
        for (String k : keys) {
            if (value instanceof Map) {
                value = ((Map<String, Object>) value).get(k);
            } else {
                return null;
            }
        }
        
        return value;
    }
    
    /**
     * Clear configuration cache
     */
    public static void clearCache() {
        configCache.clear();
        logger.info("Configuration cache cleared");
    }
}