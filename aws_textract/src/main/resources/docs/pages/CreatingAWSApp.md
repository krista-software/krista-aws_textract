# Creating AWS IAM User

## Overview

This guide provides step-by-step instructions for creating an AWS IAM user with the necessary permissions to use the AWS Textract Extension. You will create programmatic access credentials (Access Key and Secret Key) that the extension uses to authenticate with AWS services.

## Prerequisites

Before starting, ensure you have:
- An active AWS account
- Administrative access to AWS IAM console
- Understanding of AWS IAM concepts (users, policies, permissions)

## Step-by-Step Instructions

### Step 1: Access AWS IAM Console

1. Sign in to the **AWS Management Console**
2. Navigate to the **IAM console** at https://console.aws.amazon.com/iam/
3. Ensure you're in the correct AWS region for your organization

### Step 2: Navigate to Users Section

1. In the IAM console navigation pane, click **"Users"**
   ![Users Navigation](../_media/CreatingAWSApp_click_users.png)

### Step 3: Create New User (if needed)

If you need to create a new IAM user:

1. Click **"Create user"** button
2. Enter a descriptive username (e.g., "krista-textract-user")
3. Select **"Programmatic access"** for access type
4. Click **"Next: Permissions"**

### Step 4: Attach Textract Permissions

1. Choose **"Attach existing policies directly"**
2. Search for and select the following AWS managed policies:
   - `AmazonTextractFullAccess` (or create a custom policy with minimal permissions)
3. If using S3 for large file processing, also attach:
   - Custom policy for S3 bucket access (see [Required Permissions](#required-permissions))

### Step 5: Select Existing User

If using an existing IAM user:

1. Choose the name of the user who will authenticate with AWS for the extension
   ![User Selection](../_media/CreatingAWSApp_users_tab.png)

### Step 6: Access Security Credentials

1. Click on the **"Security credentials"** tab
   ![Security Credentials](../_media/CreatingAWSApp_security_credentials.png)

### Step 7: Create Access Key

1. In the Access keys section, click **"Create access key"**
   ![Create Access Key](../_media/CreatingAWSApp_create_accessKey.png)

### Step 8: Choose Use Case

1. Select the appropriate use case for your access key:
   - Choose **"Application running outside AWS"** for Krista extension
   - Add a description tag (optional but recommended)
   ![Choose Environment](../_media/CreatingAWSApp_choose_environment.png)

### Step 9: Retrieve Credentials

1. **Important**: This is your only opportunity to view the Secret Access Key
2. Copy both the **Access Key ID** and **Secret Access Key**
3. Store them securely (consider using a password manager)
4. Click **"Download .csv file"** for backup (optional)
   ![Final Credentials](../_media/CreatingAWSApp_final.png)

> **⚠️ Critical Security Note**: Never share your Secret Access Key or commit it to version control. Store it securely and treat it like a password.

## Required Permissions

### Minimal Custom Policy

For enhanced security, create a custom policy with only required permissions:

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

### Policy Creation Steps

1. In IAM console, go to **"Policies"**
2. Click **"Create policy"**
3. Choose **"JSON"** tab
4. Paste the policy above
5. Name it "KristaTextractPolicy"
6. Attach to your IAM user

## Verification

### Test Your Credentials

After creating the access key, verify it works:

1. **Using AWS CLI** (if installed):
   ```bash
   aws configure set aws_access_key_id YOUR_ACCESS_KEY
   aws configure set aws_secret_access_key YOUR_SECRET_KEY
   aws sts get-caller-identity
   ```

2. **Using Krista Extension**:
   - Configure the extension with your credentials
   - Run the validation process
   - Test with a simple document

## Security Best Practices

### 1. **Credential Management**
- Store credentials securely
- Never hardcode credentials in applications
- Use environment variables or secure configuration management
- Rotate credentials regularly (every 90 days)

### 2. **Access Monitoring**
- Enable AWS CloudTrail for API logging
- Monitor unusual access patterns
- Set up billing alerts for unexpected usage
- Review access logs regularly

### 3. **Principle of Least Privilege**
- Grant only necessary permissions
- Use resource-level restrictions when possible
- Implement IP restrictions if required
- Consider using IAM roles for enhanced security

## Troubleshooting

### Common Issues

#### Issue: "User does not exist" error
**Cause**: Incorrect username or user not created
**Resolution**: Verify the user exists in IAM console

#### Issue: "Access denied" when creating access key
**Cause**: Insufficient permissions to manage IAM
**Resolution**: Ensure you have IAM administrative permissions

#### Issue: "Policy not found" error
**Cause**: Custom policy not properly created
**Resolution**: Verify policy syntax and attachment

#### Issue: Cannot see Secret Access Key
**Cause**: Navigated away from creation page
**Resolution**: Create a new access key (deactivate old one first)

## Next Steps

After successfully creating your AWS IAM user and access keys:

1. **Configure the Extension**: Use the [Extension Configuration](/pages/ExtensionConfiguration.md) guide
2. **Test Authentication**: Follow the [Authentication](/pages/Authentication.md) guide
3. **Start Processing**: Try the [Process File](/pages/ProcessFile.md) catalog request

## See Also

- [Extension Configuration](/pages/ExtensionConfiguration.md) - Configure the extension with your credentials
- [Authentication](/pages/Authentication.md) - Detailed authentication information
- [AWS IAM User Guide](https://docs.aws.amazon.com/IAM/latest/UserGuide/id_users.html) - Official AWS documentation
- [AWS Security Best Practices](https://docs.aws.amazon.com/IAM/latest/UserGuide/best-practices.html) - AWS security recommendations