# Process Files For Text

## Overview

Processes documents to extract plain text content using AWS Textract's text detection capabilities. This request is optimized for documents where only text extraction is needed, without form fields or table structure analysis.

## Request Details

- **Area**: OCR
- **Type**: CHANGE_SYSTEM
- **Retry Support**: ✅ Yes (asynchronous processing with job tracking)

## Input Parameters

| Parameter Name | Type | Required | Description | Example |
|----------------|------|----------|-------------|---------|
| Input File | File | Yes | Document file to process for text extraction | document.pdf, scan.png |

### Parameter Details

#### Input File
- **Supported Formats**: PDF, PNG, JPG, JPEG
- **Maximum File Size**: Up to 500 MB
- **Unsupported Formats**: DOCX files will result in an error
- **Processing Method**: Asynchronous text detection via AWS S3 and Textract
- **Content Types**: Any document containing readable text

## Output Parameters

| Parameter Name | Type | Description |
|----------------|------|-------------|
| Job Id | Text | AWS Textract job identifier for tracking text extraction progress |

### Output Structure

The Job Id is:
- **Format**: AWS-generated unique identifier string
- **Usage**: Use with [Get Text File By Job Id](/pages/GetTextFileByJobId.md) to retrieve results
- **Tracking**: Monitor processing status and retrieve text file when complete

## Validation Rules

| Validation | Error Message | Resolution |
|------------|---------------|------------|
| File format check | "Document format not supported" | Use supported formats: PDF, PNG, JPG, JPEG |
| File presence validation | "Missing Input File." | Ensure a valid file is provided |
| DOCX format check | "Document format not supported" | Convert DOCX to PDF or use supported formats |
| File upload validation | Internal S3 error | Check AWS permissions and service availability |

## Error Handling

### Input Errors (INPUT_ERROR)
**Cause**: Invalid file format or missing file  
**Error Messages**:
- "Document format not supported"
- "Missing Input File."

**Resolution**: 
1. Verify file format is supported
2. Ensure file is not corrupted
3. Check file accessibility

### Logic Errors (LOGIC_ERROR)
**Cause**: File processing or upload issues  
**Common Scenarios**:
- S3 upload failures
- File corruption during transfer
- Network interruptions

**Resolution**:
1. Retry the operation
2. Check network connectivity
3. Verify AWS S3 permissions

### System Errors (SYSTEM_ERROR)
**Cause**: AWS service issues  
**Common Scenarios**:
- AWS Textract service unavailability
- S3 service issues
- Authentication failures

**Resolution**:
1. Check AWS service status
2. Verify AWS credentials and permissions
3. Retry after service recovery

## Usage Examples

### Example 1: Processing PDF Document for Text

**Input**:
```
Input File: "research_paper.pdf"
```

**Output**:
```json
{
  "Job Id": "text-job-abc123-research-paper"
}
```

**Next Steps**: Use job ID with [Get Text File By Job Id](/pages/GetTextFileByJobId.md)

### Example 2: Processing Scanned Image

**Input**:
```
Input File: "scanned_document.png"
```

**Output**:
```json
{
  "Job Id": "text-job-def456-scanned-doc"
}
```

### Example 3: Large Document Processing

**Input**:
```
Input File: "large_manual_100mb.pdf"
```

**Output**:
```json
{
  "Job Id": "text-job-ghi789-large-manual"
}
```

**Processing Time**: May take several minutes due to document size

## Business Rules

1. **Text-Only Focus**: Optimized for plain text extraction, not form fields or tables
2. **Asynchronous Processing**: Results are not immediately available
3. **Job-Based Tracking**: Returns job ID for status monitoring
4. **S3 Integration**: Files are uploaded to AWS S3 for processing
5. **Large File Support**: Handles files up to 500 MB
6. **Single File Processing**: Processes one file per request

## Limitations

1. **Text Only**: Does not extract form fields, tables, or structured data
2. **Processing Time**: Large files may take several minutes to process
3. **Job Expiration**: Results may expire after a certain period
4. **File Size**: Maximum 500 MB per file
5. **Format Restrictions**: No support for DOCX or other office formats
6. **S3 Dependency**: Requires S3 access for file storage

## Best Practices

### 1. **Document Quality**
Use high-resolution scans for better text recognition accuracy

### 2. **File Format Selection**
Use PDF for multi-page documents, PNG/JPG for single-page images

### 3. **Job ID Management**
Store job IDs securely for result retrieval

### 4. **Processing Time Expectations**
Allow adequate time for large document processing

### 5. **Error Handling**
Implement retry logic for failed uploads or processing

## Common Use Cases

### 1. **Document Digitization**
```
Scenario: Convert scanned documents to searchable text
Action: Upload scanned PDF or image
Result: Job ID for text file generation
```

### 2. **Content Extraction**
```
Scenario: Extract text from images for content analysis
Action: Upload image file with text content
Result: Plain text file with extracted content
```

### 3. **Large Document Processing**
```
Scenario: Process multi-page documents for text search
Action: Upload large PDF file
Result: Comprehensive text extraction job
```

## Related Catalog Requests

- [Get Text File By Job Id](/pages/GetTextFileByJobId.md) - Retrieve text extraction results
- [Process Files](/pages/ProcessFiles.md) - Full document analysis with forms and tables
- [Process File](/pages/ProcessFile.md) - Synchronous processing for smaller files

## Technical Implementation

### Helper Class
- **Class**: TextProcessor
- **Package**: app.krista.extensions.essentials.ocr.aws_textract.impl.extractor
- **Method**: extractTextFromFile()
- **Service**: Textract.processFileUsingTextractToDetect()

### Processing Flow
1. File validation and format checking
2. S3 upload for processing
3. AWS Textract text detection job initiation
4. Job ID generation and return
5. Background text extraction continues

### S3 Integration
- **Bucket**: kristaocr
- **Upload Process**: Automatic file upload before processing
- **Text Detection**: AWS Textract StartDocumentTextDetection API

## Troubleshooting

### Issue: "Document format not supported"
**Cause**: Unsupported file format  
**Solution**: 
1. Use PDF, PNG, JPG, or JPEG formats
2. Convert DOCX files to PDF
3. Verify file is not corrupted

### Issue: Job ID not returned
**Cause**: S3 upload or Textract service issues  
**Solution**: 
1. Verify AWS S3 permissions
2. Check AWS service status
3. Retry the operation

### Issue: Long processing times
**Cause**: Large file size or high service load  
**Solution**: 
1. Monitor job status with Get Text File By Job Id
2. Consider breaking large files into smaller parts
3. Check AWS service quotas

### Issue: Poor text extraction quality
**Cause**: Low document quality or resolution  
**Solution**: 
1. Use higher resolution scans
2. Ensure good contrast and lighting
3. Try different file formats

## See Also

- [Get Text File By Job Id](/pages/GetTextFileByJobId.md) - Retrieve your text extraction results
- [Extension Configuration](/pages/ExtensionConfiguration.md) - AWS S3 permissions setup
- [Authentication](/pages/Authentication.md) - Required AWS permissions
