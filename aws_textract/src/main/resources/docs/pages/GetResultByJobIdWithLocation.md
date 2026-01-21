# Get Result By Job Id With Location

## Overview

Retrieves the processing results with location data for a document analysis job initiated by the Process Large File With Location catalog request. Returns extracted data with bounding box coordinates when processing is complete.

## Request Details

- **Area**: OCR
- **Type**: CHANGE_SYSTEM
- **Retry Support**: ✅ Yes (supports polling until job completion)

## Input Parameters

| Parameter Name | Type | Required | Description | Example |
|----------------|------|----------|-------------|---------|
| Job Id | Text | Yes | AWS Textract job identifier from Process Large File With Location request | "location-job-abc123-contract" |

### Parameter Details

#### Job Id
- **Source**: Must be obtained from [Process Large File With Location](/pages/ProcessLargeFileWithLocation.md) catalog request
- **Format**: AWS-generated unique identifier string
- **Validity**: Job IDs remain valid until results are retrieved or expire
- **Case Sensitive**: Exact match required

## Output Parameters

| Parameter Name | Type | Description |
|----------------|------|-------------|
| Data | FreeForm | Job status and extracted document data with location coordinates (when complete) |

### Output Structure

The Data contains different information based on job status:

#### Successful Completion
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
  },
  "tables": [
    {
      "rows": [
        {
          "cells": [
            {
              "text": "Item",
              "boundingBox": {...}
            }
          ]
        }
      ]
    }
  ]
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
| Job ID format validation | "Invalid Job Id." | Verify job ID is correct and from Process Large File With Location |
| Job ID existence check | "Invalid Job Id." | Ensure job ID exists and hasn't expired |
| Empty/null job ID | "Job Id is required" | Provide a valid job ID parameter |

## Error Handling

### Input Errors (INPUT_ERROR)
**Cause**: Invalid or missing job ID  
**Error Messages**:
- "Invalid Job Id."
- "Job Id is required"

**Resolution**: 
1. Verify job ID was obtained from Process Large File With Location request
2. Check for typos in job ID
3. Ensure job ID hasn't expired

### Logic Errors (LOGIC_ERROR)
**Cause**: Job processing issues  
**Common Scenarios**:
- Job failed during processing
- Document couldn't be processed with location data
- Location extraction errors

**Resolution**:
1. Check job status for failure details
2. Retry the original Process Large File With Location request
3. Verify document quality and format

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

### Example 1: Successful Job with Location Data

**Input**:
```
Job Id: "location-job-abc123-contract"
```

**Output**:
```json
{
  "keyValuePairs": {
    "Contract Number": {
      "value": "CNT-2024-001",
      "confidence": 0.98,
      "boundingBox": {
        "left": 0.15,
        "top": 0.1,
        "width": 0.2,
        "height": 0.04
      }
    },
    "Effective Date": {
      "value": "2024-01-15",
      "confidence": 0.95,
      "boundingBox": {
        "left": 0.15,
        "top": 0.15,
        "width": 0.18,
        "height": 0.04
      }
    }
  },
  "tables": [
    {
      "rows": [
        {
          "cells": [
            {
              "text": "Service",
              "confidence": 0.99,
              "boundingBox": {
                "left": 0.1,
                "top": 0.3,
                "width": 0.15,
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

### Example 2: Job Still Processing

**Input**:
```
Job Id: "location-job-def456-large-form"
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
Job Id: "location-job-ghi789-corrupted"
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
Job Id: "invalid-location-job-id"
```

**Error**: "Invalid Job Id."

**Resolution**: Use a valid job ID from Process Large File With Location request

## Business Rules

1. **Job ID Dependency**: Job ID must originate from Process Large File With Location catalog request
2. **Location Data Included**: All extracted elements include bounding box coordinates
3. **Status Polling**: May require multiple calls until job completion
4. **Result Persistence**: Results remain available for a limited time after completion
5. **Cross-Request Compatibility**: Only works with job IDs from Process Large File With Location

## Limitations

1. **Job Expiration**: Results may expire after a certain period
2. **Job ID Specificity**: Only accepts job IDs from Process Large File With Location request
3. **Processing Time**: Large documents with location processing may take longer
4. **Coordinate Precision**: Accuracy depends on document quality and complexity
5. **No Partial Results**: Results only available when job fully completes

## Best Practices

### 1. **Polling Strategy**
Implement exponential backoff for checking job status to avoid excessive API calls

### 2. **Location Data Handling**
Properly process and validate bounding box coordinates for UI applications

### 3. **Status Monitoring**
Handle all possible job statuses (IN_PROGRESS, SUCCEEDED, FAILED)

### 4. **Coordinate Validation**
Validate location coordinates are within expected ranges (0.0 to 1.0)

### 5. **Result Caching**
Cache successful results with location data to avoid repeated API calls

## Common Use Cases

### 1. **Interactive Document Viewer**
```
Scenario: Create clickable document interface with extracted data
Action: Poll job status and retrieve results with coordinates
Result: Interactive overlay with precise element positioning
```

### 2. **Document Validation Workflow**
```
Scenario: Verify extraction accuracy by highlighting source locations
Action: Monitor job completion and display extraction regions
Result: Visual validation with bounding box overlays
```

### 3. **Automated Form Processing with Mapping**
```
Scenario: Process forms and map fields to specific document locations
Action: Submit jobs, poll status, retrieve location-aware results
Result: Precise field mapping for data validation
```

## Related Catalog Requests

- [Process Large File With Location](/pages/ProcessLargeFileWithLocation.md) - Required to generate job IDs for this request
- [Get Result By Job Id](/pages/GetResultByJobId.md) - Similar functionality without location data
- [Process File For Location](/pages/ProcessFileForLocation.md) - Synchronous alternative for smaller documents

## Technical Implementation

### Helper Class
- **Class**: DataProcessor
- **Package**: app.krista.extensions.essentials.ocr.aws_textract.impl.extractor
- **Method**: extractPDFResultsWithLocation()
- **Service**: Textract.getResultByJobId()

### Job Status Flow
1. Job ID validation
2. AWS Textract job status check
3. Location-aware result retrieval (if complete)
4. Coordinate processing and data return

### Location Processing
- **Coordinate System**: Normalized coordinates (0.0 to 1.0)
- **Bounding Box Format**: Left, Top, Width, Height
- **Result Processing**: DocumentResult.processResultWithLocation()

## Troubleshooting

### Issue: "Invalid Job Id."
**Cause**: Incorrect or expired job ID  
**Solution**: 
1. Verify job ID from Process Large File With Location response
2. Check for typos or formatting issues
3. Ensure job hasn't expired

### Issue: Job stuck in "IN_PROGRESS"
**Cause**: Long processing time for large documents with location data  
**Solution**: 
1. Wait longer for complex documents
2. Check AWS service status
3. Consider document size and complexity

### Issue: Job returns "FAILED" status
**Cause**: Document processing failure  
**Solution**: 
1. Check original document quality
2. Verify document format is supported
3. Retry with Process Large File With Location request

### Issue: Missing or inaccurate location data
**Cause**: Poor document quality or processing issues  
**Solution**: 
1. Verify document quality and resolution
2. Check for proper document alignment
3. Try with different document format

### Issue: Coordinate values outside expected range
**Cause**: Processing errors or document format issues  
**Solution**: 
1. Validate coordinate normalization
2. Check document dimensions and format
3. Verify extraction accuracy

## See Also

- [Process Large File With Location](/pages/ProcessLargeFileWithLocation.md) - Generate job IDs for this request
- [Extension Configuration](/pages/ExtensionConfiguration.md) - Setup requirements
- [Authentication](/pages/Authentication.md) - AWS permissions needed
