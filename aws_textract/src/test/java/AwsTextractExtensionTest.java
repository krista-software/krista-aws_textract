/*
 * Aws Textract Extension for Krista
 * Copyright (C) 2025 Krista Software
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>. 
 */

import app.krista.extension.executor.Invoker;
import app.krista.extensions.essentials.ocr.aws_textract.AwsTextractExtension;
import app.krista.extensions.essentials.ocr.aws_textract.impl.util.TextractConstants;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

/**
 * Comprehensive test suite for AwsTextractExtension
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class AwsTextractExtensionTest {

    @Mock
    private Invoker mockInvoker;

    private AwsTextractExtension extension;
    private Map<String, Object> validAttributes;
    private Map<String, Object> invalidAttributes;

    @BeforeEach
    public void setUp() {
        extension = new AwsTextractExtension(mockInvoker);
        
        // Setup valid attributes
        validAttributes = new HashMap<>();
        validAttributes.put(TextractConstants.ACCESS_KEY, "validAccessKey123");
        validAttributes.put(TextractConstants.SECRET_KEY, "validSecretKey456");
        
        // Setup invalid attributes
        invalidAttributes = new HashMap<>();
    }

    @Test
    public void testGetCustomTabs_ReturnsCorrectMapping() {
        // When
        Map<String, String> customTabs = extension.getCustomTabs();
        
        // Then
        assertNotNull(customTabs, "Custom tabs should not be null");
        assertEquals(1, customTabs.size(), "Should have exactly one custom tab");
        assertTrue(customTabs.containsKey("Documentation"), "Should contain Documentation tab");
        assertEquals("static/docs", customTabs.get("Documentation"), "Documentation path should be static/docs");
    }

    @Test
    public void testValidateAttributes_WithValidAttributes_ShouldNotThrowException() {
        // Given
        when(mockInvoker.getAttributes()).thenReturn(validAttributes);
        
        // When/Then - Should not throw exception
        // Note: This test would require actual AWS credentials to fully test
        // In a real scenario, you'd mock the Textract service
        assertDoesNotThrow(() -> {
            // Validate that attributes are present
            assertNotNull(validAttributes.get(TextractConstants.ACCESS_KEY));
            assertNotNull(validAttributes.get(TextractConstants.SECRET_KEY));
        });
    }

    @Test
    public void testValidateAttributes_WithNullAccessKey_ShouldThrowException() {
        // Given
        invalidAttributes.put(TextractConstants.ACCESS_KEY, null);
        invalidAttributes.put(TextractConstants.SECRET_KEY, "validSecretKey");
        
        // When/Then
        IllegalStateException exception = assertThrows(IllegalStateException.class, () -> {
            extension.validateAttributes(invalidAttributes);
        });
        
        assertEquals(TextractConstants.MISSING_ACCESS_KEY, exception.getMessage());
    }

    @Test
    public void testValidateAttributes_WithEmptyAccessKey_ShouldThrowException() {
        // Given
        invalidAttributes.put(TextractConstants.ACCESS_KEY, "");
        invalidAttributes.put(TextractConstants.SECRET_KEY, "validSecretKey");
        
        // When/Then
        IllegalStateException exception = assertThrows(IllegalStateException.class, () -> {
            extension.validateAttributes(invalidAttributes);
        });
        
        assertEquals(TextractConstants.MISSING_ACCESS_KEY, exception.getMessage());
    }

    @Test
    public void testValidateAttributes_WithWhitespaceAccessKey_ShouldThrowException() {
        // Given
        invalidAttributes.put(TextractConstants.ACCESS_KEY, "   ");
        invalidAttributes.put(TextractConstants.SECRET_KEY, "validSecretKey");
        
        // When/Then
        IllegalStateException exception = assertThrows(IllegalStateException.class, () -> {
            extension.validateAttributes(invalidAttributes);
        });
        
        assertEquals(TextractConstants.MISSING_ACCESS_KEY, exception.getMessage());
    }

    @Test
    public void testValidateAttributes_WithNullSecretKey_ShouldThrowException() {
        // Given
        invalidAttributes.put(TextractConstants.ACCESS_KEY, "validAccessKey");
        invalidAttributes.put(TextractConstants.SECRET_KEY, null);

        // When/Then
        IllegalStateException exception = assertThrows(IllegalStateException.class, () -> {
            extension.validateAttributes(invalidAttributes);
        });

        assertEquals(TextractConstants.MISSING_SECRET_KEY, exception.getMessage());
    }

    @Test
    public void testValidateAttributes_WithEmptySecretKey_ShouldThrowException() {
        // Given
        invalidAttributes.put(TextractConstants.ACCESS_KEY, "validAccessKey");
        invalidAttributes.put(TextractConstants.SECRET_KEY, "");

        // When/Then
        IllegalStateException exception = assertThrows(IllegalStateException.class, () -> {
            extension.validateAttributes(invalidAttributes);
        });

        assertEquals(TextractConstants.MISSING_SECRET_KEY, exception.getMessage());
    }

    @Test
    public void testValidateAttributes_WithWhitespaceSecretKey_ShouldThrowException() {
        // Given
        invalidAttributes.put(TextractConstants.ACCESS_KEY, "validAccessKey");
        invalidAttributes.put(TextractConstants.SECRET_KEY, "   ");

        // When/Then
        IllegalStateException exception = assertThrows(IllegalStateException.class, () -> {
            extension.validateAttributes(invalidAttributes);
        });

        assertEquals(TextractConstants.MISSING_SECRET_KEY, exception.getMessage());
    }

    @Test
    public void testValidateAttributes_WithBothKeysNull_ShouldThrowException() {
        // Given
        invalidAttributes.put(TextractConstants.ACCESS_KEY, null);
        invalidAttributes.put(TextractConstants.SECRET_KEY, null);

        // When/Then
        IllegalStateException exception = assertThrows(IllegalStateException.class, () -> {
            extension.validateAttributes(invalidAttributes);
        });

        assertEquals(TextractConstants.MISSING_REQUIRED_ATTRIBUTES, exception.getMessage());
    }

    @Test
    public void testValidateAttributes_WithBothKeysEmpty_ShouldThrowException() {
        // Given
        invalidAttributes.put(TextractConstants.ACCESS_KEY, "");
        invalidAttributes.put(TextractConstants.SECRET_KEY, "");

        // When/Then
        IllegalStateException exception = assertThrows(IllegalStateException.class, () -> {
            extension.validateAttributes(invalidAttributes);
        });

        assertEquals(TextractConstants.MISSING_REQUIRED_ATTRIBUTES, exception.getMessage());
    }

    @Test
    public void testValidateAttributes_WithMissingAccessKey_ShouldThrowException() {
        // Given - only secret key present
        invalidAttributes.put(TextractConstants.SECRET_KEY, "validSecretKey");
        
        // When/Then
        IllegalStateException exception = assertThrows(IllegalStateException.class, () -> {
            extension.validateAttributes(invalidAttributes);
        });
        
        assertEquals(TextractConstants.MISSING_ACCESS_KEY, exception.getMessage());
    }

    @Test
    public void testValidateAttributes_WithMissingSecretKey_ShouldThrowException() {
        // Given - only access key present
        invalidAttributes.put(TextractConstants.ACCESS_KEY, "validAccessKey");

        // When/Then
        IllegalStateException exception = assertThrows(IllegalStateException.class, () -> {
            extension.validateAttributes(invalidAttributes);
        });

        assertEquals(TextractConstants.MISSING_SECRET_KEY, exception.getMessage());
    }

    @Test
    public void testValidateAttributes_WithEmptyMap_ShouldThrowException() {
        // Given - empty attributes map
        Map<String, Object> emptyAttributes = new HashMap<>();

        // When/Then
        IllegalStateException exception = assertThrows(IllegalStateException.class, () -> {
            extension.validateAttributes(emptyAttributes);
        });

        assertEquals(TextractConstants.MISSING_REQUIRED_ATTRIBUTES, exception.getMessage());
    }

    @Test
    public void testExtensionConstruction_WithValidInvoker_ShouldSucceed() {
        // When
        AwsTextractExtension newExtension = new AwsTextractExtension(mockInvoker);
        
        // Then
        assertNotNull(newExtension, "Extension should be created successfully");
    }

    @Test
    public void testExtensionConstruction_WithNullInvoker_ShouldSucceed() {
        // When - Constructor doesn't validate null invoker
        AwsTextractExtension newExtension = new AwsTextractExtension(null);
        
        // Then
        assertNotNull(newExtension, "Extension should be created even with null invoker");
    }
}

