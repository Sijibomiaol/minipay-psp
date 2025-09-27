package com.minipay.webhooks.util;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class HmacSignatureUtilTest {

    private HmacSignatureUtil hmacSignatureUtil;
    private final String testSecret = "test-webhook-secret-key";
    private final String testPayload = "{\"paymentRef\":\"PAY_123\",\"status\":\"SUCCESS\",\"amount\":10000}";

    @BeforeEach
    void setUp() {
        hmacSignatureUtil = new HmacSignatureUtil();
    }

    @Test
    void generateSignature_ShouldGenerateValidSignature() {

        String signature = hmacSignatureUtil.generateSignature(testPayload, testSecret);


        assertNotNull(signature);
        assertFalse(signature.isEmpty());
        assertTrue(signature.matches("^[A-Za-z0-9+/]+=*$")); // Base64 pattern
    }

    @Test
    void generateSignature_ShouldGenerateSameSignature_ForSameInput() {

        String signature1 = hmacSignatureUtil.generateSignature(testPayload, testSecret);
        String signature2 = hmacSignatureUtil.generateSignature(testPayload, testSecret);


        assertEquals(signature1, signature2);
    }

    @Test
    void generateSignature_ShouldGenerateDifferentSignatures_ForDifferentPayloads() {

        String differentPayload = "{\"paymentRef\":\"PAY_456\",\"status\":\"FAILED\",\"amount\":5000}";


        String signature1 = hmacSignatureUtil.generateSignature(testPayload, testSecret);
        String signature2 = hmacSignatureUtil.generateSignature(differentPayload, testSecret);


        assertNotEquals(signature1, signature2);
    }

    @Test
    void generateSignature_ShouldGenerateDifferentSignatures_ForDifferentSecrets() {

        String differentSecret = "different-webhook-secret-key";


        String signature1 = hmacSignatureUtil.generateSignature(testPayload, testSecret);
        String signature2 = hmacSignatureUtil.generateSignature(testPayload, differentSecret);


        assertNotEquals(signature1, signature2);
    }

    @Test
    void verifySignature_ShouldReturnTrue_ForValidSignature() {

        String signature = hmacSignatureUtil.generateSignature(testPayload, testSecret);

        boolean isValid = hmacSignatureUtil.verifySignature(testPayload, testSecret, signature);

        assertTrue(isValid);
    }

    @Test
    void verifySignature_ShouldReturnFalse_ForInvalidSignature() {

        String invalidSignature = "invalid-signature";


        boolean isValid = hmacSignatureUtil.verifySignature(testPayload, testSecret, invalidSignature);


        assertFalse(isValid);
    }

    @Test
    void verifySignature_ShouldReturnFalse_ForWrongSecret() {

        String signature = hmacSignatureUtil.generateSignature(testPayload, testSecret);
        String wrongSecret = "wrong-secret";


        boolean isValid = hmacSignatureUtil.verifySignature(testPayload, wrongSecret, signature);


        assertFalse(isValid);
    }

    @Test
    void verifySignature_ShouldReturnFalse_ForModifiedPayload() {

        String signature = hmacSignatureUtil.generateSignature(testPayload, testSecret);
        String modifiedPayload = "{\"paymentRef\":\"PAY_123\",\"status\":\"SUCCESS\",\"amount\":20000}";


        boolean isValid = hmacSignatureUtil.verifySignature(modifiedPayload, testSecret, signature);


        assertFalse(isValid);
    }

    @Test
    void generateSignature_ShouldHandleEmptyPayload() {

        String emptyPayload = "";


        String signature = hmacSignatureUtil.generateSignature(emptyPayload, testSecret);


        assertNotNull(signature);
        assertFalse(signature.isEmpty());
    }

    @Test
    void generateSignature_ShouldHandleNullPayload() {

        assertThrows(NullPointerException.class, () -> {
            hmacSignatureUtil.generateSignature(null, testSecret);
        });
    }

    @Test
    void generateSignature_ShouldHandleNullSecret() {

        assertThrows(NullPointerException.class, () -> {
            hmacSignatureUtil.generateSignature(testPayload, null);
        });
    }

    @Test
    void verifySignature_ShouldHandleNullPayload() {

        String signature = hmacSignatureUtil.generateSignature(testPayload, testSecret);


        assertThrows(NullPointerException.class, () -> {
            hmacSignatureUtil.verifySignature(null, testSecret, signature);
        });
    }

    @Test
    void verifySignature_ShouldHandleNullSignature() {

        assertThrows(NullPointerException.class, () -> {
            hmacSignatureUtil.verifySignature(testPayload, testSecret, null);
        });
    }

    @Test
    void verifySignature_ShouldHandleNullSecret() {

        String signature = hmacSignatureUtil.generateSignature(testPayload, testSecret);


        assertThrows(NullPointerException.class, () -> {
            hmacSignatureUtil.verifySignature(testPayload, null, signature);
        });
    }
}
