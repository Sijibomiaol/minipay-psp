package com.minipay.webhooks.util;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;

@Component
@Slf4j
public class HmacSignatureUtil {
    
    private static final String HMAC_SHA256 = "HmacSHA256";
    private static final String SIGNATURE_HEADER = "X-Signature";
    
    public String generateSignature(String payload, String secret) {
        if (payload == null || secret == null) {
            throw new NullPointerException("Payload and secret cannot be null");
        }
        
        try {
            Mac mac = Mac.getInstance(HMAC_SHA256);
            SecretKeySpec secretKeySpec = new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), HMAC_SHA256);
            mac.init(secretKeySpec);
            
            byte[] signatureBytes = mac.doFinal(payload.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(signatureBytes);
            
        } catch (NoSuchAlgorithmException | InvalidKeyException e) {
            log.error("Error generating HMAC signature", e);
            throw new RuntimeException("Failed to generate webhook signature", e);
        }
    }
    
    public boolean verifySignature(String payload, String secret, String signature) {
        if (payload == null || secret == null || signature == null) {
            throw new NullPointerException("Payload, secret, and signature cannot be null");
        }
        
        try {
            String expectedSignature = generateSignature(payload, secret);
            return expectedSignature.equals(signature);
        } catch (Exception e) {
            log.error("Error verifying HMAC signature", e);
            return false;
        }
    }
    
    public String getSignatureHeaderName() {
        return SIGNATURE_HEADER;
    }
    
    public String generateCanonicalJson(Object payload) {
        
        try {
            com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
            return mapper.writeValueAsString(payload);
        } catch (Exception e) {
            log.error("Error generating canonical JSON", e);
            throw new RuntimeException("Failed to generate canonical JSON", e);
        }
    }
}
