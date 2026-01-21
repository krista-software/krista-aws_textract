# Process Files

## Overview

Processes multiple files or large documents asynchronously using AWS Textract's batch processing capabilities. Returns job IDs that can be used to retrieve results once processing is complete.

## Request Details

- **Area**: OCR
- **Type**: CHANGE_SYSTEM
- **Retry Support**: ✅ Yes (asynchronous processing with job tracking)

## Input Parameters

| Parameter Name | Type | Required | Description | Example |
|----------------|------|----------|-------------|---------|
| Files | File | Yes | Single file or multiple files to process | document.pdf, [file1.png, file2.pdf] |

### Parameter Details

#### Files
- **Supported Formats**: PDF, PNG, JPG, JPEG
- **Maximum File Size**: Up to 500 MB per file
- **Multiple Files**: Supports batch processing of multiple files
- **Unsupported Formats**: DOCX files will result in an error
- **Processing Method**: Asynchronous via AWS S3 and Textract

## Output Parameters

| Parameter Name | Type | Description |
|----------------|------|-------------|
| Job Ids | List | List of AWS Textract job identifiers for tracking processing status |

### Output Structure

The Job Ids list contains:
- **Job ID Format**: AWS-generated unique identifiers
- **One Job Per File**: Each file gets its own job ID
- **Tracking**: Use job IDs with [Get Result By Job Id](/pages/GetResultByJobId.md) to retrieve results

## Validation Rules

| Validation | Error Message | Resolution |
|------------|---------------|------------|
| File format check | "Document format not supported" | Use supported formats: PDF, PNG, JPG, JPEG |
| File upload validation | "Missing Input File." | Ensure valid files are provided |
| DOCX format check | "Document format not supported" | Convert DOCX to PDF or use supported formats |
| S3 upload validation | Internal S3 error | Check AWS permissions and service availability |

## Error Handling

### Input Errors (INPUT_ERROR)
**What it means**: There's an issue with the file you're trying to process.

**Common Error Messages**:
- "This document format is not supported by AWS Textract. Please use supported formats: PDF, PNG, JPEG, or TIFF. For Word documents (.docx), please convert to PDF first."
- "No input file was provided. Please select a valid document file (PDF, PNG, JPEG, or TIFF) and try again."

**How to fix it**:
1. **Check file format**: Ensure your file is in one of these supported formats:
   - PDF (.pdf)
   - PNG (.png)
   - JPEG (.jpg, .jpeg)
   - TIFF (.tiff, .tif)
2. **Convert unsupported files**: If you have a Word document (.docx), convert it to PDF first
3. **Verify file integrity**: Make sure the file isn't corrupted by opening it in another application
4. **Check file size**: Ensure the file meets AWS Textract size limits (10 MB for synchronous, 500 MB for asynchronous)

### Processing Errors (LOGIC_ERROR)
**What it means**: The file upload or processing encountered a technical issue.

**Common scenarios**:
- Network connection problems during upload
- AWS S3 storage issues
- File corruption during transfer
- Temporary service interruptions

**How to fix it**:
1. **Try again**: Many processing errors are temporary - wait a moment and retry
2. **Check your internet**: Ensure you have a stable internet connection
3. **Verify AWS permissions**: Make sure your AWS credentials have access to both Textract and S3 services
4. **Check file size**: Large files may timeout - consider splitting very large documents

### Connection Errors (SYSTEM_ERROR)
**What it means**: There's a problem connecting to AWS services.

**Common scenarios**:
- Invalid AWS credentials
- Missing permissions for Textract or S3
- AWS service outages
- Network connectivity issues

**How to fix it**:
1. **Verify credentials**: Double-check your AWS Access Key and Secret Key in the extension settings
2. **Check permissions**: Ensure your AWS user has these permissions:
   - `textract:AnalyzeDocument`
   - `textract:StartDocumentAnalysis`
   - `textract:GetDocumentAnalysis`
   - `s3:PutObject`
   - `s3:GetObject`
3. **Check AWS status**: Visit [AWS Service Health Dashboard](https://status.aws.amazon.com/) to see if there are any service issues
4. **Test connectivity**: Try accessing other AWS services to verify your network connection

## Usage Examples

### Example 1: Processing Multiple Invoice Files

**Input**:
```
Files: ["invoice_jan.pdf", "invoice_feb.pdf", "receipt_001.png"]
```

**Output**:
```json
{
  "Job Ids": [
    "abc123-textract-job-001",
    "def456-textract-job-002", 
    "ghi789-textract-job-003"
  ]
}
```

**Next Steps**: Use each job ID with [Get Result By Job Id](/pages/GetResultByJobId.md)

### Example 2: Processing Large PDF Document

**Input**:
```
Files: "large_contract_50mb.pdf"
```

**Output**:
```json
{
  "Job Ids": [
    "xyz789-textract-job-large-001"
  ]
}
```

### Example 3: Retry Scenario

**Input**:
```
Files: "document_with_tables.pdf"
```

**First Attempt**: Network timeout  
**Retry**: Successfully returns job ID
```json
{
  "Job Ids": [
    "retry-job-456-success"
  ]
}
```

## Business Rules

1. **Asynchronous Processing**: Results are not immediately available
2. **Job-Based Tracking**: Each file generates a unique job ID
3. **S3 Integration**: Files are uploaded to AWS S3 for processing
4. **Batch Support**: Multiple files can be processed in a single request
5. **Large File Support**: Handles files up to 500 MB
6. **Job Persistence**: Job IDs remain valid until results are retrieved

## Limitations

1. **Processing Time**: Large files may take several minutes to process
2. **Job Expiration**: Results may expire after a certain period (check AWS documentation)
3. **Concurrent Jobs**: Limited by AWS Textract service quotas
4. **File Size**: Maximum 500 MB per file
5. **Format Restrictions**: No support for DOCX or other office formats
6. **S3 Dependency**: Requires S3 access for file storage

## Best Practices

### 1. **Job ID Management**
Store job IDs securely and implement proper tracking mechanisms

### 2. **Polling Strategy**
Implement intelligent polling for job completion rather than continuous checking

### 3. **Error Handling**
Handle job failures gracefully with retry logic

### 4. **Batch Optimization**
Group related files together for efficient processing

### 5. **Resource Management**
Monitor AWS usage and costs for large batch operations

## Common Use Cases

### 1. **Bulk Invoice Processing**
```
Scenario: Process monthly invoice batch
Action: Upload multiple invoice files
Result: Job IDs for each invoice, retrieve results when ready
```

### 2. **Large Document Analysis**
```
Scenario: Process multi-page contracts or reports
Action: Upload large PDF file
Result: Single job ID for comprehensive document analysis
```

### 3. **Mixed Format Processing**
```
Scenario: Process various document types in batch
Action: Upload PDFs, images, and scanned documents
Result: Multiple job IDs for different processing workflows
```

## Related Catalog Requests

- [Get Result By Job Id](/pages/GetResultByJobId.md) - Retrieve processing results using job IDs
- [Process File](/pages/ProcessFile.md) - Synchronous processing for smaller files
- [Process Large File With Location](/pages/ProcessLargeFileWithLocation.md) - Batch processing with coordinate data

## Technical Implementation

### Helper Class
- **Class**: DataProcessor
- **Package**: app.krista.extensions.essentials.ocr.aws_textract.impl.extractor
- **Method**: extractJobIds()
- **Service**: Textract.processFileUsingTextractToAnalyze()

### Processing Flow
1. File validation and format checking
2. S3 upload for each file
3. AWS Textract job initiation
4. Job ID collection and return
5. Background processing continues

### S3 Integration
- **Bucket**: kristaocr
- **Upload Process**: Automatic file upload before processing
- **Cleanup**: Files may be cleaned up after processing

## Troubleshooting

### Issue: "Document format not supported"
**Cause**: Unsupported file format in batch  
**Solution**: 
1. Check all files in the batch
2. Remove or convert unsupported formats
3. Ensure no DOCX files are included

### Issue: Job IDs not returned
**Cause**: S3 upload or Textract service issues  
**Solution**: 
1. Verify AWS S3 permissions
2. Check AWS service status
3. Retry with smaller batch size

### Issue: Some files processed, others failed
**Cause**: Mixed success in batch processing  
**Solution**: 
1. Check individual file formats and sizes
2. Process failed files separately
3. Implement per-file error handling

### Issue: Long processing times
**Cause**: Large files or high service load  
**Solution**: 
1. Monitor job status regularly
2. Consider breaking large files into smaller parts
3. Check AWS service quotas and limits

## See Also

- [Get Result By Job Id](/pages/GetResultByJobId.md) - Retrieve your processing results
- [Extension Configuration](/pages/ExtensionConfiguration.md) - AWS S3 permissions setup
- [Authentication](/pages/Authentication.md) - Required AWS permissions
