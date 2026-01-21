# Krista AWS Textract Extension

## Overview

The AWS Textract Extension enables Krista to perform advanced Optical Character Recognition (OCR) operations on documents using Amazon's Textract service. This extension extracts text, key-value pairs, tables, and form data from images and PDF documents with high accuracy and supports various document formats.

## Key Features

✅ **Document Text Extraction**: Extract plain text from images and PDF documents
✅ **Key-Value Pair Detection**: Identify and extract form fields and their values
✅ **Table Extraction**: Extract structured table data with rows and columns
✅ **Multi-Format Support**: Process PNG, JPG, JPEG, and PDF files
✅ **Asynchronous Processing**: Handle large documents with job-based processing
✅ **Location Data**: Get bounding box coordinates for extracted elements
✅ **Batch Processing**: Process multiple files simultaneously
✅ **User-Friendly Error Messages**: Clear, actionable error messages with troubleshooting guidance

## Quick Start Guide

### Prerequisites
- AWS Account with Textract service access
- AWS IAM user with appropriate permissions
- Access Key and Secret Key credentials

### Getting Started
1. **Set up AWS credentials** - [Creating AWS IAM User](/pages/CreatingAWSApp.md)
2. **Configure the extension** - [Extension Configuration](/pages/ExtensionConfiguration.md)
3. **Authenticate with AWS** - [Authentication Guide](/pages/Authentication.md)
4. **Start processing documents** - Choose from 7 available catalog requests

## Documentation Structure

### 📚 Getting Started
- [Extension Configuration](/pages/ExtensionConfiguration.md) - Setup parameters and configuration
- [Authentication](/pages/Authentication.md) - AWS IAM authentication and security
- [Creating AWS IAM User](/pages/CreatingAWSApp.md) - Step-by-step AWS setup guide

### 🔄 Document Processing Operations
- [Process File](/pages/ProcessFile.md) - Extract data from single documents
- [Process Files](/pages/ProcessFiles.md) - Batch process multiple documents
- [Get Result By Job Id](/pages/GetResultByJobId.md) - Retrieve batch processing results

### 📝 Text Extraction Operations
- [Process Files For Text](/pages/ProcessFilesForText.md) - Extract plain text from documents
- [Get Text File By Job Id](/pages/GetTextFileByJobId.md) - Retrieve text extraction results

### 📍 Location-Aware Operations
- [Process File For Location](/pages/ProcessFileForLocation.md) - Extract data with coordinates
- [Process Large File With Location](/pages/ProcessLargeFileWithLocation.md) - Batch process with coordinates
- [Get Result By Job Id With Location](/pages/GetResultByJobIdWithLocation.md) - Retrieve location-aware results

## Support & Resources

- **Extension Version**: 2.0.2
- **Developer**: Aradhya Gudadhe
- **Krista Service APIs Java**: 1.0.98
- **Global Catalog Version**: 1.0.44
- **Appliance Release Version**: 3.3.1

### 🔧 Support & Troubleshooting
- [Troubleshooting Guide](/pages/Troubleshooting.md) - Comprehensive troubleshooting with step-by-step solutions

### Additional Resources
- [Release Notes](/pages/ReleaseNotes.md) - Version history and updates
- [AWS Textract Documentation](https://docs.aws.amazon.com/textract/) - Official AWS documentation

---

> **💡 Tip**: Start with the [Process File](/pages/ProcessFile.md) catalog request for simple document processing, or use [Process Files](/pages/ProcessFiles.md) for handling larger documents and batch operations.
