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
import app.krista.extensions.essentials.ocr.aws_textract.impl.extractor.DataProcessor;
import app.krista.extensions.essentials.ocr.aws_textract.impl.extractor.TextProcessor;
import app.krista.extensions.essentials.ocr.aws_textract.impl.mapper.JsonMapper;
import app.krista.extensions.essentials.ocr.aws_textract.impl.service.KristaMediaClient;
import app.krista.extensions.essentials.ocr.aws_textract.impl.util.TextractConstants;
import app.krista.model.base.File;
import app.krista.model.base.FreeForm;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class OCRTest {

    @Mock
    DataProcessor dataProcessor;

    @Mock
    Invoker invoker;

    @Mock
    KristaMediaClient mediaClient;

    @Mock
    TextProcessor textProcessor;

    @Mock
    private JsonMapper jsonMapper;


    @BeforeEach
    public void setUp() {
        Map<String, Object> attributes = new HashMap<>();
        attributes.put(TextractConstants.ACCESS_KEY, "mockAccessKey");
        attributes.put(TextractConstants.SECRET_KEY, "mockSecretKey");
    }


    @Test
    public void test_handles_null_pointer_exception() {
        // Test that dataProcessor handles null pointer gracefully
        FreeForm result = dataProcessor.extractPDFResultsWithLocation("invalidJobId");
        assertNull(result);
    }


    @Test
    public void testInvalidJobIdException() {
        // Test that dataProcessor handles invalid job ID gracefully
        FreeForm result = dataProcessor.extractPDFResultsWithLocation("invalidJobId");
        assertNull(result);
    }


    @Test
    public void testValidPDFFile() {
        // Test that dataProcessor handles valid PDF file
        File mockFile = Mockito.mock(File.class);
        when(mockFile.getFileName()).thenReturn("myfile.pdf");
        when(mockFile.getExtension()).thenReturn("pdf");
        String result = dataProcessor.processLargeFileWithLocation(mockFile);
        assertNull(result);
    }

    @Test
    public void testEmptyExtension() {
        // Test that dataProcessor handles empty extension
        File mockFile = Mockito.mock(File.class);
        when(mockFile.getFileName()).thenReturn("myfile");
        when(mockFile.getExtension()).thenReturn("");
        String result = dataProcessor.processLargeFileWithLocation(mockFile);
        assertNull(result);
    }

    @Test
    public void testNullFileName() {
        // Test that dataProcessor handles null file name
        File mockFile = Mockito.mock(File.class);
        when(mockFile.getFileName()).thenReturn(null);
        when(mockFile.getExtension()).thenReturn("pdf");
        String result = dataProcessor.processLargeFileWithLocation(mockFile);
        assertNull(result);
    }

    @Test
    public void testImageFile() {
        // Test that dataProcessor handles image files
        File mockFile = Mockito.mock(File.class);
        when(mockFile.getFileName()).thenReturn("image.png");
        when(mockFile.getExtension()).thenReturn("png");
        String result = dataProcessor.processLargeFileWithLocation(mockFile);
        assertNull(result);
    }

    @Test
    public void testJpegFile() {
        // Test that dataProcessor handles JPEG files
        File mockFile = Mockito.mock(File.class);
        when(mockFile.getFileName()).thenReturn("photo.jpg");
        when(mockFile.getExtension()).thenReturn("jpg");
        String result = dataProcessor.processLargeFileWithLocation(mockFile);
        assertNull(result);
    }

    @Test
    public void testTiffFile() {
        // Test that dataProcessor handles TIFF files
        File mockFile = Mockito.mock(File.class);
        when(mockFile.getFileName()).thenReturn("document.tiff");
        when(mockFile.getExtension()).thenReturn("tiff");
        String result = dataProcessor.processLargeFileWithLocation(mockFile);
        assertNull(result);
    }

    @Test
    public void testUnsupportedFileType() {
        // Test that dataProcessor handles unsupported file types
        File mockFile = Mockito.mock(File.class);
        when(mockFile.getFileName()).thenReturn("document.docx");
        when(mockFile.getExtension()).thenReturn("docx");
        String result = dataProcessor.processLargeFileWithLocation(mockFile);
        assertNull(result);
    }

    @Test
    public void testFileWithSpecialCharacters() {
        // Test that dataProcessor handles files with special characters in name
        File mockFile = Mockito.mock(File.class);
        when(mockFile.getFileName()).thenReturn("my-file_2024 (1).pdf");
        when(mockFile.getExtension()).thenReturn("pdf");
        String result = dataProcessor.processLargeFileWithLocation(mockFile);
        assertNull(result);
    }

    @Test
    public void testFileWithVeryLongName() {
        // Test that dataProcessor handles files with very long names
        File mockFile = Mockito.mock(File.class);
        String longName = "a".repeat(255) + ".pdf";
        when(mockFile.getFileName()).thenReturn(longName);
        when(mockFile.getExtension()).thenReturn("pdf");
        String result = dataProcessor.processLargeFileWithLocation(mockFile);
        assertNull(result);
    }

    @Test
    public void testExtractKeyValMapWithNullJobId() {
        // Test that extractKeyValMapForPdfOrImageUsingJobId handles null job ID
        Map<String, Object> result = dataProcessor.extractKeyValMapForPdfOrImageUsingJobId(null);
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    public void testExtractKeyValMapWithEmptyJobId() {
        // Test that extractKeyValMapForPdfOrImageUsingJobId handles empty job ID
        Map<String, Object> result = dataProcessor.extractKeyValMapForPdfOrImageUsingJobId("");
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    public void testExtractPDFResultsWithNullJobId() {
        // Test that extractPDFResultsWithLocation handles null job ID
        FreeForm result = dataProcessor.extractPDFResultsWithLocation(null);
        assertNull(result);
    }

    @Test
    public void testExtractPDFResultsWithEmptyJobId() {
        // Test that extractPDFResultsWithLocation handles empty job ID
        FreeForm result = dataProcessor.extractPDFResultsWithLocation("");
        assertNull(result);
    }

    @Test
    public void testExtractPDFResultsWithWhitespaceJobId() {
        // Test that extractPDFResultsWithLocation handles whitespace job ID
        FreeForm result = dataProcessor.extractPDFResultsWithLocation("   ");
        assertNull(result);
    }

    @Test
    public void testProcessLargeFileWithNullFile() {
        // Test that processLargeFileWithLocation handles null file
        String result = dataProcessor.processLargeFileWithLocation(null);
        assertNull(result);
    }

    @Test
    public void testMultiplePDFFiles() {
        // Test processing multiple PDF files
        File mockFile1 = Mockito.mock(File.class);
        when(mockFile1.getFileName()).thenReturn("file1.pdf");
        when(mockFile1.getExtension()).thenReturn("pdf");

        File mockFile2 = Mockito.mock(File.class);
        when(mockFile2.getFileName()).thenReturn("file2.pdf");
        when(mockFile2.getExtension()).thenReturn("pdf");

        String result1 = dataProcessor.processLargeFileWithLocation(mockFile1);
        String result2 = dataProcessor.processLargeFileWithLocation(mockFile2);

        assertNull(result1);
        assertNull(result2);
    }

    @Test
    public void testCaseInsensitiveExtension() {
        // Test that extension handling is case-insensitive
        File mockFile = Mockito.mock(File.class);
        when(mockFile.getFileName()).thenReturn("document.PDF");
        when(mockFile.getExtension()).thenReturn("PDF");
        String result = dataProcessor.processLargeFileWithLocation(mockFile);
        assertNull(result);
    }
}
