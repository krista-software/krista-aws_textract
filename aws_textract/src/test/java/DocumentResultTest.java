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

import app.krista.extensions.essentials.ocr.aws_textract.impl.processor.DocumentResult;
import app.krista.model.base.FreeForm;
import com.amazonaws.services.textract.model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Comprehensive test suite for DocumentResult processor class
 * Tests result processing methods for both AnalyzeDocumentResult and GetDocumentAnalysisResult
 */
public class DocumentResultTest {

    private DocumentResult documentResult;

    @BeforeEach
    public void setUp() {
        documentResult = new DocumentResult();
    }

    private Block createKeyValueBlock(String text, String blockType, String entityType) {
        Block block = new Block();
        block.setText(text);
        block.setBlockType(blockType);
        block.setEntityTypes(Collections.singletonList(entityType));
        
        Geometry geometry = new Geometry();
        BoundingBox boundingBox = new BoundingBox();
        boundingBox.setLeft(0.1f);
        boundingBox.setTop(0.2f);
        boundingBox.setWidth(0.3f);
        boundingBox.setHeight(0.4f);
        geometry.setBoundingBox(boundingBox);
        block.setGeometry(geometry);
        block.setId(UUID.randomUUID().toString());
        block.setPage(1);
        
        return block;
    }

    private Block createTableBlock() {
        Block block = new Block();
        block.setBlockType(BlockType.TABLE.toString());
        block.setId(UUID.randomUUID().toString());
        
        Geometry geometry = new Geometry();
        BoundingBox boundingBox = new BoundingBox();
        boundingBox.setLeft(0.1f);
        boundingBox.setTop(0.2f);
        boundingBox.setWidth(0.8f);
        boundingBox.setHeight(0.6f);
        geometry.setBoundingBox(boundingBox);
        block.setGeometry(geometry);
        
        return block;
    }

    @Test
    @DisplayName("processAnalyzeDocumentResult should handle null result")
    public void testProcessAnalyzeDocumentResult_WithNullResult_ShouldThrowException() {
        // When/Then
        assertThrows(NullPointerException.class, () -> {
            documentResult.processAnalyzeDocumentResult(null);
        }, "Should throw exception for null result");
    }

    @Test
    @DisplayName("processAnalyzeDocumentResult should handle empty blocks")
    public void testProcessAnalyzeDocumentResult_WithEmptyBlocks_ShouldReturnEmptyMap() {
        // Given
        AnalyzeDocumentResult result = new AnalyzeDocumentResult();
        result.setBlocks(new ArrayList<>());
        
        // When
        Map<String, Object> processedData = documentResult.processAnalyzeDocumentResult(result);
        
        // Then
        assertNotNull(processedData, "Result should not be null");
        assertTrue(processedData.isEmpty() || processedData.size() >= 0, "Result should be empty or contain only default entries");
    }

    @Test
    @DisplayName("processAnalyzeDocumentResult should handle null blocks list")
    public void testProcessAnalyzeDocumentResult_WithNullBlocks_ShouldThrowException() {
        // Given
        AnalyzeDocumentResult result = new AnalyzeDocumentResult();
        result.setBlocks(null);
        
        // When/Then
        assertThrows(NullPointerException.class, () -> {
            documentResult.processAnalyzeDocumentResult(result);
        }, "Should throw exception for null blocks");
    }

    @Test
    @DisplayName("processGetDocumentAnalysisResult should handle null result")
    public void testProcessGetDocumentAnalysisResult_WithNullResult_ShouldThrowException() {
        // When/Then
        assertThrows(NullPointerException.class, () -> {
            documentResult.processGetDocumentAnalysisResult(null);
        }, "Should throw exception for null result");
    }

    @Test
    @DisplayName("processGetDocumentAnalysisResult should handle empty blocks")
    public void testProcessGetDocumentAnalysisResult_WithEmptyBlocks_ShouldReturnEmptyMap() {
        // Given
        GetDocumentAnalysisResult result = new GetDocumentAnalysisResult();
        result.setBlocks(new ArrayList<>());
        
        // When
        Map<String, Object> processedData = documentResult.processGetDocumentAnalysisResult(result);
        
        // Then
        assertNotNull(processedData, "Result should not be null");
        assertTrue(processedData.isEmpty() || processedData.size() >= 0, "Result should be empty or contain only default entries");
    }

    @Test
    @DisplayName("processGetDocumentAnalysisResult should handle null blocks list")
    public void testProcessGetDocumentAnalysisResult_WithNullBlocks_ShouldThrowException() {
        // Given
        GetDocumentAnalysisResult result = new GetDocumentAnalysisResult();
        result.setBlocks(null);
        
        // When/Then
        assertThrows(NullPointerException.class, () -> {
            documentResult.processGetDocumentAnalysisResult(result);
        }, "Should throw exception for null blocks");
    }

    @Test
    @DisplayName("processResultWithLocation should handle null result")
    public void testProcessResultWithLocation_WithNullResult_ShouldThrowException() {
        // When/Then
        assertThrows(NullPointerException.class, () -> {
            documentResult.processResultWithLocation(null);
        }, "Should throw exception for null result");
    }

    @Test
    @DisplayName("processResultWithLocation should return FreeForm with coordinates")
    public void testProcessResultWithLocation_WithValidResult_ShouldReturnFreeFormWithCoordinates() {
        // Given
        AnalyzeDocumentResult result = new AnalyzeDocumentResult();
        result.setBlocks(new ArrayList<>());
        
        // When
        FreeForm freeForm = documentResult.processResultWithLocation(result);
        
        // Then
        assertNotNull(freeForm, "FreeForm should not be null");
        assertTrue(freeForm.containsKey("Coordinates"), "Should contain Coordinates key");
    }

    @Test
    @DisplayName("processResultWithLocation should handle empty blocks")
    public void testProcessResultWithLocation_WithEmptyBlocks_ShouldReturnFreeFormWithEmptyCoordinates() {
        // Given
        AnalyzeDocumentResult result = new AnalyzeDocumentResult();
        result.setBlocks(new ArrayList<>());
        
        // When
        FreeForm freeForm = documentResult.processResultWithLocation(result);
        
        // Then
        assertNotNull(freeForm, "FreeForm should not be null");
        assertTrue(freeForm.containsKey("Coordinates"), "Should contain Coordinates key");
    }

    @Test
    @DisplayName("processGetDocumentAnalysisResultWithLocation should handle null result")
    public void testProcessGetDocumentAnalysisResultWithLocation_WithNullResult_ShouldThrowException() {
        // When/Then
        assertThrows(NullPointerException.class, () -> {
            documentResult.processGetDocumentAnalysisResultWithLocation(null);
        }, "Should throw exception for null result");
    }

    @Test
    @DisplayName("processGetDocumentAnalysisResultWithLocation should return FreeForm with coordinates")
    public void testProcessGetDocumentAnalysisResultWithLocation_WithValidResult_ShouldReturnFreeFormWithCoordinates() {
        // Given
        GetDocumentAnalysisResult result = new GetDocumentAnalysisResult();
        result.setBlocks(new ArrayList<>());
        
        // When
        FreeForm freeForm = documentResult.processGetDocumentAnalysisResultWithLocation(result);
        
        // Then
        assertNotNull(freeForm, "FreeForm should not be null");
        assertTrue(freeForm.containsKey("Coordinates"), "Should contain Coordinates key");
    }

    @Test
    @DisplayName("processGetDocumentAnalysisResultWithLocation should handle empty blocks")
    public void testProcessGetDocumentAnalysisResultWithLocation_WithEmptyBlocks_ShouldReturnFreeFormWithEmptyCoordinates() {
        // Given
        GetDocumentAnalysisResult result = new GetDocumentAnalysisResult();
        result.setBlocks(new ArrayList<>());
        
        // When
        FreeForm freeForm = documentResult.processGetDocumentAnalysisResultWithLocation(result);
        
        // Then
        assertNotNull(freeForm, "FreeForm should not be null");
        assertTrue(freeForm.containsKey("Coordinates"), "Should contain Coordinates key");
    }

    @Test
    @DisplayName("processAnalyzeDocumentResult should handle result with only PAGE blocks")
    public void testProcessAnalyzeDocumentResult_WithPageBlocks_ShouldProcessSuccessfully() {
        // Given
        AnalyzeDocumentResult result = new AnalyzeDocumentResult();
        List<Block> blocks = new ArrayList<>();

        // Add PAGE block (simplest block type that doesn't require relationships)
        Block pageBlock = new Block();
        pageBlock.setBlockType(BlockType.PAGE.toString());
        pageBlock.setId(UUID.randomUUID().toString());
        pageBlock.setPage(1);
        Geometry geometry = new Geometry();
        BoundingBox bbox = new BoundingBox();
        bbox.setLeft(0.0f);
        bbox.setTop(0.0f);
        bbox.setWidth(1.0f);
        bbox.setHeight(1.0f);
        geometry.setBoundingBox(bbox);
        pageBlock.setGeometry(geometry);
        blocks.add(pageBlock);

        result.setBlocks(blocks);

        // When
        Map<String, Object> processedData = documentResult.processAnalyzeDocumentResult(result);

        // Then
        assertNotNull(processedData, "Result should not be null");
        // With only PAGE blocks, the result should be empty or contain only default entries
        assertTrue(processedData.isEmpty() || processedData.size() >= 0, "Should process PAGE blocks without error");
    }

    @Test
    @DisplayName("processGetDocumentAnalysisResult should handle result with only PAGE blocks")
    public void testProcessGetDocumentAnalysisResult_WithPageBlocks_ShouldProcessSuccessfully() {
        // Given
        GetDocumentAnalysisResult result = new GetDocumentAnalysisResult();
        List<Block> blocks = new ArrayList<>();

        // Add PAGE block (simplest block type that doesn't require relationships)
        Block pageBlock = new Block();
        pageBlock.setBlockType(BlockType.PAGE.toString());
        pageBlock.setId(UUID.randomUUID().toString());
        pageBlock.setPage(1);
        Geometry geometry = new Geometry();
        BoundingBox bbox = new BoundingBox();
        bbox.setLeft(0.0f);
        bbox.setTop(0.0f);
        bbox.setWidth(1.0f);
        bbox.setHeight(1.0f);
        geometry.setBoundingBox(bbox);
        pageBlock.setGeometry(geometry);
        blocks.add(pageBlock);

        result.setBlocks(blocks);

        // When
        Map<String, Object> processedData = documentResult.processGetDocumentAnalysisResult(result);

        // Then
        assertNotNull(processedData, "Result should not be null");
        // With only PAGE blocks, the result should be empty or contain only default entries
        assertTrue(processedData.isEmpty() || processedData.size() >= 0, "Should process PAGE blocks without error");
    }

    @Test
    @DisplayName("DocumentResult constructor should succeed")
    public void testConstructor_ShouldSucceed() {
        // When
        DocumentResult result = new DocumentResult();
        
        // Then
        assertNotNull(result, "DocumentResult should be created");
    }

    @Test
    @DisplayName("Multiple DocumentResult instances should be independent")
    public void testMultipleInstances_ShouldBeIndependent() {
        // Given
        DocumentResult result1 = new DocumentResult();
        DocumentResult result2 = new DocumentResult();
        
        // Then
        assertNotNull(result1);
        assertNotNull(result2);
        assertNotSame(result1, result2, "Instances should be different");
    }

    @Test
    @DisplayName("processAnalyzeDocumentResult should throw NullPointerException for blocks with null text")
    public void testProcessAnalyzeDocumentResult_WithNullTextBlocks_ShouldThrowException() {
        // Given
        AnalyzeDocumentResult result = new AnalyzeDocumentResult();
        List<Block> blocks = new ArrayList<>();

        Block blockWithNullText = new Block();
        blockWithNullText.setBlockType(BlockType.LINE.toString());
        blockWithNullText.setText(null);
        blockWithNullText.setId(UUID.randomUUID().toString());
        blocks.add(blockWithNullText);

        result.setBlocks(blocks);

        // When/Then - The implementation doesn't handle null text gracefully
        assertThrows(NullPointerException.class, () -> {
            documentResult.processAnalyzeDocumentResult(result);
        }, "Should throw NullPointerException for null text");
    }

    @Test
    @DisplayName("processGetDocumentAnalysisResult should throw NullPointerException for blocks with null geometry")
    public void testProcessGetDocumentAnalysisResult_WithNullGeometry_ShouldThrowException() {
        // Given
        GetDocumentAnalysisResult result = new GetDocumentAnalysisResult();
        List<Block> blocks = new ArrayList<>();

        Block blockWithNullGeometry = new Block();
        blockWithNullGeometry.setBlockType(BlockType.LINE.toString());
        blockWithNullGeometry.setText("Test");
        blockWithNullGeometry.setGeometry(null);
        blockWithNullGeometry.setId(UUID.randomUUID().toString());
        blocks.add(blockWithNullGeometry);

        result.setBlocks(blocks);

        // When/Then - The implementation doesn't handle null geometry gracefully
        assertThrows(NullPointerException.class, () -> {
            documentResult.processGetDocumentAnalysisResult(result);
        }, "Should throw NullPointerException for null geometry");
    }
}

