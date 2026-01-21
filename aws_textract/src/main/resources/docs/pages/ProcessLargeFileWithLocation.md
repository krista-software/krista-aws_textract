# Process Large File With Location

## Overview

Processes large documents asynchronously to extract key-value pairs, tables, and form data with bounding box coordinates. This request handles files too large for synchronous processing while providing location data for each extracted element.

## Request Details

- **Area**: OCR
- **Type**: CHANGE_SYSTEM
- **Retry Support**: ✅ Yes (asynchronous processing with job tracking)

## Input Parameters

| Parameter Name | Type | Required | Description | Example |
|----------------|------|----------|-------------|---------|
| File | File | Yes | Large document file to process for OCR extraction with location data | large_contract.pdf, multi_page_form.pdf |

### Parameter Details

#### File
- **Supported Formats**: PDF, PNG, JPG, JPEG
- **Maximum File Size**: Up to 500 MB
- **Unsupported Formats**: DOCX files will result in an error
- **Processing Method**: Asynchronous via AWS S3 and Textract
- **Content Types**: Large forms, contracts, multi-page documents, complex layouts

## Output Parameters

| Parameter Name | Type | Description |
|----------------|------|-------------|
| Job Id | Text | AWS Textract job identifier for tracking processing with location data |

### Output Structure

The Job Id is:
- **Format**: AWS-generated unique identifier string
- **Usage**: Use with [Get Result By Job Id With Location](/pages/GetResultByJobIdWithLocation.md) to retrieve results
- **Tracking**: Monitor processing status and retrieve location-aware data when complete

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

### Example 1: Processing Large Contract

**Input**:
```
File: "contract_50_pages.pdf"
```

**Output**:
```json
{
  "Job Id": "location-job-abc123-contract"
}
```

**Next Steps**: Use job ID with [Get Result By Job Id With Location](/pages/GetResultByJobIdWithLocation.md)

### Example 2: Processing Multi-Page Form

**Input**:
```
File: "application_form_20mb.pdf"
```

**Output**:
```json
{
  "Job Id": "location-job-def456-application"
}
```

### Example 3: Processing Large Scanned Document

**Input**:
```
File: "scanned_manual_100mb.pdf"
```

**Output**:
```json
{
  "Job Id": "location-job-ghi789-manual"
}
```

**Processing Time**: May take several minutes due to document size and location processing

## Business Rules

1. **Asynchronous Processing**: Results are not immediately available
2. **Location Data Included**: All extracted elements include bounding box coordinates
3. **Job-Based Tracking**: Returns job ID for status monitoring
4. **S3 Integration**: Files are uploaded to AWS S3 for processing
5. **Large File Support**: Handles files up to 500 MB
6. **Single File Processing**: Processes one file per request

## Limitations

1. **Processing Time**: Large files may take several minutes to process
2. **Job Expiration**: Results may expire after a certain period
3. **File Size**: Maximum 500 MB per file
4. **Format Restrictions**: No support for DOCX or other office formats
5. **S3 Dependency**: Requires S3 access for file storage
6. **Location Precision**: Accuracy depends on document quality and complexity

## Best Practices

### 1. **Document Quality**
Use high-resolution documents for better location accuracy and extraction quality

### 2. **File Optimization**
Optimize large files for faster processing while maintaining quality

### 3. **Job ID Management**
Store job IDs securely for result retrieval with location data

### 4. **Processing Time Expectations**
Allow adequate time for large document processing with location analysis

### 5. **Error Handling**
Implement retry logic for failed uploads or processing

## Common Use Cases

### 1. **Large Contract Analysis**
```
Scenario: Extract contract terms with precise locations for review
Action: Upload multi-page contract PDF
Result: Job ID for comprehensive analysis with location data
```

### 2. **Complex Form Processing**
```
Scenario: Process detailed application forms with location mapping
Action: Upload large form document
Result: Field extraction with coordinates for validation
```

### 3. **Document Digitization with Mapping**
```
Scenario: Convert large documents to searchable format with location index
Action: Upload scanned document
Result: Full extraction with element positioning
```

## Related Catalog Requests

- [Get Result By Job Id With Location](/pages/GetResultByJobIdWithLocation.md) - Retrieve location-aware processing results
- [Process File For Location](/pages/ProcessFileForLocation.md) - Synchronous processing for smaller files
- [Process Files](/pages/ProcessFiles.md) - Batch processing without location data

## Technical Implementation

### Helper Class
- **Class**: DataProcessor
- **Package**: app.krista.extensions.essentials.ocr.aws_textract.impl.extractor
- **Method**: processLargeFileWithLocation()
- **Service**: Textract.processFileUsingTextractToAnalyze()

### Processing Flow
1. File validation and format checking
2. S3 upload for processing
3. AWS Textract analysis job initiation with location tracking
4. Job ID generation and return
5. Background processing with location data extraction

### S3 Integration
- **Bucket**: kristaocr
- **Upload Process**: Automatic file upload before processing
- **Analysis**: AWS Textract StartDocumentAnalysis API with location features

### Location Processing
- **Coordinate System**: Normalized coordinates (0.0 to 1.0)
- **Bounding Boxes**: Included for all extracted elements
- **Precision**: High accuracy for well-formatted documents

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
**Cause**: Large file size with location processing overhead  
**Solution**: 
1. Monitor job status with Get Result By Job Id With Location
2. Consider document optimization
3. Check AWS service quotas

### Issue: Inaccurate location data
**Cause**: Poor document quality or complex layouts  
**Solution**: 
1. Use higher resolution scans
2. Ensure proper document alignment
3. Improve contrast and lighting

### Issue: Processing fails for very large files
**Cause**: File size or complexity limits  
**Solution**: 
1. Break document into smaller sections
2. Optimize file size while maintaining quality
3. Check AWS service limits

## See Also

- [Get Result By Job Id With Location](/pages/GetResultByJobIdWithLocation.md) - Retrieve your location-aware results
- [Extension Configuration](/pages/ExtensionConfiguration.md) - AWS S3 permissions setup
- [Authentication](/pages/Authentication.md) - Required AWS permissions
