/*
 * Aws Textract Extension for Krista
 * Copyright (C) 2025 Krista Software
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>. 
 */

package app.krista.extensions.essentials.ocr.aws_textract.impl.util;

import java.util.Set;

public final class TextractConstants {

    private TextractConstants() {
    }

    public static final String CONTENT_TYPE = "plain/text";
    public static final String S3_BUCKET = "kristaocr";
    public static final String TABLES = "TABLES";
    public static final String TABLE = "TABLE";
    public static final String FORMS = "FORMS";
    public static final Set<String> VALID_KEY_NAMES = Set.of("number", "address", "name", "city", "phone", "state", "no.", "co.", "zip", "code", ":", "-");
    public static final String KEY_VAL_SET = "KEY_VALUE_SET";
    public static final String KEY = "KEY";
    public static final String VALUE = "VALUE";
    public static final String UNMAPPED = "Unmapped ";
    public static final String HANDWRITING = "HANDWRITING";
    public static final String PRINTED = "PRINTED";
    public static final String WORD = "WORD";
    public static final String LINE = "LINE";
    public static final String CHILD = "CHILD";
    public static final String SELECTION_ELEMENT = "SELECTION_ELEMENT";
    public static final String SELECTED = "SELECTED";
    public static final String NOT_SELECTED = "NOT_SELECTED";
    public static final String SUCCEEDED = "SUCCEEDED";
    public static final String PARTIAL_SUCCESS = "PARTIAL_SUCCESS";
    public static final String IN_PROGRESS = "IN_PROGRESS";
    public static final String FAILED = "FAILED";
    public static final String ACCESS_KEY = "Access Key";
    public static final String SECRET_KEY = "Secret Key";
    public static final String MEDIA_URL = "http://platform:9991";
    public static final String CELL = "CELL";
    public static final String USER_METADATA_KEY = "OCR";
    public static final String USER_METADATA_VALUE = "Form Details";
    public static final String INVALID_JOB_ID = "The provided Job ID is invalid or has expired. Please verify the Job ID from your recent 'Process Files' request and try again. If the issue persists, submit a new processing request.";
    public static final String UNSUPPORTED = "This document format is not supported by AWS Textract. Please use supported formats: PDF, PNG, JPEG, or TIFF. For Word documents (.docx), please convert to PDF first.";
    public static final String SUCCESS = "SUCCESS";
    public static final String STATUS = "Status";

    // AWS Textract API Configuration
    public static final int MAX_RESULTS_PER_PAGE = 1000;

    // Additional user-friendly error messages
    public static final String MISSING_INPUT_FILE = "No input file was provided. Please select a valid document file (PDF, PNG, JPEG, or TIFF) and try again.";
    public static final String MISSING_ACCESS_KEY = "AWS Access Key is required but not provided. Please configure your AWS Access Key in the extension settings.";
    public static final String MISSING_SECRET_KEY = "AWS Secret Key is required but not provided. Please configure your AWS Secret Key in the extension settings.";
    public static final String MISSING_REQUIRED_ATTRIBUTES = "Required AWS credentials are missing. Please ensure both Access Key and Secret Key are configured in the extension settings.";
    public static final String CONNECTION_FAILED = "Unable to connect to AWS Textract service. Please verify your AWS credentials are correct and you have proper permissions for Textract and S3 services.";
    public static final String THREAD_INTERRUPTED = "The document processing was interrupted. Please try again. If the issue persists, check your network connection and AWS service status.";
    public static final String PROCESSING_ERROR = "An error occurred while processing your document. Please verify the file is not corrupted and try again. If the problem continues, contact support.";

}
