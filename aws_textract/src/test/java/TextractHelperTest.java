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

import app.krista.extensions.essentials.ocr.aws_textract.impl.util.TextractConstants;
import app.krista.extensions.essentials.ocr.aws_textract.impl.util.TextractHelper;
import com.amazonaws.services.textract.model.Block;
import com.amazonaws.services.textract.model.BlockType;
import com.amazonaws.services.textract.model.BoundingBox;
import com.amazonaws.services.textract.model.Geometry;
import com.amazonaws.services.textract.model.GetDocumentTextDetectionResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.io.BufferedWriter;
import java.io.IOException;
import java.io.StringWriter;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Comprehensive test suite for TextractHelper utility class
 */
public class TextractHelperTest {

    private Map<String, Object> processedKeyValData;

    @BeforeEach
    public void setUp() {
        processedKeyValData = new LinkedHashMap<>();
    }

    private Block createBlock(String text, String blockType) {
        Block block = new Block();
        block.setText(text);
        block.setBlockType(blockType);
        
        Geometry geometry = new Geometry();
        BoundingBox boundingBox = new BoundingBox();
        boundingBox.setLeft(0.1f);
        boundingBox.setTop(0.2f);
        boundingBox.setWidth(0.3f);
        boundingBox.setHeight(0.4f);
        geometry.setBoundingBox(boundingBox);
        block.setGeometry(geometry);
        
        return block;
    }

    @Test
    @DisplayName("Remove unwanted unmapped values - no unmapped values")
    public void testRemoveUnwantedUnmappedValues_NoUnmappedValues_ReturnsOriginalMap() {
        // Given
        processedKeyValData.put("Name", "John Doe");
        processedKeyValData.put("Age", "30");
        processedKeyValData.put("City", "New York");
        
        // When
        Map<String, Object> result = TextractHelper.removeUnwantedUnmappedValues(processedKeyValData);
        
        // Then
        assertEquals(3, result.size());
        assertEquals("John Doe", result.get("Name"));
        assertEquals("30", result.get("Age"));
        assertEquals("New York", result.get("City"));
    }

    @Test
    @DisplayName("Remove unwanted unmapped values - with unmapped values that exist elsewhere")
    public void testRemoveUnwantedUnmappedValues_UnmappedValueExistsElsewhere_RemovesUnmapped() {
        // Given
        processedKeyValData.put("Name", "John Doe");
        processedKeyValData.put(TextractConstants.UNMAPPED + "1", "John Doe"); // Duplicate value
        processedKeyValData.put("Age", "30");
        
        // When
        Map<String, Object> result = TextractHelper.removeUnwantedUnmappedValues(processedKeyValData);
        
        // Then
        assertEquals(2, result.size());
        assertTrue(result.containsKey("Name"));
        assertTrue(result.containsKey("Age"));
        assertFalse(result.containsKey(TextractConstants.UNMAPPED + "1"));
    }

    @Test
    @DisplayName("Remove unwanted unmapped values - with unique unmapped values")
    public void testRemoveUnwantedUnmappedValues_UniqueUnmappedValues_KeepsUnmappedWithNewKey() {
        // Given
        processedKeyValData.put("Name", "John Doe");
        processedKeyValData.put(TextractConstants.UNMAPPED + "1", "Unique Value 1");
        processedKeyValData.put(TextractConstants.UNMAPPED + "2", "Unique Value 2");
        processedKeyValData.put("Age", "30");
        
        // When
        Map<String, Object> result = TextractHelper.removeUnwantedUnmappedValues(processedKeyValData);
        
        // Then
        assertEquals(4, result.size());
        assertTrue(result.containsKey("Name"));
        assertTrue(result.containsKey("Age"));
        assertTrue(result.containsKey(TextractConstants.UNMAPPED + "1"));
        assertTrue(result.containsKey(TextractConstants.UNMAPPED + "2"));
    }

    @Test
    @DisplayName("Remove unwanted unmapped values - empty map")
    public void testRemoveUnwantedUnmappedValues_EmptyMap_ReturnsEmptyMap() {
        // Given - empty map
        
        // When
        Map<String, Object> result = TextractHelper.removeUnwantedUnmappedValues(processedKeyValData);
        
        // Then
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("Remove unwanted unmapped values - only unmapped values")
    public void testRemoveUnwantedUnmappedValues_OnlyUnmappedValues_ReturnsUnmappedWithNewKeys() {
        // Given
        processedKeyValData.put(TextractConstants.UNMAPPED + "1", "Value 1");
        processedKeyValData.put(TextractConstants.UNMAPPED + "2", "Value 2");
        processedKeyValData.put(TextractConstants.UNMAPPED + "3", "Value 3");
        
        // When
        Map<String, Object> result = TextractHelper.removeUnwantedUnmappedValues(processedKeyValData);
        
        // Then
        assertEquals(3, result.size());
        assertTrue(result.containsKey(TextractConstants.UNMAPPED + "1"));
        assertTrue(result.containsKey(TextractConstants.UNMAPPED + "2"));
        assertTrue(result.containsKey(TextractConstants.UNMAPPED + "3"));
    }

    @Test
    @DisplayName("Write text block contents - with LINE blocks")
    public void testWriteTextBlockContents_WithLineBlocks_WritesText() throws IOException {
        // Given
        GetDocumentTextDetectionResult result = new GetDocumentTextDetectionResult();
        List<Block> blocks = new ArrayList<>();
        blocks.add(createBlock("First line of text", BlockType.LINE.toString()));
        blocks.add(createBlock("Second line of text", BlockType.LINE.toString()));
        blocks.add(createBlock("Word", BlockType.WORD.toString())); // Should be ignored
        blocks.add(createBlock("Third line of text", BlockType.LINE.toString()));
        result.setBlocks(blocks);
        
        StringWriter stringWriter = new StringWriter();
        BufferedWriter bufferedWriter = new BufferedWriter(stringWriter);
        
        // When
        TextractHelper.writeTextBlockContents(result, bufferedWriter);
        bufferedWriter.flush();
        
        // Then
        String output = stringWriter.toString();
        assertTrue(output.contains("First line of text"));
        assertTrue(output.contains("Second line of text"));
        assertTrue(output.contains("Third line of text"));
        assertFalse(output.contains("Word")); // WORD blocks should not be written
    }

    @Test
    @DisplayName("Write text block contents - with no LINE blocks")
    public void testWriteTextBlockContents_NoLineBlocks_WritesNothing() throws IOException {
        // Given
        GetDocumentTextDetectionResult result = new GetDocumentTextDetectionResult();
        List<Block> blocks = new ArrayList<>();
        blocks.add(createBlock("Word1", BlockType.WORD.toString()));
        blocks.add(createBlock("Word2", BlockType.WORD.toString()));
        result.setBlocks(blocks);
        
        StringWriter stringWriter = new StringWriter();
        BufferedWriter bufferedWriter = new BufferedWriter(stringWriter);
        
        // When
        TextractHelper.writeTextBlockContents(result, bufferedWriter);
        bufferedWriter.flush();
        
        // Then
        String output = stringWriter.toString();
        assertTrue(output.isEmpty() || output.trim().isEmpty());
    }

    @Test
    @DisplayName("Write text block contents - empty blocks list")
    public void testWriteTextBlockContents_EmptyBlocksList_WritesNothing() throws IOException {
        // Given
        GetDocumentTextDetectionResult result = new GetDocumentTextDetectionResult();
        result.setBlocks(new ArrayList<>());
        
        StringWriter stringWriter = new StringWriter();
        BufferedWriter bufferedWriter = new BufferedWriter(stringWriter);
        
        // When
        TextractHelper.writeTextBlockContents(result, bufferedWriter);
        bufferedWriter.flush();
        
        // Then
        String output = stringWriter.toString();
        assertTrue(output.isEmpty());
    }

    @Test
    @DisplayName("Get top coordinate from block")
    public void testGetTopCoordinate_ValidBlock_ReturnsCorrectValue() {
        // Given
        Block block = createBlock("Test", BlockType.LINE.toString());
        
        // When
        Float topCoordinate = TextractHelper.getTopCoordinate(block);
        
        // Then
        assertNotNull(topCoordinate);
        assertEquals(0.2f, topCoordinate, 0.001f);
    }

    @Test
    @DisplayName("Get left coordinate from block")
    public void testGetLeftCoordinate_ValidBlock_ReturnsCorrectValue() {
        // Given
        Block block = createBlock("Test", BlockType.LINE.toString());
        
        // When
        Float leftCoordinate = TextractHelper.getLeftCoordinate(block);
        
        // Then
        assertNotNull(leftCoordinate);
        assertEquals(0.1f, leftCoordinate, 0.001f);
    }

    @Test
    @DisplayName("Get width from block")
    public void testGetWidth_ValidBlock_ReturnsCorrectValue() {
        // Given
        Block block = createBlock("Test", BlockType.LINE.toString());
        
        // When
        Float width = TextractHelper.getWidth(block);
        
        // Then
        assertNotNull(width);
        assertEquals(0.3f, width, 0.001f);
    }

    @Test
    @DisplayName("Get height coordinate from block")
    public void testGetHeightCoordinate_ValidBlock_ReturnsCorrectValue() {
        // Given
        Block block = createBlock("Test", BlockType.LINE.toString());
        
        // When
        Float heightCoordinate = TextractHelper.getHeightCoordinate(block);
        
        // Then
        assertNotNull(heightCoordinate);
        assertEquals(0.4f, heightCoordinate, 0.001f);
    }

    @Test
    @DisplayName("Remove unwanted unmapped values - mixed scenario")
    public void testRemoveUnwantedUnmappedValues_MixedScenario_HandlesCorrectly() {
        // Given
        processedKeyValData.put("FirstName", "John");
        processedKeyValData.put("LastName", "Doe");
        processedKeyValData.put(TextractConstants.UNMAPPED + "1", "John"); // Duplicate
        processedKeyValData.put(TextractConstants.UNMAPPED + "2", "Unique");
        processedKeyValData.put(TextractConstants.UNMAPPED + "3", "Doe"); // Duplicate
        processedKeyValData.put("Age", "30");
        
        // When
        Map<String, Object> result = TextractHelper.removeUnwantedUnmappedValues(processedKeyValData);
        
        // Then
        assertTrue(result.containsKey("FirstName"));
        assertTrue(result.containsKey("LastName"));
        assertTrue(result.containsKey("Age"));
        assertTrue(result.containsKey(TextractConstants.UNMAPPED + "1")); // Unique value kept
        assertFalse(result.containsKey(TextractConstants.UNMAPPED + "2")); // Removed as it was duplicate
        assertFalse(result.containsKey(TextractConstants.UNMAPPED + "3")); // Removed as it was duplicate
    }

    @Test
    @DisplayName("Write text block contents - with null block type")
    public void testWriteTextBlockContents_WithNullBlockType_SkipsBlock() throws IOException {
        // Given
        GetDocumentTextDetectionResult result = new GetDocumentTextDetectionResult();
        List<Block> blocks = new ArrayList<>();
        
        Block blockWithNullType = new Block();
        blockWithNullType.setText("Text with null type");
        blockWithNullType.setBlockType(null);
        blocks.add(blockWithNullType);
        
        blocks.add(createBlock("Valid line", BlockType.LINE.toString()));
        result.setBlocks(blocks);
        
        StringWriter stringWriter = new StringWriter();
        BufferedWriter bufferedWriter = new BufferedWriter(stringWriter);
        
        // When
        TextractHelper.writeTextBlockContents(result, bufferedWriter);
        bufferedWriter.flush();
        
        // Then
        String output = stringWriter.toString();
        assertTrue(output.contains("Valid line"));
        assertFalse(output.contains("Text with null type"));
    }
}

