# Extension Configuration

## Overview

This guide provides comprehensive instructions for configuring the AWS Textract Extension in Krista. The extension requires AWS IAM credentials to authenticate with Amazon Textract service and perform OCR operations on documents.

## Configuration Parameters

The following parameters are required to configure the AWS Textract Extension:

| Parameter | Type | Required | Description | Example |
|-----------|------|----------|-------------|---------|
| Access Key | Text | Yes | AWS IAM Access Key ID for authentication | "AKIAIOSFODNN7EXAMPLE" |
| Secret Key | Text | Yes | AWS IAM Secret Access Key for authentication | "wJalrXUtnFEMI/K7MDENG/bPxRfiCYEXAMPLEKEY" |

## Step-by-Step Setup

### 1. Prerequisites

Before configuring the extension, ensure you have:
- AWS Account with Textract service access
- AWS IAM user with appropriate permissions
- Access Key and Secret Key credentials

> **📝 Note**: If you don't have AWS credentials yet, follow the [Creating AWS IAM User](/pages/CreatingAWSApp.md) guide first.

### 2. Navigate to Catalog Section

1. Open Krista Studio
2. Navigate to the **Catalog** section
   ![Catalog Navigation](../_media/ExtensionConfiguration_catalog.png)

### 3. Access Essentials Ecosystem

1. Click on the **"Essentials"** ecosystem
   ![Essentials Ecosystem](../_media/ExtensionConfiguration_essentials.png)

### 4. Select OCR Domain

1. Navigate to the **"OCR"** domain
   ![OCR Domain](../_media/ExtensionConfiguration_OCR.png)

### 5. Choose Textract Extension

1. Click on the **AWS Textract Extension**
   ![Textract Extension](../_media/ExtensionConfiguration_Textract.png)

### 6. Add to Workspace

1. Click **"Add to Workspace"** inside the extension
   ![Add to Workspace](../_media/ExtensionConfiguration_addToWorkspace.png)

### 7. Configure Credentials

1. In the setup page, enter your AWS credentials:
   - **Access Key**: Enter your AWS IAM Access Key ID
   - **Secret Key**: Enter your AWS IAM Secret Access Key
2. Click **"Validate Attributes"** to test the connection
3. After successful validation, your AWS Textract extension is ready to use
   ![Setup Page](../_media/ExtensionConfiguration_setUpPage.png)

## Authentication Type Selection

The AWS Textract Extension uses **AWS IAM Authentication** with Access Keys:

### AWS IAM Access Keys
- **Type**: Programmatic access credentials
- **Components**: Access Key ID + Secret Access Key
- **Usage**: Direct API authentication with AWS services
- **Security**: Credentials are stored securely in Krista

> **⚠️ Warning**: Never share your Secret Access Key or commit it to version control systems.

## Security Considerations

### Best Practices

1. **Principle of Least Privilege**: Grant only the minimum permissions required for Textract operations
2. **Credential Rotation**: Regularly rotate your Access Keys (recommended every 90 days)
3. **Monitoring**: Enable AWS CloudTrail to monitor API usage
4. **Secure Storage**: Krista encrypts and securely stores your credentials

### Required AWS Permissions

Your IAM user must have the following permissions:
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
        },
        {
            "Effect": "Allow",
            "Action": [
                "s3:GetObject",
                "s3:PutObject"
            ],
            "Resource": "arn:aws:s3:::kristaocr/*"
        }
    ]
}
```

## Troubleshooting

### Common Configuration Issues

#### Issue: "Connection not established: Invalid Setup Parameters"
**Cause**: Invalid Access Key or Secret Key
**Resolution**:
1. Verify your AWS credentials are correct
2. Ensure the IAM user has Textract permissions
3. Check if the Access Key is active in AWS Console

#### Issue: "Missing required attributes"
**Cause**: Empty or missing Access Key or Secret Key fields
**Resolution**:
1. Ensure both Access Key and Secret Key fields are filled
2. Remove any leading/trailing spaces from the credentials
3. Verify the credentials are not expired

#### Issue: Validation fails with authentication error
**Cause**: Insufficient IAM permissions
**Resolution**:
1. Review the [Required AWS Permissions](#required-aws-permissions) section
2. Attach the necessary policies to your IAM user
3. Wait a few minutes for permission changes to propagate

#### Issue: Extension works intermittently
**Cause**: Rate limiting or temporary AWS service issues
**Resolution**:
1. Check AWS Service Health Dashboard
2. Implement retry logic in your workflows
3. Consider using batch processing for multiple documents

### Validation Process

The extension performs the following validation steps:

1. **Credential Format Check**: Validates Access Key and Secret Key format
2. **Connection Test**: Attempts to connect to AWS Textract service
3. **Permission Verification**: Tests basic Textract API access
4. **Service Availability**: Confirms Textract service is accessible

> **💡 Tip**: If validation fails, check the AWS Service Health Dashboard for any ongoing service issues in your region.

## Next Steps

After successful configuration:

1. **Test the Extension**: Try the [Process File](/pages/ProcessFile.md) catalog request with a sample document
2. **Review Authentication**: Read the [Authentication Guide](/pages/Authentication.md) for security best practices
3. **Explore Catalog Requests**: Browse available operations in the documentation structure

## See Also

- [Authentication](/pages/Authentication.md) - Detailed authentication information
- [Creating AWS IAM User](/pages/CreatingAWSApp.md) - AWS setup guide
- [Process File](/pages/ProcessFile.md) - Test your configuration with a simple request