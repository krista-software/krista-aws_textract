# Troubleshooting Guide

This guide helps you resolve common issues when using the AWS Textract extension.

## Quick Diagnosis

### 🔍 **Step 1: Identify the Error Type**

| Error Message Contains | Error Type | Jump To |
|----------------------|------------|---------|
| "document format not supported" | File Format Issue | [File Format Problems](#file-format-problems) |
| "No input file was provided" | Missing File | [File Input Issues](#file-input-issues) |
| "Job ID is invalid or has expired" | Job ID Problem | [Job ID Issues](#job-id-issues) |
| "Unable to connect to AWS" | Connection Problem | [Connection Issues](#connection-issues) |
| "AWS credentials" | Authentication Issue | [Authentication Problems](#authentication-problems) |
| "processing was interrupted" | Processing Error | [Processing Issues](#processing-issues) |

---

## Common Issues & Solutions

### File Format Problems

**🚨 Symptoms:**
- "This document format is not supported by AWS Textract..."
- Processing fails immediately
- Extension rejects the file

**✅ Solutions:**

1. **Check Supported Formats**
   - ✓ PDF (.pdf)
   - ✓ PNG (.png)
   - ✓ JPEG (.jpg, .jpeg)
   - ✓ TIFF (.tiff, .tif)
   - ❌ Word documents (.docx)
   - ❌ Excel files (.xlsx)
   - ❌ PowerPoint (.pptx)

2. **Convert Unsupported Files**
   - **Word to PDF**: File → Save As → PDF
   - **Excel to PDF**: File → Export → Create PDF/XPS
   - **Image formats**: Use online converters or image editing software

3. **Verify File Integrity**
   - Open the file in its native application
   - Ensure the file isn't corrupted
   - Try saving a new copy

### File Input Issues

**🚨 Symptoms:**
- "No input file was provided..."
- Empty or null file errors
- Processing starts but finds no content

**✅ Solutions:**

1. **Verify File Selection**
   - Ensure you've actually selected a file
   - Check that the file path is correct
   - Confirm the file exists and is accessible

2. **Check File Size**
   - **Synchronous processing**: Maximum 10 MB
   - **Asynchronous processing**: Maximum 500 MB
   - Use "Process Files" for larger documents

3. **File Permissions**
   - Ensure the file isn't locked by another application
   - Check that you have read permissions
   - Try copying the file to a different location

### Job ID Issues

**🚨 Symptoms:**
- "The provided Job ID is invalid or has expired..."
- Can't retrieve processing results
- Job status requests fail

**✅ Solutions:**

1. **Verify Job ID Accuracy**
   - Copy the complete Job ID from the processing response
   - Check for extra spaces or missing characters
   - Job IDs are case-sensitive

2. **Check Job Timing**
   - Job IDs expire after 24-48 hours
   - If expired, submit a new processing request
   - Don't reuse old Job IDs

3. **Troubleshoot Job Status**
   ```
   Job Status: IN_PROGRESS → Wait and retry
   Job Status: SUCCEEDED → Results available
   Job Status: FAILED → Check original document and resubmit
   ```

### Connection Issues

**🚨 Symptoms:**
- "Unable to connect to AWS Textract service..."
- Timeout errors
- Network-related failures

**✅ Solutions:**

1. **Check Internet Connection**
   - Verify you can access other websites
   - Test with a simple web request
   - Check for firewall or proxy issues

2. **Verify AWS Service Status**
   - Visit [AWS Service Health Dashboard](https://status.aws.amazon.com/)
   - Check Textract service status in your region
   - Look for any ongoing incidents

3. **Network Troubleshooting**
   - Try from a different network
   - Check corporate firewall settings
   - Ensure ports 443 (HTTPS) is open

### Authentication Problems

**🚨 Symptoms:**
- "AWS Access Key is required but not provided..."
- "AWS Secret Key is required but not provided..."
- "Unable to connect to AWS Textract service..."

**✅ Solutions:**

1. **Verify Credentials**
   - Double-check Access Key and Secret Key
   - Ensure no extra spaces or characters
   - Keys are case-sensitive

2. **Check AWS Permissions**
   Required permissions for your AWS user:
   ```
   textract:AnalyzeDocument
   textract:StartDocumentAnalysis
   textract:GetDocumentAnalysis
   textract:StartDocumentTextDetection
   textract:GetDocumentTextDetection
   s3:PutObject
   s3:GetObject
   ```

3. **Test Credentials**
   - Try using the credentials with AWS CLI
   - Verify the user account is active
   - Check if MFA is required

### Processing Issues

**🚨 Symptoms:**
- "An error occurred while processing your document..."
- "The document processing was interrupted..."
- Jobs fail during processing

**✅ Solutions:**

1. **Document Quality Check**
   - Ensure document contains readable text/images
   - Check for password protection
   - Verify document isn't corrupted

2. **Retry Strategy**
   - Wait a few minutes and try again
   - Try processing during off-peak hours
   - Break large documents into smaller sections

3. **Alternative Approaches**
   - Convert to a different supported format
   - Improve document quality (higher resolution, better contrast)
   - Remove any special formatting or protection

---

## Advanced Troubleshooting

### Enable Debug Logging

1. Check extension logs in Krista platform
2. Look for detailed error messages
3. Note any AWS service error codes

### Contact Support

When contacting support, include:
- Exact error message
- Steps to reproduce the issue
- File type and size you're trying to process
- Your AWS region
- Extension version
- Screenshots if helpful

---

## Prevention Tips

### 📋 **Best Practices**

1. **Always test with small files first**
2. **Use high-quality, clear documents**
3. **Keep AWS credentials secure and up-to-date**
4. **Monitor AWS service status before large processing jobs**
5. **Have backup processing strategies for critical documents**

### 🔄 **Regular Maintenance**

- Review and rotate AWS credentials periodically
- Test the extension with sample documents monthly
- Keep documentation bookmarked for quick reference
- Monitor AWS billing for unexpected charges
