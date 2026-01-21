# Process File For Location

## Overview

Processes a single document file to extract key-value pairs, tables, and form data with bounding box coordinates using AWS Textract's synchronous analysis. This provides the same functionality as Process File but includes location data for each extracted element.

## Request Details

- **Area**: OCR
- **Type**: CHANGE_SYSTEM
- **Retry Support**: ❌ No (synchronous processing)

## Input Parameters

| Parameter Name | Type | Required | Description | Example |
|----------------|------|----------|-------------|---------|
| File | File | Yes | Document file to process for OCR extraction with location data | document.pdf, form.png |

### Parameter Details

#### File
- **Supported Formats**: PNG, JPG, JPEG, PDF
- **Maximum File Size**: 10 MB for synchronous processing
- **Unsupported Formats**: DOCX files will result in an error
- **Content Types**: Forms, invoices, receipts, identity documents, tables
- **Location Data**: Returns bounding box coordinates for all extracted elements

## Output Parameters

| Parameter Name | Type | Description |
|----------------|------|-------------|
| Data | FreeForm | Extracted key-value pairs, tables, and location coordinates |

### Output Structure

The Data contains:
- **Key-Value Pairs**: Form fields and their extracted values with coordinates
- **Tables**: Structured table data with cell-level location information
- **Text Blocks**: Raw text content with bounding box coordinates
- **Confidence Scores**: Accuracy confidence for each extracted element
- **Bounding Boxes**: X, Y coordinates and dimensions for each element

#### Location Data Format
```json
{
  "keyValuePairs": {
    "Invoice Number": {
      "value": "INV-2024-001",
      "confidence": 0.95,
      "boundingBox": {
        "left": 0.1,
        "top": 0.2,
        "width": 0.15,
        "height": 0.03
      }
    }
  }
}
```

## Validation Rules

| Validation | Error Message | Resolution |
|------------|---------------|------------|
| File format check | "Document format not supported" | Use supported formats: PNG, JPG, JPEG, PDF |
| File size limit | "File too large for synchronous processing" | Use Process Large File With Location for larger documents |
| File content validation | "Missing Input File." | Ensure a valid file is provided |
| DOCX format check | "Document format not supported" | Convert DOCX to PDF or use supported formats |

## Error Handling

### Input Errors (INPUT_ERROR)
**Cause**: Invalid file format or missing file  
**Error Messages**:
- "Document format not supported"
- "Missing Input File."

**Resolution**: 
1. Verify file format is PNG, JPG, JPEG, or PDF
2. Ensure file is not corrupted
3. Check file size is under 10 MB

### Logic Errors (LOGIC_ERROR)
**Cause**: Document processing issues  
**Common Scenarios**:
- Empty or blank documents
- Corrupted file content
- Unsupported document structure

**Resolution**:
1. Verify document contains readable content
2. Try with a different document format
3. Ensure document is not password-protected

### System Errors (SYSTEM_ERROR)
**Cause**: AWS Textract service issues  
**Common Scenarios**:
- AWS service unavailability
- Network connectivity issues
- Authentication failures

**Resolution**:
1. Check AWS service status
2. Verify network connectivity
3. Validate AWS credentials

## Usage Examples

### Example 1: Processing Form with Location Data

**Input**:
```
File: "application_form.png"
```

**Output**:
```json
{
  "keyValuePairs": {
    "Name": {
      "value": "John Smith",
      "confidence": 0.98,
      "boundingBox": {
        "left": 0.2,
        "top": 0.1,
        "width": 0.25,
        "height": 0.04
      }
    },
    "Email": {
      "value": "john.smith@email.com",
      "confidence": 0.95,
      "boundingBox": {
        "left": 0.2,
        "top": 0.15,
        "width": 0.35,
        "height": 0.04
      }
    }
  }
}
```

### Example 2: Processing Invoice with Table Locations

**Input**:
```
File: "invoice_with_table.pdf"
```

**Output**:
```json
{
  "keyValuePairs": {
    "Invoice Number": {
      "value": "INV-2024-001",
      "boundingBox": {...}
    }
  },
  "tables": [
    {
      "rows": [
        {
          "cells": [
            {
              "text": "Item",
              "boundingBox": {
                "left": 0.1,
                "top": 0.3,
                "width": 0.2,
                "height": 0.05
              }
            }
          ]
        }
      ]
    }
  ]
}
```

### Example 3: Empty Document Result

**Input**:
```
File: "blank_page.pdf"
```

**Output**:
```json
{}
```

**Result**: Empty result when no extractable content is found

## Business Rules

1. **Synchronous Processing**: Results are returned immediately with location data
2. **File Size Limitation**: Files larger than 10 MB should use Process Large File With Location
3. **Format Restrictions**: Only image and PDF formats are supported
4. **Location Coordinates**: All coordinates are normalized (0.0 to 1.0 range)
5. **Single File Processing**: Processes one file at a time
6. **Coordinate System**: Uses relative positioning for device independence

## Limitations

1. **File Size**: Maximum 10 MB for synchronous processing
2. **Processing Time**: Limited to documents that can be processed within request timeout
3. **Concurrent Requests**: Subject to AWS Textract API rate limits
4. **Document Quality**: Poor quality scans may affect both accuracy and location precision
5. **Language Support**: Optimized for English text, limited support for other languages

## Best Practices

### 1. **Document Quality**
Use high-resolution documents for better location accuracy

### 2. **Coordinate Handling**
Understand that coordinates are normalized (0.0-1.0) relative to document dimensions

### 3. **Location Validation**
Validate bounding box coordinates for UI positioning or data extraction workflows

### 4. **Error Handling**
Implement proper error handling for unsupported formats and processing failures

### 5. **Performance Optimization**
Use this request for small documents requiring location data

## Common Use Cases

### 1. **Form Field Mapping**
```
Scenario: Map form fields to specific document locations
Action: Upload form image
Result: Field values with precise coordinates for UI overlay
```

### 2. **Document Annotation**
```
Scenario: Create interactive document viewers with clickable regions
Action: Process document with location data
Result: Bounding boxes for highlighting and interaction
```

### 3. **Quality Control Validation**
```
Scenario: Verify extraction accuracy by showing source locations
Action: Process document and display extraction regions
Result: Visual validation of extracted data accuracy
```

## Related Catalog Requests

- [Process File](/pages/ProcessFile.md) - Same functionality without location data
- [Process Large File With Location](/pages/ProcessLargeFileWithLocation.md) - Asynchronous processing for larger files
- [Get Result By Job Id With Location](/pages/GetResultByJobIdWithLocation.md) - Retrieve location-aware batch results

## Technical Implementation

### Helper Class
- **Class**: DataProcessor
- **Package**: app.krista.extensions.essentials.ocr.aws_textract.impl.extractor
- **Method**: processFileWithLocation()
- **Service**: Textract.processApplicationUsingTextractToAnalyze()

### Location Processing
- **Coordinate System**: Normalized coordinates (0.0 to 1.0)
- **Bounding Box**: Left, Top, Width, Height format
- **Result Processing**: DocumentResult.processResultWithLocation()

### Data Structure
- **FreeForm Output**: Flexible structure accommodating various document types
- **Location Integration**: Coordinates embedded with extracted content
- **Confidence Scores**: Included for accuracy assessment

## Troubleshooting

### Issue: "Document format not supported"
**Cause**: Unsupported file format (e.g., DOCX)  
**Solution**: Convert to PDF or use PNG/JPG format

### Issue: Inaccurate location coordinates
**Cause**: Poor document quality or skewed scanning  
**Solution**: 
1. Use higher resolution scans
2. Ensure document is properly aligned
3. Improve lighting and contrast

### Issue: Missing location data for some elements
**Cause**: Low confidence extraction or processing issues  
**Solution**: 
1. Improve document quality
2. Check confidence scores
3. Verify element visibility in document

### Issue: Processing timeout
**Cause**: Document too large for synchronous processing  
**Solution**: Use [Process Large File With Location](/pages/ProcessLargeFileWithLocation.md) for larger documents

## See Also

- [Process Large File With Location](/pages/ProcessLargeFileWithLocation.md) - Asynchronous processing with location data
- [Extension Configuration](/pages/ExtensionConfiguration.md) - Setup requirements
- [Authentication](/pages/Authentication.md) - AWS credentials setup
