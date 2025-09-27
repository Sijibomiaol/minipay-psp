package com.minipay.merchants.api.dto;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class CreateMerchantRequestTest {

    private Validator validator;

    @BeforeEach
    void setUp() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @Test
    void validate_ShouldPass_WhenAllFieldsAreValid() {

        CreateMerchantRequest request = new CreateMerchantRequest();
        request.setName("Test Merchant");
        request.setEmail("test@merchant.com");
        request.setSettlementAccount("1234567890");
        request.setSettlementBank("Test Bank");
        request.setCallbackUrl("https://merchant.com/webhook");
        request.setUsername("merchant_user");
        request.setPassword("password123");


        Set<ConstraintViolation<CreateMerchantRequest>> violations = validator.validate(request);


        assertTrue(violations.isEmpty());
    }

    @Test
    void validate_ShouldFail_WhenNameIsBlank() {

        CreateMerchantRequest request = new CreateMerchantRequest();
        request.setName("");
        request.setEmail("test@merchant.com");
        request.setUsername("merchant_user");
        request.setPassword("password123");


        Set<ConstraintViolation<CreateMerchantRequest>> violations = validator.validate(request);


        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("name")));
    }

    @Test
    void validate_ShouldFail_WhenNameIsTooShort() {

        CreateMerchantRequest request = new CreateMerchantRequest();
        request.setName("A"); // Less than 2 characters
        request.setEmail("test@merchant.com");
        request.setUsername("merchant_user");
        request.setPassword("password123");


        Set<ConstraintViolation<CreateMerchantRequest>> violations = validator.validate(request);


        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("name")));
    }

    @Test
    void validate_ShouldFail_WhenEmailIsInvalid() {

        CreateMerchantRequest request = new CreateMerchantRequest();
        request.setName("Test Merchant");
        request.setEmail("invalid-email");
        request.setUsername("merchant_user");
        request.setPassword("password123");


        Set<ConstraintViolation<CreateMerchantRequest>> violations = validator.validate(request);


        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("email")));
    }

    @Test
    void validate_ShouldFail_WhenEmailIsBlank() {

        CreateMerchantRequest request = new CreateMerchantRequest();
        request.setName("Test Merchant");
        request.setEmail("");
        request.setUsername("merchant_user");
        request.setPassword("password123");


        Set<ConstraintViolation<CreateMerchantRequest>> violations = validator.validate(request);


        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("email")));
    }

    @Test
    void validate_ShouldFail_WhenUsernameIsBlank() {

        CreateMerchantRequest request = new CreateMerchantRequest();
        request.setName("Test Merchant");
        request.setEmail("test@merchant.com");
        request.setUsername("");
        request.setPassword("password123");


        Set<ConstraintViolation<CreateMerchantRequest>> violations = validator.validate(request);


        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("username")));
    }

    @Test
    void validate_ShouldFail_WhenUsernameIsTooShort() {

        CreateMerchantRequest request = new CreateMerchantRequest();
        request.setName("Test Merchant");
        request.setEmail("test@merchant.com");
        request.setUsername("ab"); // Less than 3 characters
        request.setPassword("password123");


        Set<ConstraintViolation<CreateMerchantRequest>> violations = validator.validate(request);


        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("username")));
    }

    @Test
    void validate_ShouldFail_WhenPasswordIsBlank() {

        CreateMerchantRequest request = new CreateMerchantRequest();
        request.setName("Test Merchant");
        request.setEmail("test@merchant.com");
        request.setUsername("merchant_user");
        request.setPassword("");


        Set<ConstraintViolation<CreateMerchantRequest>> violations = validator.validate(request);


        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("password")));
    }

    @Test
    void validate_ShouldFail_WhenPasswordIsTooShort() {

        CreateMerchantRequest request = new CreateMerchantRequest();
        request.setName("Test Merchant");
        request.setEmail("test@merchant.com");
        request.setUsername("merchant_user");
        request.setPassword("1234567"); // Less than 8 characters


        Set<ConstraintViolation<CreateMerchantRequest>> violations = validator.validate(request);


        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("password")));
    }

    @Test
    void validate_ShouldPass_WhenOptionalFieldsAreNull() {

        CreateMerchantRequest request = new CreateMerchantRequest();
        request.setName("Test Merchant");
        request.setEmail("test@merchant.com");
        request.setUsername("merchant_user");
        request.setPassword("password123");

        request.setSettlementAccount(null);
        request.setSettlementBank(null);
        request.setCallbackUrl(null);
        request.setWebhookSecret(null);


        Set<ConstraintViolation<CreateMerchantRequest>> violations = validator.validate(request);


        assertTrue(violations.isEmpty());
    }
}

