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

import app.krista.extensions.essentials.ocr.aws_textract.impl.util.JobStatus;
import app.krista.extensions.essentials.ocr.aws_textract.impl.util.TextractConstants;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Comprehensive test suite for JobStatus enum
 * Tests job status conversion, completion checking, and message retrieval
 */
public class JobStatusTest {

    @Test
    @DisplayName("from() should return SUCCEEDED for SUCCEEDED status")
    public void testFrom_WithSucceededStatus_ShouldReturnSucceeded() {
        // When
        JobStatus status = JobStatus.from(TextractConstants.SUCCEEDED);
        
        // Then
        assertEquals(JobStatus.SUCCEEDED, status, "Should return SUCCEEDED");
    }

    @Test
    @DisplayName("from() should return PARTIAL_SUCCESS for PARTIAL_SUCCESS status")
    public void testFrom_WithPartialSuccessStatus_ShouldReturnPartialSuccess() {
        // When
        JobStatus status = JobStatus.from(TextractConstants.PARTIAL_SUCCESS);
        
        // Then
        assertEquals(JobStatus.PARTIAL_SUCCESS, status, "Should return PARTIAL_SUCCESS");
    }

    @Test
    @DisplayName("from() should return IN_PROGRESS for IN_PROGRESS status")
    public void testFrom_WithInProgressStatus_ShouldReturnInProgress() {
        // When
        JobStatus status = JobStatus.from(TextractConstants.IN_PROGRESS);
        
        // Then
        assertEquals(JobStatus.IN_PROGRESS, status, "Should return IN_PROGRESS");
    }

    @Test
    @DisplayName("from() should return FAILED for unknown status")
    public void testFrom_WithUnknownStatus_ShouldReturnFailed() {
        // When
        JobStatus status = JobStatus.from("UNKNOWN_STATUS");
        
        // Then
        assertEquals(JobStatus.FAILED, status, "Should return FAILED for unknown status");
    }

    @Test
    @DisplayName("from() should return FAILED for null status")
    public void testFrom_WithNullStatus_ShouldReturnFailed() {
        // When
        JobStatus status = JobStatus.from(null);
        
        // Then
        assertEquals(JobStatus.FAILED, status, "Should return FAILED for null status");
    }

    @Test
    @DisplayName("from() should return FAILED for empty status")
    public void testFrom_WithEmptyStatus_ShouldReturnFailed() {
        // When
        JobStatus status = JobStatus.from("");
        
        // Then
        assertEquals(JobStatus.FAILED, status, "Should return FAILED for empty status");
    }

    @Test
    @DisplayName("from() should return FAILED for whitespace status")
    public void testFrom_WithWhitespaceStatus_ShouldReturnFailed() {
        // When
        JobStatus status = JobStatus.from("   ");
        
        // Then
        assertEquals(JobStatus.FAILED, status, "Should return FAILED for whitespace status");
    }

    @Test
    @DisplayName("from() should handle case-sensitive status strings")
    public void testFrom_WithLowercaseStatus_ShouldReturnFailed() {
        // When
        JobStatus status = JobStatus.from("succeeded");
        
        // Then
        assertEquals(JobStatus.FAILED, status, "Should be case-sensitive and return FAILED");
    }

    @Test
    @DisplayName("from() should handle mixed case status strings")
    public void testFrom_WithMixedCaseStatus_ShouldReturnFailed() {
        // When
        JobStatus status = JobStatus.from("Succeeded");
        
        // Then
        assertEquals(JobStatus.FAILED, status, "Should be case-sensitive and return FAILED");
    }

    @Test
    @DisplayName("isComplete() should return true for SUCCEEDED")
    public void testIsComplete_WithSucceeded_ShouldReturnTrue() {
        // Given
        JobStatus status = JobStatus.SUCCEEDED;
        
        // When
        boolean isComplete = status.isComplete();
        
        // Then
        assertTrue(isComplete, "SUCCEEDED should be complete");
    }

    @Test
    @DisplayName("isComplete() should return true for PARTIAL_SUCCESS")
    public void testIsComplete_WithPartialSuccess_ShouldReturnTrue() {
        // Given
        JobStatus status = JobStatus.PARTIAL_SUCCESS;
        
        // When
        boolean isComplete = status.isComplete();
        
        // Then
        assertTrue(isComplete, "PARTIAL_SUCCESS should be complete");
    }

    @Test
    @DisplayName("isComplete() should return false for IN_PROGRESS")
    public void testIsComplete_WithInProgress_ShouldReturnFalse() {
        // Given
        JobStatus status = JobStatus.IN_PROGRESS;
        
        // When
        boolean isComplete = status.isComplete();
        
        // Then
        assertFalse(isComplete, "IN_PROGRESS should not be complete");
    }

    @Test
    @DisplayName("isComplete() should return false for FAILED")
    public void testIsComplete_WithFailed_ShouldReturnFalse() {
        // Given
        JobStatus status = JobStatus.FAILED;
        
        // When
        boolean isComplete = status.isComplete();
        
        // Then
        assertFalse(isComplete, "FAILED should not be complete");
    }

    @Test
    @DisplayName("getMessage() should return correct message for SUCCEEDED")
    public void testGetMessage_WithSucceeded_ShouldReturnSucceededMessage() {
        // Given
        JobStatus status = JobStatus.SUCCEEDED;
        
        // When
        String message = status.getMessage();
        
        // Then
        assertEquals("SUCCEEDED", message, "Should return SUCCEEDED message");
    }

    @Test
    @DisplayName("getMessage() should return correct message for PARTIAL_SUCCESS")
    public void testGetMessage_WithPartialSuccess_ShouldReturnPartialSuccessMessage() {
        // Given
        JobStatus status = JobStatus.PARTIAL_SUCCESS;
        
        // When
        String message = status.getMessage();
        
        // Then
        assertEquals("PARTIAL_SUCCESS", message, "Should return PARTIAL_SUCCESS message");
    }

    @Test
    @DisplayName("getMessage() should return correct message for IN_PROGRESS")
    public void testGetMessage_WithInProgress_ShouldReturnInProgressMessage() {
        // Given
        JobStatus status = JobStatus.IN_PROGRESS;
        
        // When
        String message = status.getMessage();
        
        // Then
        assertEquals("IN_PROGRESS", message, "Should return IN_PROGRESS message");
    }

    @Test
    @DisplayName("getMessage() should return correct message for FAILED")
    public void testGetMessage_WithFailed_ShouldReturnFailedMessage() {
        // Given
        JobStatus status = JobStatus.FAILED;
        
        // When
        String message = status.getMessage();
        
        // Then
        assertEquals("FAILED", message, "Should return FAILED message");
    }

    @Test
    @DisplayName("All enum values should be accessible")
    public void testEnumValues_ShouldContainAllStatuses() {
        // When
        JobStatus[] values = JobStatus.values();
        
        // Then
        assertEquals(4, values.length, "Should have 4 enum values");
        assertTrue(contains(values, JobStatus.SUCCEEDED), "Should contain SUCCEEDED");
        assertTrue(contains(values, JobStatus.PARTIAL_SUCCESS), "Should contain PARTIAL_SUCCESS");
        assertTrue(contains(values, JobStatus.IN_PROGRESS), "Should contain IN_PROGRESS");
        assertTrue(contains(values, JobStatus.FAILED), "Should contain FAILED");
    }

    @Test
    @DisplayName("valueOf() should return correct enum for valid name")
    public void testValueOf_WithValidName_ShouldReturnEnum() {
        // When
        JobStatus status = JobStatus.valueOf("SUCCEEDED");
        
        // Then
        assertEquals(JobStatus.SUCCEEDED, status, "Should return SUCCEEDED enum");
    }

    @Test
    @DisplayName("valueOf() should throw exception for invalid name")
    public void testValueOf_WithInvalidName_ShouldThrowException() {
        // When/Then
        assertThrows(IllegalArgumentException.class, () -> {
            JobStatus.valueOf("INVALID_STATUS");
        }, "Should throw exception for invalid enum name");
    }

    @Test
    @DisplayName("valueOf() should throw exception for null name")
    public void testValueOf_WithNullName_ShouldThrowException() {
        // When/Then
        assertThrows(NullPointerException.class, () -> {
            JobStatus.valueOf(null);
        }, "Should throw exception for null enum name");
    }

    @Test
    @DisplayName("from() should handle FAILED status string")
    public void testFrom_WithFailedStatus_ShouldReturnFailed() {
        // When
        JobStatus status = JobStatus.from("FAILED");
        
        // Then
        assertEquals(JobStatus.FAILED, status, "Should return FAILED");
    }

    @Test
    @DisplayName("from() should handle status with leading/trailing spaces")
    public void testFrom_WithSpacesAroundStatus_ShouldReturnFailed() {
        // When
        JobStatus status = JobStatus.from("  SUCCEEDED  ");
        
        // Then
        assertEquals(JobStatus.FAILED, status, "Should not trim and return FAILED");
    }

    @Test
    @DisplayName("Enum comparison should work correctly")
    public void testEnumComparison_ShouldWorkCorrectly() {
        // Given
        JobStatus status1 = JobStatus.SUCCEEDED;
        JobStatus status2 = JobStatus.SUCCEEDED;
        JobStatus status3 = JobStatus.FAILED;
        
        // Then
        assertEquals(status1, status2, "Same enum values should be equal");
        assertNotEquals(status1, status3, "Different enum values should not be equal");
        assertSame(status1, status2, "Enum values should be same instance");
    }

    @Test
    @DisplayName("from() followed by isComplete() should work correctly for complete statuses")
    public void testFromAndIsComplete_WithCompleteStatus_ShouldReturnTrue() {
        // When
        JobStatus status1 = JobStatus.from(TextractConstants.SUCCEEDED);
        JobStatus status2 = JobStatus.from(TextractConstants.PARTIAL_SUCCESS);
        
        // Then
        assertTrue(status1.isComplete(), "SUCCEEDED should be complete");
        assertTrue(status2.isComplete(), "PARTIAL_SUCCESS should be complete");
    }

    @Test
    @DisplayName("from() followed by isComplete() should work correctly for incomplete statuses")
    public void testFromAndIsComplete_WithIncompleteStatus_ShouldReturnFalse() {
        // When
        JobStatus status1 = JobStatus.from(TextractConstants.IN_PROGRESS);
        JobStatus status2 = JobStatus.from("UNKNOWN");
        
        // Then
        assertFalse(status1.isComplete(), "IN_PROGRESS should not be complete");
        assertFalse(status2.isComplete(), "FAILED should not be complete");
    }

    @Test
    @DisplayName("from() followed by getMessage() should return correct message")
    public void testFromAndGetMessage_ShouldReturnCorrectMessage() {
        // When
        String message1 = JobStatus.from(TextractConstants.SUCCEEDED).getMessage();
        String message2 = JobStatus.from(TextractConstants.IN_PROGRESS).getMessage();
        String message3 = JobStatus.from("UNKNOWN").getMessage();
        
        // Then
        assertEquals("SUCCEEDED", message1);
        assertEquals("IN_PROGRESS", message2);
        assertEquals("FAILED", message3);
    }

    // Helper method
    private boolean contains(JobStatus[] values, JobStatus status) {
        for (JobStatus value : values) {
            if (value == status) {
                return true;
            }
        }
        return false;
    }
}

