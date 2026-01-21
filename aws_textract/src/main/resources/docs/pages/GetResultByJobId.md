# Get Result By Job Id

## Overview

Retrieves the processing results for a document analysis job initiated by the Process Files catalog request. This request checks job status and returns extracted data when processing is complete.

## Request Details

- **Area**: OCR
- **Type**: CHANGE_SYSTEM
- **Retry Support**: ✅ Yes (supports polling until job completion)

## Input Parameters

| Parameter Name | Type | Required | Description | Example |
|----------------|------|----------|-------------|---------|
| Job Id | Text | Yes | AWS Textract job identifier from Process Files request | "abc123-textract-job-001" |

### Parameter Details

#### Job Id
- **Source**: Must be obtained from [Process Files](/pages/ProcessFiles.md) catalog request
- **Format**: AWS-generated unique identifier string
- **Validity**: Job IDs remain valid until results are retrieved or expire
- **Case Sensitive**: Exact match required

## Output Parameters

| Parameter Name | Type | Description |
|----------------|------|-------------|
| Result | Composite | Job status and extracted document data (when complete) |

### Output Structure

The Result contains different data based on job status:

#### Successful Completion
```json
{
  "keyValuePairs": {
    "field1": "value1",
    "field2": "value2"
  },
  "tables": [...],
  "textBlocks": [...]
}
```

#### Job In Progress
```json
{
  "Job Status:": "IN_PROGRESS"
}
```

#### Job Failed
```json
{
  "Job Status:": "FAILED"
}
```

## Validation Rules

| Validation | Error Message | Resolution |
|------------|---------------|------------|
| Job ID format validation | "The provided Job ID is invalid or has expired..." | Verify job ID is correct and from Process Files |
| Job ID existence check | "The provided Job ID is invalid or has expired..." | Ensure job ID exists and hasn't expired |
| Empty/null job ID | "Job Id is required" | Provide a valid job ID parameter |

## Error Handling

### Job ID Errors (INPUT_ERROR)
**What it means**: There's a problem with the Job ID you provided.

**Common Error Messages**:
- "The provided Job ID is invalid or has expired. Please verify the Job ID from your recent 'Process Files' request and try again. If the issue persists, submit a new processing request."
- "Job Id is required"

**How to fix it**:
1. **Double-check the Job ID**: Make sure you copied the complete Job ID from the "Process Files" response
2. **Check for typos**: Job IDs are long strings - ensure there are no missing characters or extra spaces
3. **Verify timing**: Job IDs expire after a certain period. If it's been several hours since you started processing, the job may have expired
4. **Start over if needed**: If the Job ID is definitely expired or invalid, submit a new "Process Files" request

### Processing Errors (LOGIC_ERROR)
**What it means**: The document processing job encountered problems.

**Common scenarios**:
- The processing job failed due to document issues
- The document couldn't be analyzed properly
- AWS encountered errors during job execution

**How to fix it**:
1. **Check job status**: Look at the job status details to understand what went wrong
2. **Try a different format**: If possible, convert your document to a different supported format
3. **Submit a new request**: Start over with the "Process Files" operation using a different or improved document
4. **Verify document quality**: Ensure the document is clear, not corrupted, and contains the expected content

### Service Errors (SYSTEM_ERROR)
**What it means**: There's a problem with AWS Textract or related services.

**Common scenarios**:
- AWS Textract service is temporarily unavailable
- Network connectivity issues
- AWS credential or permission problems

**How to fix it**:
1. **Wait and retry**: AWS service issues are usually temporary - wait a few minutes and try again
2. **Check AWS status**: Visit [AWS Service Health Dashboard](https://status.aws.amazon.com/) for any reported issues
3. **Verify your connection**: Test your internet connection and try accessing other services
4. **Check credentials**: Ensure your AWS credentials are still valid and have the necessary permissions

## Usage Examples

### Example 1: Successful Job Completion

**Input**:
```
Job Id: "abc123-textract-job-001"
```

**Output**:
```json
{
  "keyValuePairs": {
    "Invoice Number": "INV-2024-001",
    "Date": "2024-01-15",
    "Total Amount": "$1,250.00"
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

### Example 2: Job Still Processing

**Input**:
```
Job Id: "def456-textract-job-002"
```

**Output**:
```json
{
  "Job Status:": "IN_PROGRESS"
}
```

**Action**: Wait and retry the request later

### Example 3: Job Failed

**Input**:
```
Job Id: "ghi789-textract-job-003"
```

**Output**:
```json
{
  "Job Status:": "FAILED"
}
```

**Action**: Investigate the original document and resubmit if necessary

### Example 4: Invalid Job ID

**Input**:
```
Job Id: "invalid-job-id"
```

**Error**: "Invalid Job Id."

**Resolution**: Use a valid job ID from Process Files request

## Business Rules

1. **Job ID Dependency**: Job ID must originate from Process Files catalog request
2. **Single Use**: Job results can typically be retrieved multiple times until expiration
3. **Status Polling**: May require multiple calls until job completion
4. **Result Persistence**: Results remain available for a limited time after completion
5. **Cross-Request Compatibility**: Only works with job IDs from Process Files, not other requests

## Limitations

1. **Job Expiration**: Results may expire after a certain period
2. **Job ID Specificity**: Only accepts job IDs from Process Files request
3. **Processing Time**: Large documents may take several minutes to complete
4. **Status Dependency**: Returns different data based on job status
5. **No Partial Results**: Results only available when job fully completes

## Best Practices

### 1. **Polling Strategy**
Implement exponential backoff for checking job status to avoid excessive API calls

### 2. **Job ID Storage**
Store job IDs securely and associate them with original requests

### 3. **Status Handling**
Handle all possible job statuses (IN_PROGRESS, SUCCEEDED, FAILED)

### 4. **Error Recovery**
Implement retry logic for failed jobs with new Process Files requests

### 5. **Result Caching**
Cache successful results to avoid repeated API calls

## Common Use Cases

### 1. **Batch Processing Workflow**
```
Scenario: Monitor multiple document processing jobs
Action: Poll each job ID until completion
Result: Collect all results when jobs finish
```

### 2. **Long Document Processing**
```
Scenario: Process large PDF with many pages
Action: Submit via Process Files, then monitor job status
Result: Complete document analysis when ready
```

### 3. **Automated Processing Pipeline**
```
Scenario: Integrate with workflow automation
Action: Submit jobs, poll status, trigger next steps on completion
Result: Seamless document processing workflow
```

## Related Catalog Requests

- [Process Files](/pages/ProcessFiles.md) - Required to generate job IDs for this request
- [Process File](/pages/ProcessFile.md) - Synchronous alternative for smaller documents
- [Get Result By Job Id With Location](/pages/GetResultByJobIdWithLocation.md) - Similar functionality with coordinate data

## Technical Implementation

### Helper Class
- **Class**: DataProcessor
- **Package**: app.krista.extensions.essentials.ocr.aws_textract.impl.extractor
- **Method**: extractKeyValMapForPdfOrImageUsingJobId()
- **Service**: Textract.getResultByJobId()

### Job Status Flow
1. Job ID validation
2. AWS Textract job status check
3. Result retrieval (if complete)
4. Status or data return

### Telemetry Metrics
- Job completion tracking
- Error rate monitoring
- Processing time measurement

## Troubleshooting

### Issue: "Invalid Job Id."
**Cause**: Incorrect or expired job ID  
**Solution**: 
1. Verify job ID from Process Files response
2. Check for typos or formatting issues
3. Ensure job hasn't expired

### Issue: Job stuck in "IN_PROGRESS"
**Cause**: Long processing time or service issues  
**Solution**: 
1. Wait longer for complex documents
2. Check AWS service status
3. Consider document size and complexity

### Issue: Job returns "FAILED" status
**Cause**: Document processing failure  
**Solution**: 
1. Check original document quality
2. Verify document format is supported
3. Retry with Process Files request

### Issue: Empty results from successful job
**Cause**: No extractable content in document  
**Solution**: 
1. Verify document contains text or forms
2. Check document quality and resolution
3. Try with different document format

## See Also

- [Process Files](/pages/ProcessFiles.md) - Generate job IDs for this request
- [Extension Configuration](/pages/ExtensionConfiguration.md) - Setup requirements
- [Authentication](/pages/Authentication.md) - AWS permissions needed
