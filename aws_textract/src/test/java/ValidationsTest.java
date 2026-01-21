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

import app.krista.extensions.essentials.ocr.aws_textract.impl.util.Validations;
import com.amazonaws.services.textract.model.Block;
import com.amazonaws.services.textract.model.BoundingBox;
import com.amazonaws.services.textract.model.Geometry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Comprehensive test suite for Validations utility class
 */
public class ValidationsTest {

    private List<BoundingBox> tableCoordinates;
    private Block testBlock;

    @BeforeEach
    public void setUp() {
        tableCoordinates = new ArrayList<>();
    }

    private Block createBlock(float left, float top, float width, float height) {
        Block block = new Block();
        Geometry geometry = new Geometry();
        BoundingBox boundingBox = new BoundingBox();
        
        boundingBox.setLeft(left);
        boundingBox.setTop(top);
        boundingBox.setWidth(width);
        boundingBox.setHeight(height);
        
        geometry.setBoundingBox(boundingBox);
        block.setGeometry(geometry);
        
        return block;
    }

    private BoundingBox createBoundingBox(float left, float top, float width, float height) {
        BoundingBox box = new BoundingBox();
        box.setLeft(left);
        box.setTop(top);
        box.setWidth(width);
        box.setHeight(height);
        return box;
    }

    @Test
    @DisplayName("Block completely inside table should return true")
    public void testIsTablePart_BlockCompletelyInsideTable_ReturnsTrue() {
        // Given - Table from (0.1, 0.1) to (0.9, 0.9)
        tableCoordinates.add(createBoundingBox(0.1f, 0.1f, 0.8f, 0.8f));
        
        // Block from (0.2, 0.2) to (0.4, 0.4) - completely inside
        Block block = createBlock(0.2f, 0.2f, 0.2f, 0.2f);
        
        // When
        boolean result = Validations.isTablePart(block, tableCoordinates);
        
        // Then
        assertTrue(result, "Block completely inside table should be identified as table part");
    }

    @Test
    @DisplayName("Block completely outside table should return false")
    public void testIsTablePart_BlockCompletelyOutsideTable_ReturnsFalse() {
        // Given - Table from (0.1, 0.1) to (0.5, 0.5)
        tableCoordinates.add(createBoundingBox(0.1f, 0.1f, 0.4f, 0.4f));
        
        // Block from (0.6, 0.6) to (0.8, 0.8) - completely outside
        Block block = createBlock(0.6f, 0.6f, 0.2f, 0.2f);
        
        // When
        boolean result = Validations.isTablePart(block, tableCoordinates);
        
        // Then
        assertFalse(result, "Block completely outside table should not be identified as table part");
    }

    @Test
    @DisplayName("Block at exact table boundaries should return true")
    public void testIsTablePart_BlockAtExactTableBoundaries_ReturnsTrue() {
        // Given - Table from (0.1, 0.1) to (0.5, 0.5)
        tableCoordinates.add(createBoundingBox(0.1f, 0.1f, 0.4f, 0.4f));
        
        // Block exactly matching table boundaries
        Block block = createBlock(0.1f, 0.1f, 0.4f, 0.4f);
        
        // When
        boolean result = Validations.isTablePart(block, tableCoordinates);
        
        // Then
        assertTrue(result, "Block at exact table boundaries should be identified as table part");
    }

    @Test
    @DisplayName("Block partially overlapping table should return false")
    public void testIsTablePart_BlockPartiallyOverlappingTable_ReturnsFalse() {
        // Given - Table from (0.1, 0.1) to (0.5, 0.5)
        tableCoordinates.add(createBoundingBox(0.1f, 0.1f, 0.4f, 0.4f));
        
        // Block from (0.4, 0.4) to (0.7, 0.7) - partially overlapping
        Block block = createBlock(0.4f, 0.4f, 0.3f, 0.3f);
        
        // When
        boolean result = Validations.isTablePart(block, tableCoordinates);
        
        // Then
        assertFalse(result, "Block partially overlapping table should not be identified as table part");
    }

    @Test
    @DisplayName("Block with empty table coordinates list should return false")
    public void testIsTablePart_EmptyTableCoordinatesList_ReturnsFalse() {
        // Given - Empty table coordinates list
        List<BoundingBox> emptyList = new ArrayList<>();
        Block block = createBlock(0.2f, 0.2f, 0.2f, 0.2f);
        
        // When
        boolean result = Validations.isTablePart(block, emptyList);
        
        // Then
        assertFalse(result, "Block with empty table coordinates should return false");
    }

    @Test
    @DisplayName("Block inside one of multiple tables should return true")
    public void testIsTablePart_BlockInsideOneOfMultipleTables_ReturnsTrue() {
        // Given - Multiple tables
        tableCoordinates.add(createBoundingBox(0.1f, 0.1f, 0.3f, 0.3f)); // Table 1
        tableCoordinates.add(createBoundingBox(0.5f, 0.5f, 0.4f, 0.4f)); // Table 2
        
        // Block inside Table 2
        Block block = createBlock(0.6f, 0.6f, 0.2f, 0.2f);
        
        // When
        boolean result = Validations.isTablePart(block, tableCoordinates);
        
        // Then
        assertTrue(result, "Block inside one of multiple tables should be identified as table part");
    }

    @Test
    @DisplayName("Block outside all multiple tables should return false")
    public void testIsTablePart_BlockOutsideAllMultipleTables_ReturnsFalse() {
        // Given - Multiple tables
        tableCoordinates.add(createBoundingBox(0.1f, 0.1f, 0.2f, 0.2f)); // Table 1
        tableCoordinates.add(createBoundingBox(0.5f, 0.5f, 0.2f, 0.2f)); // Table 2
        
        // Block outside all tables
        Block block = createBlock(0.8f, 0.8f, 0.1f, 0.1f);
        
        // When
        boolean result = Validations.isTablePart(block, tableCoordinates);
        
        // Then
        assertFalse(result, "Block outside all tables should not be identified as table part");
    }

    @Test
    @DisplayName("Block at top-left corner of table should return true")
    public void testIsTablePart_BlockAtTopLeftCorner_ReturnsTrue() {
        // Given - Table from (0.1, 0.1) to (0.5, 0.5)
        tableCoordinates.add(createBoundingBox(0.1f, 0.1f, 0.4f, 0.4f));
        
        // Small block at top-left corner
        Block block = createBlock(0.1f, 0.1f, 0.05f, 0.05f);
        
        // When
        boolean result = Validations.isTablePart(block, tableCoordinates);
        
        // Then
        assertTrue(result, "Block at top-left corner should be identified as table part");
    }

    @Test
    @DisplayName("Block at bottom-right corner of table should return true")
    public void testIsTablePart_BlockAtBottomRightCorner_ReturnsTrue() {
        // Given - Table from (0.1, 0.1) to (0.5, 0.5)
        tableCoordinates.add(createBoundingBox(0.1f, 0.1f, 0.4f, 0.4f));
        
        // Small block at bottom-right corner (0.45, 0.45) to (0.5, 0.5)
        Block block = createBlock(0.45f, 0.45f, 0.05f, 0.05f);
        
        // When
        boolean result = Validations.isTablePart(block, tableCoordinates);
        
        // Then
        assertTrue(result, "Block at bottom-right corner should be identified as table part");
    }

    @Test
    @DisplayName("Block with zero dimensions inside table should return true")
    public void testIsTablePart_BlockWithZeroDimensions_ReturnsTrue() {
        // Given - Table from (0.1, 0.1) to (0.5, 0.5)
        tableCoordinates.add(createBoundingBox(0.1f, 0.1f, 0.4f, 0.4f));
        
        // Point block (zero dimensions) inside table
        Block block = createBlock(0.3f, 0.3f, 0.0f, 0.0f);
        
        // When
        boolean result = Validations.isTablePart(block, tableCoordinates);
        
        // Then
        assertTrue(result, "Block with zero dimensions inside table should be identified as table part");
    }

    @Test
    @DisplayName("Block just outside left edge of table should return false")
    public void testIsTablePart_BlockJustOutsideLeftEdge_ReturnsFalse() {
        // Given - Table from (0.2, 0.2) to (0.6, 0.6)
        tableCoordinates.add(createBoundingBox(0.2f, 0.2f, 0.4f, 0.4f));
        
        // Block from (0.1, 0.3) to (0.25, 0.4) - extends beyond left edge
        Block block = createBlock(0.1f, 0.3f, 0.15f, 0.1f);
        
        // When
        boolean result = Validations.isTablePart(block, tableCoordinates);
        
        // Then
        assertFalse(result, "Block extending beyond left edge should not be identified as table part");
    }

    @Test
    @DisplayName("Block just outside right edge of table should return false")
    public void testIsTablePart_BlockJustOutsideRightEdge_ReturnsFalse() {
        // Given - Table from (0.2, 0.2) to (0.6, 0.6)
        tableCoordinates.add(createBoundingBox(0.2f, 0.2f, 0.4f, 0.4f));
        
        // Block from (0.55, 0.3) to (0.7, 0.4) - extends beyond right edge
        Block block = createBlock(0.55f, 0.3f, 0.15f, 0.1f);
        
        // When
        boolean result = Validations.isTablePart(block, tableCoordinates);
        
        // Then
        assertFalse(result, "Block extending beyond right edge should not be identified as table part");
    }

    @Test
    @DisplayName("Block just outside top edge of table should return false")
    public void testIsTablePart_BlockJustOutsideTopEdge_ReturnsFalse() {
        // Given - Table from (0.2, 0.2) to (0.6, 0.6)
        tableCoordinates.add(createBoundingBox(0.2f, 0.2f, 0.4f, 0.4f));
        
        // Block from (0.3, 0.1) to (0.4, 0.25) - extends beyond top edge
        Block block = createBlock(0.3f, 0.1f, 0.1f, 0.15f);
        
        // When
        boolean result = Validations.isTablePart(block, tableCoordinates);
        
        // Then
        assertFalse(result, "Block extending beyond top edge should not be identified as table part");
    }

    @Test
    @DisplayName("Block just outside bottom edge of table should return false")
    public void testIsTablePart_BlockJustOutsideBottomEdge_ReturnsFalse() {
        // Given - Table from (0.2, 0.2) to (0.6, 0.6)
        tableCoordinates.add(createBoundingBox(0.2f, 0.2f, 0.4f, 0.4f));
        
        // Block from (0.3, 0.55) to (0.4, 0.7) - extends beyond bottom edge
        Block block = createBlock(0.3f, 0.55f, 0.1f, 0.15f);
        
        // When
        boolean result = Validations.isTablePart(block, tableCoordinates);
        
        // Then
        assertFalse(result, "Block extending beyond bottom edge should not be identified as table part");
    }

    @Test
    @DisplayName("Very small block inside large table should return true")
    public void testIsTablePart_VerySmallBlockInsideLargeTable_ReturnsTrue() {
        // Given - Large table from (0.0, 0.0) to (1.0, 1.0)
        tableCoordinates.add(createBoundingBox(0.0f, 0.0f, 1.0f, 1.0f));
        
        // Very small block
        Block block = createBlock(0.5f, 0.5f, 0.001f, 0.001f);
        
        // When
        boolean result = Validations.isTablePart(block, tableCoordinates);
        
        // Then
        assertTrue(result, "Very small block inside large table should be identified as table part");
    }
}

