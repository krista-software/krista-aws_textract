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

package app.krista.extensions.essentials.ocr.aws_textract.impl.service;

import app.krista.extensions.essentials.ocr.aws_textract.impl.util.TextractConstants;
import com.amazonaws.auth.AWSStaticCredentialsProvider;
import com.amazonaws.auth.BasicAWSCredentials;
import com.amazonaws.regions.Regions;
import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.AmazonS3ClientBuilder;
import com.amazonaws.services.s3.model.ObjectMetadata;
import com.amazonaws.services.s3.model.PutObjectRequest;
import com.amazonaws.services.textract.AmazonTextract;
import com.amazonaws.services.textract.AmazonTextractClientBuilder;
import com.amazonaws.services.textract.model.*;
import com.amazonaws.util.IOUtils;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;

public final class Textract {
    private final String accessKey;
    private final String secretKey;
    private final AmazonTextract textractClient;
    private final AmazonS3 s3Client;

    public Textract(String accessKey, String secretKey) {
        this.accessKey = accessKey;
        this.secretKey = secretKey;

        // Create AWS credentials once
        BasicAWSCredentials credentials = new BasicAWSCredentials(accessKey, secretKey);
        AWSStaticCredentialsProvider credentialsProvider = new AWSStaticCredentialsProvider(credentials);

        // Initialize Textract client once for reuse
        this.textractClient = AmazonTextractClientBuilder.standard()
                .withCredentials(credentialsProvider)
                .withRegion(Regions.US_EAST_1)
                .build();

        // Initialize S3 client once for reuse
        this.s3Client = AmazonS3ClientBuilder.standard()
                .withCredentials(credentialsProvider)
                .withRegion(Regions.US_EAST_1)
                .build();
    }

    public AnalyzeDocumentResult processApplicationUsingTextractToAnalyze(File file) throws IOException {
        ByteBuffer imageBytes;
        try (InputStream inputStream = new FileInputStream(file)) {
            imageBytes = ByteBuffer.wrap(IOUtils.toByteArray(inputStream));
        }
        AnalyzeDocumentRequest request = getAnalyzeDocumentRequest(imageBytes);
        return textractClient.analyzeDocument(request);
    }

    private AnalyzeDocumentRequest getAnalyzeDocumentRequest(ByteBuffer imageBytes) {
        return new AnalyzeDocumentRequest().withFeatureTypes(TextractConstants.TABLES, TextractConstants.FORMS)
                .withDocument(new Document()
                        .withBytes(imageBytes));
    }

    public String processFileUsingTextractToAnalyze(File file) throws IOException {
        StartDocumentAnalysisRequest request = getDocumentAnalysisRequest(file);
        return textractClient.startDocumentAnalysis(request).getJobId();
    }

    private StartDocumentAnalysisRequest getDocumentAnalysisRequest(File file) {
        S3Object s3Object = uploadS3Object(file);
        DocumentLocation documentLocation = new DocumentLocation().withS3Object(s3Object);
        return new StartDocumentAnalysisRequest().withFeatureTypes(TextractConstants.TABLES, TextractConstants.FORMS).withDocumentLocation(documentLocation);
    }

    public GetDocumentAnalysisResult getResultByJobId(String jobId, String nextToken) {
        GetDocumentAnalysisRequest request = new GetDocumentAnalysisRequest().withJobId(jobId);
        request.setMaxResults(TextractConstants.MAX_RESULTS_PER_PAGE);
        if (nextToken != null) {
            request.setNextToken(nextToken);
        }
        return textractClient.getDocumentAnalysis(request);
    }


    private S3Object uploadS3Object(File file) {
        S3Object s3Object = new S3Object();
        PutObjectRequest request = new PutObjectRequest(TextractConstants.S3_BUCKET, file.getAbsolutePath(), file);
        ObjectMetadata metadata = getObjectMetadata();
        request.setMetadata(metadata);
        s3Client.putObject(request);
        return configureS3Object(file, s3Object);
    }

    private ObjectMetadata getObjectMetadata() {
        ObjectMetadata metadata = new ObjectMetadata();
        metadata.setContentType(TextractConstants.CONTENT_TYPE);
        metadata.addUserMetadata(TextractConstants.USER_METADATA_KEY, TextractConstants.USER_METADATA_VALUE);
        return metadata;
    }

    private S3Object configureS3Object(File file, S3Object s3Object) {
        s3Object.setBucket(TextractConstants.S3_BUCKET);
        s3Object.setName(file.getAbsolutePath());
        return s3Object;
    }

    public String processFileUsingTextractToDetect(File file) {
        StartDocumentTextDetectionRequest request = getStartDocumentTextDetectionRequest(file);
        return textractClient.startDocumentTextDetection(request).getJobId();
    }

    private StartDocumentTextDetectionRequest getStartDocumentTextDetectionRequest(File file) {
        S3Object s3Object = uploadS3Object(file);
        DocumentLocation documentLocation = new DocumentLocation().withS3Object(s3Object);
        return new StartDocumentTextDetectionRequest()
                .withDocumentLocation(documentLocation);
    }

    public GetDocumentTextDetectionResult getTextResultByJobId(String jobId, String nextToken) {
        GetDocumentTextDetectionRequest request = new GetDocumentTextDetectionRequest().withJobId(jobId);
        request.setMaxResults(TextractConstants.MAX_RESULTS_PER_PAGE);
        if (nextToken != null) {
            request.setNextToken(nextToken);
        }
        return textractClient.getDocumentTextDetection(request);
    }

}
