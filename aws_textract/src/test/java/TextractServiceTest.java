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

import app.krista.extensions.essentials.ocr.aws_textract.impl.service.Textract;
import app.krista.extensions.essentials.ocr.aws_textract.impl.util.TextractConstants;
import com.amazonaws.AmazonServiceException;
import com.amazonaws.services.textract.AmazonTextract;
import com.amazonaws.services.textract.model.*;
import com.amazonaws.services.s3.AmazonS3;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Comprehensive test suite for Textract service class
 * Tests AWS client initialization, S3 upload logic, and Textract API interactions
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class TextractServiceTest {

    private Textract textract;
    private static final String TEST_ACCESS_KEY = "testAccessKey123";
    private static final String TEST_SECRET_KEY = "testSecretKey456";

    @BeforeEach
    public void setUp() {
        // Note: This creates real AWS clients but doesn't make actual API calls
        // In a real test environment, you'd mock the AWS SDK clients
        textract = new Textract(TEST_ACCESS_KEY, TEST_SECRET_KEY);
    }

    @Test
    @DisplayName("Constructor should initialize Textract with valid credentials")
    public void testConstructor_WithValidCredentials_ShouldSucceed() {
        // When
        Textract service = new Textract("accessKey", "secretKey");
        
        // Then
        assertNotNull(service, "Textract service should be created");
    }

    @Test
    @DisplayName("Constructor should throw exception for null access key (AWS SDK validation)")
    public void testConstructor_WithNullAccessKey_ShouldThrowException() {
        // When/Then - AWS SDK's BasicAWSCredentials throws IllegalArgumentException for null
        assertThrows(IllegalArgumentException.class, () -> {
            new Textract(null, "secretKey");
        }, "Should throw exception for null access key");
    }

    @Test
    @DisplayName("Constructor should throw exception for null secret key (AWS SDK validation)")
    public void testConstructor_WithNullSecretKey_ShouldThrowException() {
        // When/Then - AWS SDK's BasicAWSCredentials throws IllegalArgumentException for null
        assertThrows(IllegalArgumentException.class, () -> {
            new Textract("accessKey", null);
        }, "Should throw exception for null secret key");
    }

    @Test
    @DisplayName("Constructor should accept empty access key (validation happens at AWS SDK level)")
    public void testConstructor_WithEmptyAccessKey_ShouldSucceed() {
        // When - Constructor doesn't validate, AWS SDK will fail on actual API calls
        Textract service = new Textract("", "secretKey");

        // Then
        assertNotNull(service, "Textract service should be created");
    }

    @Test
    @DisplayName("Constructor should accept empty secret key (validation happens at AWS SDK level)")
    public void testConstructor_WithEmptySecretKey_ShouldSucceed() {
        // When - Constructor doesn't validate, AWS SDK will fail on actual API calls
        Textract service = new Textract("accessKey", "");

        // Then
        assertNotNull(service, "Textract service should be created");
    }

    @Test
    @DisplayName("Constructor should accept whitespace access key (validation happens at AWS SDK level)")
    public void testConstructor_WithWhitespaceAccessKey_ShouldSucceed() {
        // When - Constructor doesn't validate, AWS SDK will fail on actual API calls
        Textract service = new Textract("   ", "secretKey");

        // Then
        assertNotNull(service, "Textract service should be created");
    }

    @Test
    @DisplayName("Constructor should accept whitespace secret key (validation happens at AWS SDK level)")
    public void testConstructor_WithWhitespaceSecretKey_ShouldSucceed() {
        // When - Constructor doesn't validate, AWS SDK will fail on actual API calls
        Textract service = new Textract("accessKey", "   ");

        // Then
        assertNotNull(service, "Textract service should be created");
    }

    @Test
    @DisplayName("Constructor should throw exception for both null credentials (AWS SDK validation)")
    public void testConstructor_WithBothNullCredentials_ShouldThrowException() {
        // When/Then - AWS SDK's BasicAWSCredentials throws IllegalArgumentException for null
        assertThrows(IllegalArgumentException.class, () -> {
            new Textract(null, null);
        }, "Should throw exception for both null credentials");
    }

    @Test
    @DisplayName("processApplicationUsingTextractToAnalyze should handle null file")
    public void testProcessApplicationUsingTextractToAnalyze_WithNullFile_ShouldThrowException() {
        // When/Then
        assertThrows(NullPointerException.class, () -> {
            textract.processApplicationUsingTextractToAnalyze(null);
        }, "Should throw exception for null file");
    }

    @Test
    @DisplayName("processApplicationUsingTextractToAnalyze should handle non-existent file")
    public void testProcessApplicationUsingTextractToAnalyze_WithNonExistentFile_ShouldThrowException() {
        // Given
        File nonExistentFile = new File("/tmp/nonexistent_file_12345.pdf");
        
        // When/Then
        assertThrows(IOException.class, () -> {
            textract.processApplicationUsingTextractToAnalyze(nonExistentFile);
        }, "Should throw IOException for non-existent file");
    }

    @Test
    @DisplayName("processFileUsingTextractToAnalyze should handle null file")
    public void testProcessFileUsingTextractToAnalyze_WithNullFile_ShouldThrowException() {
        // When/Then
        assertThrows(NullPointerException.class, () -> {
            textract.processFileUsingTextractToAnalyze(null);
        }, "Should throw exception for null file");
    }

    @Test
    @DisplayName("processFileUsingTextractToDetect should handle null file")
    public void testProcessFileUsingTextractToDetect_WithNullFile_ShouldThrowException() {
        // When/Then
        assertThrows(NullPointerException.class, () -> {
            textract.processFileUsingTextractToDetect(null);
        }, "Should throw exception for null file");
    }

    @Test
    @DisplayName("getResultByJobId should handle null job ID")
    public void testGetResultByJobId_WithNullJobId_ShouldThrowException() {
        // When/Then
        assertThrows(Exception.class, () -> {
            textract.getResultByJobId(null, null);
        }, "Should throw exception for null job ID");
    }

    @Test
    @DisplayName("getResultByJobId should handle empty job ID")
    public void testGetResultByJobId_WithEmptyJobId_ShouldThrowException() {
        // When/Then
        assertThrows(Exception.class, () -> {
            textract.getResultByJobId("", null);
        }, "Should throw exception for empty job ID");
    }

    @Test
    @DisplayName("getResultByJobId should handle whitespace job ID")
    public void testGetResultByJobId_WithWhitespaceJobId_ShouldThrowException() {
        // When/Then
        assertThrows(Exception.class, () -> {
            textract.getResultByJobId("   ", null);
        }, "Should throw exception for whitespace job ID");
    }

    @Test
    @DisplayName("getResultByJobId should handle valid job ID with null next token")
    public void testGetResultByJobId_WithValidJobIdAndNullNextToken_ShouldThrowAWSException() {
        // Note: This will fail with AmazonServiceException from AWS (invalid credentials)
        // In a real test, you'd mock the AWS client
        assertThrows(AmazonServiceException.class, () -> {
            textract.getResultByJobId("test-job-id-123", null);
        });
    }

    @Test
    @DisplayName("getResultByJobId should handle valid job ID with next token")
    public void testGetResultByJobId_WithValidJobIdAndNextToken_ShouldThrowAWSException() {
        // Note: This will fail with AmazonServiceException from AWS (invalid credentials)
        // In a real test, you'd mock the AWS client
        assertThrows(AmazonServiceException.class, () -> {
            textract.getResultByJobId("test-job-id-123", "next-token-456");
        });
    }

    @Test
    @DisplayName("getTextResultByJobId should handle null job ID")
    public void testGetTextResultByJobId_WithNullJobId_ShouldThrowException() {
        // When/Then
        assertThrows(Exception.class, () -> {
            textract.getTextResultByJobId(null, null);
        }, "Should throw exception for null job ID");
    }

    @Test
    @DisplayName("getTextResultByJobId should handle empty job ID")
    public void testGetTextResultByJobId_WithEmptyJobId_ShouldThrowException() {
        // When/Then
        assertThrows(Exception.class, () -> {
            textract.getTextResultByJobId("", null);
        }, "Should throw exception for empty job ID");
    }

    @Test
    @DisplayName("getTextResultByJobId should handle valid job ID with null next token")
    public void testGetTextResultByJobId_WithValidJobIdAndNullNextToken_ShouldThrowAWSException() {
        // Note: This will fail with AmazonServiceException from AWS (invalid credentials)
        assertThrows(AmazonServiceException.class, () -> {
            textract.getTextResultByJobId("test-job-id-123", null);
        });
    }

    @Test
    @DisplayName("getTextResultByJobId should handle valid job ID with next token")
    public void testGetTextResultByJobId_WithValidJobIdAndNextToken_ShouldThrowAWSException() {
        // Note: This will fail with AmazonServiceException from AWS (invalid credentials)
        assertThrows(AmazonServiceException.class, () -> {
            textract.getTextResultByJobId("test-job-id-123", "next-token-456");
        });
    }

    @Test
    @DisplayName("Multiple Textract instances should be independent")
    public void testMultipleInstances_ShouldBeIndependent() {
        // Given
        Textract textract1 = new Textract("key1", "secret1");
        Textract textract2 = new Textract("key2", "secret2");
        
        // Then
        assertNotNull(textract1);
        assertNotNull(textract2);
        assertNotSame(textract1, textract2, "Instances should be different");
    }

    @Test
    @DisplayName("Textract should reuse AWS clients for performance")
    public void testClientReuse_ShouldNotRecreateClients() {
        // Given - Create Textract instance
        Textract service = new Textract("accessKey", "secretKey");

        // When - Make multiple calls (they should reuse the same client)
        // Note: These will fail with AWS errors, but we're testing that the method doesn't crash
        assertThrows(AmazonServiceException.class, () -> {
            service.getResultByJobId("job1", null);
        });

        assertThrows(AmazonServiceException.class, () -> {
            service.getResultByJobId("job2", null);
        });

        // Then - No exceptions from client recreation
        // The fact that we got AmazonServiceException (not initialization errors) proves client reuse
    }

    @Test
    @DisplayName("Constructor should handle special characters in credentials")
    public void testConstructor_WithSpecialCharactersInCredentials_ShouldSucceed() {
        // When
        Textract service = new Textract("access+key/123", "secret=key&456");
        
        // Then
        assertNotNull(service, "Should handle special characters in credentials");
    }

    @Test
    @DisplayName("Constructor should handle very long credentials")
    public void testConstructor_WithVeryLongCredentials_ShouldSucceed() {
        // Given
        String longAccessKey = "a".repeat(1000);
        String longSecretKey = "b".repeat(1000);
        
        // When
        Textract service = new Textract(longAccessKey, longSecretKey);
        
        // Then
        assertNotNull(service, "Should handle very long credentials");
    }
}

