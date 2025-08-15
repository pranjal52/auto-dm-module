package com.autodm.util;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.hc.client5.http.classic.methods.HttpGet;
import org.apache.hc.client5.http.classic.methods.HttpPost;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.CloseableHttpResponse;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.core5.http.ContentType;
import org.apache.hc.core5.http.HttpEntity;
import org.apache.hc.core5.http.io.entity.EntityUtils;
import org.apache.hc.core5.http.io.entity.StringEntity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.Map;

/**
 * Utility class for HTTP operations
 */
public class HttpUtil {
    
    private static final Logger logger = LoggerFactory.getLogger(HttpUtil.class);
    private static final ObjectMapper objectMapper = new ObjectMapper();
    
    /**
     * HTTP Response wrapper
     */
    public static class HttpResponse {
        private final int statusCode;
        private final String body;
        private final boolean success;
        
        public HttpResponse(int statusCode, String body) {
            this.statusCode = statusCode;
            this.body = body;
            this.success = statusCode >= 200 && statusCode < 300;
        }
        
        public int getStatusCode() { return statusCode; }
        public String getBody() { return body; }
        public boolean isSuccess() { return success; }
        
        @Override
        public String toString() {
            return String.format("HttpResponse{statusCode=%d, success=%s, body='%s'}", 
                               statusCode, success, body);
        }
    }
    
    /**
     * Send GET request
     */
    public static HttpResponse get(String url, Map<String, String> headers) {
        try (CloseableHttpClient httpClient = HttpClients.createDefault()) {
            HttpGet request = new HttpGet(url);
            
            // Add headers
            if (headers != null) {
                headers.forEach(request::addHeader);
            }
            
            try (CloseableHttpResponse response = httpClient.execute(request)) {
                int statusCode = response.getCode();
                String responseBody = "";
                
                HttpEntity entity = response.getEntity();
                if (entity != null) {
                    try {
                        responseBody = EntityUtils.toString(entity);
                    } catch (Exception e) {
                        logger.error("Failed to parse response body", e);
                        responseBody = "";
                    }
                }
                
                logger.debug("GET {} returned status {}", url, statusCode);
                return new HttpResponse(statusCode, responseBody);
            }
            
        } catch (IOException e) {
            logger.error("Failed to send GET request to {}: {}", url, e.getMessage(), e);
            return new HttpResponse(500, "Internal error: " + e.getMessage());
        }
    }
    
    /**
     * Send POST request with JSON body
     */
    public static HttpResponse post(String url, Object requestBody, Map<String, String> headers) {
        try (CloseableHttpClient httpClient = HttpClients.createDefault()) {
            HttpPost request = new HttpPost(url);
            
            // Add headers
            if (headers != null) {
                headers.forEach(request::addHeader);
            }
            
            // Set JSON body
            if (requestBody != null) {
                String jsonBody = objectMapper.writeValueAsString(requestBody);
                StringEntity entity = new StringEntity(jsonBody, ContentType.APPLICATION_JSON);
                request.setEntity(entity);
            }
            
            try (CloseableHttpResponse response = httpClient.execute(request)) {
                int statusCode = response.getCode();
                String responseBody = "";
                
                HttpEntity entity = response.getEntity();
                if (entity != null) {
                    try {
                        responseBody = EntityUtils.toString(entity);
                    } catch (Exception e) {
                        logger.error("Failed to parse response body", e);
                        responseBody = "";
                    }
                }
                
                logger.debug("POST {} returned status {}", url, statusCode);
                return new HttpResponse(statusCode, responseBody);
            }
            
        } catch (IOException e) {
            logger.error("Failed to send POST request to {}: {}", url, e.getMessage(), e);
            return new HttpResponse(500, "Internal error: " + e.getMessage());
        }
    }
    
    /**
     * Send POST request with raw string body
     */
    public static HttpResponse postRaw(String url, String requestBody, Map<String, String> headers) {
        try (CloseableHttpClient httpClient = HttpClients.createDefault()) {
            HttpPost request = new HttpPost(url);
            
            // Add headers
            if (headers != null) {
                headers.forEach(request::addHeader);
            }
            
            // Set raw body
            if (requestBody != null) {
                StringEntity entity = new StringEntity(requestBody, ContentType.APPLICATION_JSON);
                request.setEntity(entity);
            }
            
            try (CloseableHttpResponse response = httpClient.execute(request)) {
                int statusCode = response.getCode();
                String responseBody = "";
                
                HttpEntity entity = response.getEntity();
                if (entity != null) {
                    try {
                        responseBody = EntityUtils.toString(entity);
                    } catch (Exception e) {
                        logger.error("Failed to parse response body", e);
                        responseBody = "";
                    }
                }
                
                logger.debug("POST {} returned status {}", url, statusCode);
                return new HttpResponse(statusCode, responseBody);
            }
            
        } catch (IOException e) {
            logger.error("Failed to send POST request to {}: {}", url, e.getMessage(), e);
            return new HttpResponse(500, "Internal error: " + e.getMessage());
        }
    }
}