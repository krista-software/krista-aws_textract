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

package app.krista.extensions.essentials.ocr.aws_textract.impl.extractor;

import app.krista.extension.executor.Invoker;
import app.krista.extensions.essentials.ocr.aws_textract.impl.processor.DocumentResult;
import app.krista.extensions.essentials.ocr.aws_textract.impl.service.KristaMediaClient;
import app.krista.extensions.essentials.ocr.aws_textract.impl.service.Textract;
import app.krista.extensions.essentials.ocr.aws_textract.impl.util.JobStatus;
import app.krista.extensions.essentials.ocr.aws_textract.impl.util.TextractConstants;
import app.krista.model.base.File;
import app.krista.model.base.FreeForm;
import com.amazonaws.services.textract.model.AnalyzeDocumentResult;
import com.amazonaws.services.textract.model.GetDocumentAnalysisResult;
import com.amazonaws.services.textract.model.InvalidJobIdException;
import com.amazonaws.services.textract.model.UnsupportedDocumentException;
import org.jvnet.hk2.annotations.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.inject.Inject;
import javax.inject.Named;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static app.krista.extensions.essentials.ocr.aws_textract.impl.util.TextractHelper.getFilesFromInputFile;

@Service
public final class DataProcessor {

    private final Textract textract;
    private final KristaMediaClient mediaClient;
    private final DocumentResult documentResult;

    private static final Logger LOGGER = LoggerFactory.getLogger(DataProcessor.class);

    @Inject
    public DataProcessor(@Named("self") Invoker invoker, KristaMediaClient mediaClient) {
        this.textract = new Textract((String) invoker.getAttributes().get(TextractConstants.ACCESS_KEY),
                (String) invoker.getAttributes().get(TextractConstants.SECRET_KEY));
        this.mediaClient = mediaClient;
        this.documentResult = new DocumentResult();
    }

    public Map<String, Object> extractKeyValMapForPdfOrImageUsingJobId(String jobId) {
        if (jobId == null || jobId.trim().isEmpty()) {
            LOGGER.warn("Job ID is null or empty, returning empty result");
            return Map.of();
        }
        return getProcessedResult(jobId);
    }

    private Map<String, Object> getProcessedResult(String jobId) {
        GetDocumentAnalysisResult result;
        try {
            result = textract.getResultByJobId(jobId, null);
            JobStatus status = JobStatus.from(result.getJobStatus());
            if (status.isComplete()) {
                return getKeyValueMapResult(jobId, result);
            } else {
                return Map.of("Job Status:", status.getMessage());
            }
        } catch (InvalidJobIdException cause) {
            throw new IllegalArgumentException(TextractConstants.INVALID_JOB_ID);
        } catch (IOException cause) {
            throw new IllegalArgumentException(TextractConstants.PROCESSING_ERROR + " Details: " + cause.getMessage(), cause);
        }
    }

    private Map<String, Object> getKeyValueMapResult(String jobId, GetDocumentAnalysisResult result)
            throws IOException {
        Map<String, Object> keyValueMap = new LinkedHashMap<>(documentResult.processGetDocumentAnalysisResult(result));
        while (result.getNextToken() != null) {
            result = textract.getResultByJobId(jobId, result.getNextToken());
            JobStatus status = JobStatus.from(result.getJobStatus());
            if (status.isComplete()) {
                keyValueMap.putAll(documentResult.processGetDocumentAnalysisResult(result));
            } else {
                return Map.of("Job Status:", status.getMessage());
            }
        }
        return keyValueMap;
    }

    public Map<String, Object> extractKeyValMapForImage(Object file) {
        List<File> files = getFilesFromInputFile(file);
        return getProcessedDocumentData(files);
    }

    private void validateFileExtension(File file) {
        if (file.getExtension() != null && file.getExtension().equalsIgnoreCase("docx")) {
            throw new IllegalArgumentException(TextractConstants.UNSUPPORTED);
        }
    }

    private Map<String, Object> getProcessedDocumentData(List<File> files) {
        if (files == null || files.isEmpty()) {
            LOGGER.warn("No files provided for processing, returning empty result");
            return new LinkedHashMap<>();
        }

        for (File aFile : files) {
            try {
                validateFileExtension(aFile);
                java.io.File ioFile = mediaClient.toJavaFile(aFile);
                AnalyzeDocumentResult result = textract.processApplicationUsingTextractToAnalyze(ioFile);

                if (result == null || result.getBlocks() == null) {
                    LOGGER.warn("No blocks found in document analysis result for file: {}", aFile.getFileName());
                    return Map.of();
                }

                return documentResult.processAnalyzeDocumentResult(result);
            } catch (UnsupportedDocumentException cause) {
                LOGGER.error(TextractConstants.UNSUPPORTED);
                throw new IllegalArgumentException(TextractConstants.UNSUPPORTED);
            } catch (IOException cause) {
                LOGGER.error("Error occurred while processing document: {}", cause.getMessage());
                throw new IllegalArgumentException(TextractConstants.PROCESSING_ERROR + " Details: " + cause.getMessage(), cause);
            }
        }
        return new LinkedHashMap<>();
    }

    public List<String> extractJobIds(Object files) {
        List<String> jobIds = new ArrayList<>();
        List<File> fileList = getFilesFromInputFile(files);
        getJobIds(jobIds, fileList);
        return jobIds;
    }

    private void getJobIds(List<String> jobIds, List<File> fileList) {
        for (File file : fileList) {
            try {
                validateFileExtension(file);
                java.io.File ioFile = mediaClient.toJavaFile(file);
                String jobId = textract.processFileUsingTextractToAnalyze(ioFile);
                jobIds.add(jobId);
            } catch (UnsupportedDocumentException cause) {
                throw new IllegalArgumentException(TextractConstants.UNSUPPORTED);
            } catch (IOException cause) {
                throw new IllegalArgumentException(cause);
            }
        }
    }

    public FreeForm processFileWithLocation(File file) {
        if (file == null) {
            LOGGER.warn("File is null, returning empty FreeForm");
            return new FreeForm();
        }

        try {
            validateFileExtension(file);
            java.io.File ioFile = mediaClient.toJavaFile(file);
            AnalyzeDocumentResult result = textract.processApplicationUsingTextractToAnalyze(ioFile);

            if (result == null || result.getBlocks() == null) {
                LOGGER.warn("No blocks found in document analysis result for file: {}", file.getFileName());
                return new FreeForm();
            }

            return documentResult.processResultWithLocation(result);
        } catch (UnsupportedDocumentException cause) {
            throw new IllegalArgumentException(TextractConstants.UNSUPPORTED);
        } catch (IOException cause) {
            throw new IllegalArgumentException(TextractConstants.PROCESSING_ERROR + " Details: " + cause.getMessage(), cause);
        }
    }

    public String processLargeFileWithLocation(File file) {
        try {
            validateFileExtension(file);
            java.io.File ioFile = mediaClient.toJavaFile(file);
            return textract.processFileUsingTextractToAnalyze(ioFile);
        } catch (UnsupportedDocumentException cause) {
            throw new IllegalArgumentException(TextractConstants.UNSUPPORTED);
        } catch (IOException cause) {
            throw new IllegalArgumentException(TextractConstants.PROCESSING_ERROR + " Details: " + cause.getMessage(), cause);
        }
    }

    public FreeForm extractPDFResultsWithLocation(String jobId) {
        if (jobId == null || jobId.trim().isEmpty()) {
            LOGGER.warn("Job ID is null or empty, returning empty FreeForm");
            return new FreeForm();
        }

        GetDocumentAnalysisResult result;
        try {
            result = textract.getResultByJobId(jobId, null);

            if (result == null || result.getJobStatus() == null) {
                LOGGER.warn("No result or job status found for job ID: {}", jobId);
                return new FreeForm();
            }

            JobStatus status = JobStatus.from(result.getJobStatus());
            if (status.isComplete()) {
                return getKeyValueMapWithLocation(jobId, result);
            } else {
                FreeForm statusResult = new FreeForm();
                statusResult.put("Job Status:", "Text", status.getMessage());
                return statusResult;
            }
        } catch (InvalidJobIdException cause) {
            throw new IllegalArgumentException(TextractConstants.INVALID_JOB_ID);
        } catch (IOException cause) {
            throw new IllegalArgumentException(cause.getMessage(), cause);
        }
    }

    private FreeForm getKeyValueMapWithLocation(String jobId, GetDocumentAnalysisResult result) throws IOException {
        FreeForm keyValueMap = documentResult.processGetDocumentAnalysisResultWithLocation(result);
        while (result.getNextToken() != null) {
            result = textract.getResultByJobId(jobId, result.getNextToken());
            JobStatus status = JobStatus.from(result.getJobStatus());
            if (status.isComplete()) {
                keyValueMap.putAll(documentResult.processGetDocumentAnalysisResult(result));
            } else {
                FreeForm statusResult = new FreeForm();
                statusResult.put("Job Status:", "Text", status.getMessage());
                return statusResult;
            }
        }
        return keyValueMap;
    }

}
