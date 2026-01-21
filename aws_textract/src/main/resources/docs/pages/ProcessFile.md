# Process File

## Overview

Processes a single document file to extract key-value pairs, tables, and form data using AWS Textract's synchronous analysis. This is ideal for smaller documents that can be processed immediately without job queuing.

## Request Details

- **Area**: OCR
- **Type**: CHANGE_SYSTEM
- **Retry Support**: ❌ No (synchronous processing)

## Input Parameters

| Parameter Name | Type | Required | Description | Example |
|----------------|------|----------|-------------|---------|
| Input File | File | Yes | Document file to process for OCR extraction | document.pdf, image.png |

### Parameter Details

#### Input File
- **Supported Formats**: PNG, JPG, JPEG, PDF
- **Maximum File Size**: 10 MB for synchronous processing
- **Unsupported Formats**: DOCX files will result in an error
- **Content Types**: Forms, invoices, receipts, identity documents, tables

## Output Parameters

| Parameter Name | Type | Description |
|----------------|------|-------------|
| OCR Output | Composite | Extracted key-value pairs, tables, and form data |

### Output Structure

The OCR Output contains:
- **Key-Value Pairs**: Form fields and their extracted values
- **Tables**: Structured table data with rows and columns
- **Text Blocks**: Raw text content from the document
- **Confidence Scores**: Accuracy confidence for each extracted element

## Validation Rules

| Validation | Error Message | Resolution |
|------------|---------------|------------|
| File format check | "This document format is not supported by AWS Textract..." | Use supported formats: PNG, JPG, JPEG, PDF |
| File size limit | "File too large for synchronous processing" | Use Process Files for larger documents |
| File content validation | "No input file was provided. Please select a valid document file..." | Ensure a valid file is provided |
| DOCX format check | "This document format is not supported by AWS Textract..." | Convert DOCX to PDF or use supported formats |

## Error Handling

### File Input Errors (INPUT_ERROR)
**What it means**: There's an issue with the file you're trying to process.

**Common Error Messages**:
- "This document format is not supported by AWS Textract. Please use supported formats: PDF, PNG, JPEG, or TIFF. For Word documents (.docx), please convert to PDF first."
- "No input file was provided. Please select a valid document file (PDF, PNG, JPEG, or TIFF) and try again."

**How to fix it**:
1. **Check file format**: Ensure your file is PNG, JPG, JPEG, or PDF
2. **Convert unsupported files**: If you have a DOCX file, convert it to PDF first
3. **Verify file integrity**: Make sure the file isn't corrupted by opening it in another application
4. **Check file size**: Ensure the file is under 10 MB for synchronous processing

### Document Processing Errors (LOGIC_ERROR)
**What it means**: The document couldn't be processed properly.

**Common scenarios**:
- The document is blank or contains no readable content
- The file is corrupted or has structural issues
- The document is password-protected or encrypted

**How to fix it**:
1. **Check document content**: Open the file to verify it contains readable text or images
2. **Try a different format**: Convert the document to a different supported format (e.g., PDF to PNG)
3. **Remove protection**: If the document is password-protected, remove the protection first
4. **Use a cleaner copy**: If possible, recreate or rescan the document for better quality

### Service Connection Errors (SYSTEM_ERROR)
**What it means**: There's a problem connecting to AWS Textract.

**Common scenarios**:
- AWS Textract service is temporarily unavailable
- Network connectivity issues
- Invalid AWS credentials or insufficient permissions

**How to fix it**:
1. **Wait and retry**: AWS service issues are usually temporary - wait a moment and try again
2. **Check AWS status**: Visit [AWS Service Health Dashboard](https://status.aws.amazon.com/) for any reported issues
3. **Verify credentials**: Double-check your AWS Access Key and Secret Key in the extension settings
4. **Check permissions**: Ensure your AWS user has the necessary Textract permissions

## Usage Examples

### Example 1: Processing an Invoice

**Input**:
```
Input File: "invoice_2024.pdf"
```

**Output**:
```json
{
  "keyValuePairs": {
    "Invoice Number": "INV-2024-001",
    "Date": "2024-01-15",
    "Total Amount": "$1,250.00",
    "Vendor": "ABC Company"
  },
  "tables": [
    {
      "rows": [
        ["Item", "Quantity", "Price"],
        ["Software License", "1", "$1,250.00"]
      ]
    }
  ]
}
```

### Example 2: Processing a Form

**Input**:
```
Input File: "application_form.png"
```

**Output**:
```json
{
  "keyValuePairs": {
    "Name": "John Smith",
    "Email": "john.smith@email.com",
    "Phone": "(555) 123-4567",
    "Address": "123 Main St, City, State"
  }
}
```

### Example 3: Empty Document Result

**Input**:
```
Input File: "blank_page.pdf"
```

**Output**:
```json
{}
```

**Result**: Empty result when Textract cannot extract any meaningful content

## Business Rules

1. **Synchronous Processing**: Results are returned immediately without job queuing
2. **File Size Limitation**: Files larger than 10 MB should use Process Files instead
3. **Format Restrictions**: Only image and PDF formats are supported
4. **Empty Results**: May return empty values if no extractable content is found
5. **Single File Processing**: Processes one file at a time

## Limitations

1. **File Size**: Maximum 10 MB for synchronous processing
2. **Processing Time**: Limited to documents that can be processed within request timeout
3. **Concurrent Requests**: Subject to AWS Textract API rate limits
4. **Document Quality**: Poor quality scans may result in lower accuracy
5. **Language Support**: Optimized for English text, limited support for other languages

## Best Practices

### 1. **Document Quality**
Ensure high-quality input documents for better extraction accuracy

### 2. **File Format Selection**
Use PDF for multi-page documents, PNG/JPG for single-page images

### 3. **Error Handling**
Implement proper error handling for unsupported formats and processing failures

### 4. **Result Validation**
Always validate extracted data, especially for critical business processes

### 5. **Performance Optimization**
Use this request for small documents; switch to Process Files for larger ones

## Common Use Cases

### 1. **Invoice Processing**
```
Scenario: Extract invoice details for accounting
Action: Upload invoice PDF/image
Result: Key-value pairs with invoice number, date, amount, vendor details
```

### 2. **Form Data Extraction**
```
Scenario: Process application forms or surveys
Action: Upload completed form image
Result: Structured data with all form field values
```

### 3. **Receipt Processing**
```
Scenario: Extract expense information from receipts
Action: Upload receipt photo
Result: Merchant name, date, total amount, line items
```

## Related Catalog Requests

- [Process Files](/pages/ProcessFiles.md) - For larger documents requiring asynchronous processing
- [Process File For Location](/pages/ProcessFileForLocation.md) - Same functionality with bounding box coordinates
- [Process Files For Text](/pages/ProcessFilesForText.md) - Text-only extraction for large documents

## Technical Implementation

### Helper Class
- **Class**: DataProcessor
- **Package**: app.krista.extensions.essentials.ocr.aws_textract.impl.extractor
- **Method**: extractKeyValMapForImage()
- **Service**: Textract.processApplicationUsingTextractToAnalyze()

### Validation Flow
1. File format validation (reject DOCX)
2. File content validation (ensure file exists)
3. AWS Textract API call
4. Result processing and formatting

## Troubleshooting

### Issue: "Document format not supported"
**Cause**: Unsupported file format (e.g., DOCX)  
**Solution**: Convert to PDF or use PNG/JPG format

### Issue: Empty results from valid document
**Cause**: Poor document quality or no extractable content  
**Solution**: 
1. Improve document quality/resolution
2. Ensure document contains text or form fields
3. Try different document format

### Issue: Processing timeout
**Cause**: Document too large for synchronous processing  
**Solution**: Use [Process Files](/pages/ProcessFiles.md) for larger documents

## See Also

- [Extension Configuration](/pages/ExtensionConfiguration.md) - Setup requirements
- [Authentication](/pages/Authentication.md) - AWS credentials setup
- [Process Files](/pages/ProcessFiles.md) - Asynchronous processing for large files
