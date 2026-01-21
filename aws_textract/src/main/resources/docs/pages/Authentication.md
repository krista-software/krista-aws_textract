# Authentication

## Overview

The AWS Textract Extension uses AWS Identity and Access Management (IAM) for authentication and authorization. This document provides comprehensive information about authentication modes, security best practices, and troubleshooting authentication issues.

## Authentication Modes

### AWS IAM Access Keys Authentication

The extension uses **programmatic access** through AWS IAM Access Keys for authentication:

- **Access Key ID**: Public identifier for your AWS account credentials
- **Secret Access Key**: Private key used to sign API requests
- **Authentication Method**: AWS Signature Version 4 (SigV4)
- **Scope**: Global AWS service access based on IAM permissions

#### When to Use IAM Access Keys
- ✅ **Recommended for**: Production environments, automated workflows
- ✅ **Best for**: Server-to-server communication, extension integrations
- ✅ **Security**: Supports fine-grained permissions through IAM policies
- ✅ **Scalability**: No user interaction required for authentication

## AWS IAM Permissions and Scopes

### Required AWS Permissions

The extension requires the following IAM permissions to function properly:

#### Core Textract Permissions
```json
{
    "Version": "2012-10-17",
    "Statement": [
        {
            "Effect": "Allow",
            "Action": [
                "textract:AnalyzeDocument",
                "textract:StartDocumentAnalysis", 
                "textract:GetDocumentAnalysis",
                "textract:StartDocumentTextDetection",
                "textract:GetDocumentTextDetection"
            ],
            "Resource": "*"
        }
    ]
}
```

#### S3 Permissions (for large file processing)
```json
{
    "Effect": "Allow",
    "Action": [
        "s3:GetObject",
        "s3:PutObject"
    ],
    "Resource": "arn:aws:s3:::kristaocr/*"
}
```

### Permission Levels Explained

| Permission | Purpose | Required For |
|------------|---------|--------------|
| `textract:AnalyzeDocument` | Process single documents synchronously | Process File, Process File For Location |
| `textract:StartDocumentAnalysis` | Start asynchronous document analysis | Process Files, Process Large File With Location |
| `textract:GetDocumentAnalysis` | Retrieve analysis results | Get Result By Job Id, Get Result By Job Id With Location |
| `textract:StartDocumentTextDetection` | Start text detection jobs | Process Files For Text |
| `textract:GetDocumentTextDetection` | Retrieve text detection results | Get Text File By Job Id |
| `s3:GetObject` | Read files from S3 bucket | Large file processing operations |
| `s3:PutObject` | Upload files to S3 bucket | Large file processing operations |

## Authentication Flow

### AWS Signature Version 4 Process

The extension follows AWS's standard authentication flow:

1. **Request Preparation**
   - HTTP request is prepared with headers and payload
   - Timestamp is added to prevent replay attacks

2. **Signature Calculation**
   - Canonical request is created from HTTP request
   - String-to-sign is generated using request details
   - Signature is calculated using Secret Access Key

3. **Request Authorization**
   - Authorization header is added with Access Key ID and signature
   - Request is sent to AWS Textract service

4. **AWS Validation**
   - AWS validates the signature and timestamp
   - IAM permissions are checked for the requested action
   - Response is returned based on authorization result

### Credential Management

The extension handles credentials securely:

- **Storage**: Credentials are encrypted and stored in Krista's secure configuration
- **Transmission**: All API calls use HTTPS encryption
- **Memory**: Credentials are not logged or exposed in error messages
- **Rotation**: Supports credential rotation without service interruption

## Security Best Practices

### 1. **Principle of Least Privilege**
Grant only the minimum permissions required:
```json
{
    "Version": "2012-10-17",
    "Statement": [
        {
            "Effect": "Allow",
            "Action": [
                "textract:AnalyzeDocument",
                "textract:StartDocumentAnalysis",
                "textract:GetDocumentAnalysis"
            ],
            "Resource": "*",
            "Condition": {
                "StringEquals": {
                    "aws:RequestedRegion": "us-east-1"
                }
            }
        }
    ]
}
```

### 2. **Credential Rotation**
- Rotate Access Keys every 90 days
- Use AWS IAM credential rotation policies
- Test new credentials before deactivating old ones
- Monitor for any authentication failures during rotation

### 3. **Monitoring and Auditing**
- Enable AWS CloudTrail for API call logging
- Monitor unusual access patterns
- Set up alerts for authentication failures
- Review IAM access reports regularly

### 4. **Network Security**
- Use VPC endpoints for enhanced security (optional)
- Implement IP restrictions if required
- Ensure HTTPS-only communication

## Troubleshooting Authentication

### Common Authentication Issues

#### Issue: "Connection not established: Invalid Setup Parameters"
**Cause**: Invalid or expired Access Key/Secret Key  
**Common Scenarios**:
- Incorrect Access Key ID format
- Wrong Secret Access Key
- Expired or deactivated credentials
- Typos in credential entry

**Resolution**:
1. Verify credentials in AWS IAM Console
2. Check if Access Key is active
3. Ensure no extra spaces in credential fields
4. Test credentials using AWS CLI: `aws sts get-caller-identity`

#### Issue: "Access Denied" errors during operation
**Cause**: Insufficient IAM permissions  
**Common Scenarios**:
- Missing Textract permissions
- Incorrect resource ARNs
- Policy conditions not met
- Cross-account access issues

**Resolution**:
1. Review IAM policy attached to the user
2. Use AWS Policy Simulator to test permissions
3. Check for explicit deny statements
4. Verify resource-level permissions

#### Issue: "Invalid Job Id" errors
**Cause**: Authentication context lost or job not found  
**Common Scenarios**:
- Job created with different credentials
- Job expired or deleted
- Cross-region job access
- Service-level issues

**Resolution**:
1. Verify job was created with same credentials
2. Check job status in AWS Console
3. Ensure consistent AWS region usage
4. Implement proper error handling for job lifecycle

### Authentication Error Codes

| Error Code | Description | Resolution |
|------------|-------------|------------|
| `InvalidAccessKeyId` | Access Key ID not found | Verify Access Key ID is correct |
| `SignatureDoesNotMatch` | Invalid Secret Access Key | Check Secret Access Key value |
| `TokenRefreshRequired` | Credentials expired | Rotate Access Keys |
| `AccessDenied` | Insufficient permissions | Review IAM policies |
| `RequestExpired` | Request timestamp too old | Check system clock synchronization |

## See Also

- [Extension Configuration](/pages/ExtensionConfiguration.md) - Setup and configuration guide
- [Creating AWS IAM User](/pages/CreatingAWSApp.md) - AWS account setup
- [AWS IAM Best Practices](https://docs.aws.amazon.com/IAM/latest/UserGuide/best-practices.html) - Official AWS documentation
- [AWS Textract API Reference](https://docs.aws.amazon.com/textract/latest/dg/API_Reference.html) - API documentation
