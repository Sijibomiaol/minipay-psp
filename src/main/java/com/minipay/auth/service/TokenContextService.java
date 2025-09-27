package com.minipay.auth.service;

import org.springframework.stereotype.Service;

@Service
public class TokenContextService {
    
    private static final ThreadLocal<String> currentToken = new ThreadLocal<>();
    
    public void setCurrentToken(String token) {
        currentToken.set(token);
    }
    
    public String getCurrentToken() {
        return currentToken.get();
    }
    
    public void clearCurrentToken() {
        currentToken.remove();
    }
}

