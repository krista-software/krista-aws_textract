# Get Text File By Job Id

## Overview

Retrieves the text extraction results for a job initiated by the Process Files For Text catalog request. Returns the extracted text as a downloadable file when processing is complete.

## Request Details

- **Area**: OCR
- **Type**: CHANGE_SYSTEM
- **Retry Support**: ✅ Yes (supports polling until job completion)

## Input Parameters

| Parameter Name | Type | Required | Description | Example |
|----------------|------|----------|-------------|---------|
| Job Id | Text | Yes | AWS Textract job identifier from Process Files For Text request | "text-job-abc123-document" |

### Parameter Details

#### Job Id
- **Source**: Must be obtained from [Process Files For Text](/pages/ProcessFilesForText.md) catalog request
- **Format**: AWS-generated unique identifier string
- **Validity**: Job IDs remain valid until results are retrieved or expire
- **Case Sensitive**: Exact match required

## Output Parameters

| Parameter Name | Type | Description |
|----------------|------|-------------|
| Output Text File | File | Text file containing extracted content (when job complete) |
| Status | Text | Current job processing status |

### Output Structure

The response varies based on job status:

#### Successful Completion
```json
{
  "Output Text File": [text_file_object],
  "Status": "SUCCESS"
}
```

#### Job In Progress
```json
{
  "Status": "IN_PROGRESS"
}
```

#### Job Failed
```json
{
  "Status": "FAILED"
}
```

## Validation Rules

| Validation | Error Message | Resolution |
|------------|---------------|------------|
| Job ID format validation | "Invalid Job Id." | Verify job ID is correct and from Process Files For Text |
| Job ID existence check | "Invalid Job Id." | Ensure job ID exists and hasn't expired |
| Empty/null job ID | "Job Id is required" | Provide a valid job ID parameter |

## Error Handling

### Job ID Errors (INPUT_ERROR)
**What it means**: There's a problem with the Job ID you provided.

**Common Error Messages**:
- "The provided Job ID is invalid or has expired. Please verify the Job ID from your recent 'Process Files' request and try again. If the issue persists, submit a new processing request."

**How to fix it**:
1. **Double-check the Job ID**: Make sure you copied the complete Job ID from the "Process Files For Text" response
2. **Check for typos**: Job IDs are long strings - ensure there are no missing characters or extra spaces
3. **Verify timing**: Job IDs expire after a certain period. If it's been several hours since you started processing, the job may have expired
4. **Start over if needed**: If the Job ID is definitely expired or invalid, submit a new "Process Files For Text" request

### Processing Errors (LOGIC_ERROR)
**What it means**: The text extraction job encountered problems during processing.

**Common scenarios**:
- The document couldn't be processed for text extraction
- The file was corrupted or unreadable
- The processing job failed due to document complexity

**How to fix it**:
1. **Check the original document**: Open your original file to ensure it contains readable text (not just images)
2. **Try a different format**: If possible, convert your document to a different supported format (e.g., PDF to PNG)
3. **Submit a new request**: Start over with the "Process Files For Text" operation
4. **Simplify the document**: If the document is very complex, try processing smaller sections

### Service Errors (SYSTEM_ERROR)
**What it means**: There's a problem with AWS Textract or related services.

**Common scenarios**:
- AWS Textract service is temporarily unavailable
- Network connectivity issues
- Problems generating the text file
- AWS credential or permission issues

**How to fix it**:
1. **Wait and retry**: AWS service issues are usually temporary - wait a few minutes and try again
2. **Check AWS status**: Visit [AWS Service Health Dashboard](https://status.aws.amazon.com/) for any reported issues
3. **Verify your connection**: Test your internet connection and try accessing other services
4. **Check credentials**: Ensure your AWS credentials are still valid and have the necessary permissions

## Usage Examples

### Example 1: Successful Text Extraction

**Input**:
```
Job Id: "text-job-abc123-document"
```

**Output**:
```json
{
  "Output Text File": {
    "filename": "extracted_text_abc123.txt",
    "content": "This is the extracted text content from the document...",
    "size": 2048
  },
  "Status": "SUCCESS"
}
```

### Example 2: Job Still Processing

**Input**:
```
Job Id: "text-job-def456-large-doc"
```

**Output**:
```json
{
  "Status": "IN_PROGRESS"
}
```

**Action**: Wait and retry the request later

### Example 3: Job Failed

**Input**:
```
Job Id: "text-job-ghi789-corrupted"
```

**Output**:
```json
{
  "Status": "FAILED"
}
```

**Action**: Investigate the original document and resubmit if necessary

### Example 4: Invalid Job ID

**Input**:
```
Job Id: "invalid-text-job-id"
```

**Error**: "Invalid Job Id."

**Resolution**: Use a valid job ID from Process Files For Text request

## Business Rules

1. **Job ID Dependency**: Job ID must originate from Process Files For Text catalog request
2. **Text File Generation**: Creates downloadable text file with extracted content
3. **Status Polling**: May require multiple calls until job completion
4. **Result Persistence**: Text files remain available for a limited time after completion
5. **Cross-Request Compatibility**: Only works with job IDs from Process Files For Text

## Limitations

1. **Job Expiration**: Results may expire after a certain period
2. **Job ID Specificity**: Only accepts job IDs from Process Files For Text request
3. **Processing Time**: Large documents may take several minutes to complete
4. **File Format**: Results are provided as plain text files only
5. **No Partial Results**: Text file only available when job fully completes

## Best Practices

### 1. **Polling Strategy**
Implement exponential backoff for checking job status to avoid excessive API calls

### 2. **File Handling**
Properly handle and store the returned text file

### 3. **Status Monitoring**
Handle all possible job statuses (IN_PROGRESS, SUCCESS, FAILED)

### 4. **Error Recovery**
Implement retry logic for failed jobs with new Process Files For Text requests

### 5. **Content Validation**
Validate extracted text content for completeness and accuracy

## Common Use Cases

### 1. **Document Digitization Workflow**
```
Scenario: Convert scanned documents to searchable text files
Action: Poll job status until text file is ready
Result: Download and store extracted text file
```

### 2. **Content Analysis Pipeline**
```
Scenario: Extract text for content analysis or search indexing
Action: Monitor job completion and retrieve text file
Result: Process text content for further analysis
```

### 3. **Automated Text Processing**
```
Scenario: Integrate with document processing workflows
Action: Submit jobs, poll status, download text files automatically
Result: Seamless text extraction pipeline
```

## Related Catalog Requests

- [Process Files For Text](/pages/ProcessFilesForText.md) - Required to generate job IDs for this request
- [Get Result By Job Id](/pages/GetResultByJobId.md) - Similar functionality for structured data extraction
- [Process File](/pages/ProcessFile.md) - Synchronous alternative for smaller documents

## Technical Implementation

### Helper Class
- **Class**: TextProcessor
- **Package**: app.krista.extensions.essentials.ocr.aws_textract.impl.extractor
- **Method**: extractTextFileByJobId()
- **Service**: Textract.getDocumentTextDetectionResult()

### Job Status Flow
1. Job ID validation
2. AWS Textract job status check
3. Text file generation (if complete)
4. File and status return

### File Generation
- **Format**: Plain text (.txt)
- **Encoding**: UTF-8
- **Naming**: Generated based on job ID
- **Storage**: Temporary file creation for download

## Troubleshooting

### Issue: "Invalid Job Id."
**Cause**: Incorrect or expired job ID  
**Solution**: 
1. Verify job ID from Process Files For Text response
2. Check for typos or formatting issues
3. Ensure job hasn't expired

### Issue: Job stuck in "IN_PROGRESS"
**Cause**: Long processing time or service issues  
**Solution**: 
1. Wait longer for complex documents
2. Check AWS service status
3. Consider document size and complexity

### Issue: Job returns "FAILED" status
**Cause**: Text extraction failure  
**Solution**: 
1. Check original document quality
2. Verify document contains readable text
3. Retry with Process Files For Text request

### Issue: Empty or incomplete text file
**Cause**: Poor document quality or no extractable text  
**Solution**: 
1. Verify document contains text content
2. Check document quality and resolution
3. Try with different document format

### Issue: File download issues
**Cause**: Network or file generation problems  
**Solution**: 
1. Check network connectivity
2. Retry the request
3. Verify file handling in your application

## See Also

- [Process Files For Text](/pages/ProcessFilesForText.md) - Generate job IDs for this request
- [Extension Configuration](/pages/ExtensionConfiguration.md) - Setup requirements
- [Authentication](/pages/Authentication.md) - AWS permissions needed
