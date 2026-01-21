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
import app.krista.extensions.essentials.ocr.aws_textract.impl.service.KristaMediaClient;
import app.krista.extensions.essentials.ocr.aws_textract.impl.service.Textract;
import app.krista.extensions.essentials.ocr.aws_textract.impl.util.TextractConstants;
import app.krista.extensions.essentials.ocr.aws_textract.impl.util.TextractHelper;
import app.krista.model.base.File;
import com.amazonaws.services.textract.model.GetDocumentTextDetectionResult;
import com.amazonaws.services.textract.model.InvalidJobIdException;
import com.amazonaws.services.textract.model.UnsupportedDocumentException;
import org.jvnet.hk2.annotations.Service;

import javax.inject.Inject;
import javax.inject.Named;
import java.io.BufferedWriter;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static app.krista.extensions.essentials.ocr.aws_textract.impl.util.TextractHelper.getFilesFromInputFile;

@Service
public final class TextProcessor {

    private final Textract textract;
    private final KristaMediaClient mediaClient;

    @Inject
    public TextProcessor(@Named("self") Invoker invokerInfo, KristaMediaClient mediaClient) {
        this.textract = new Textract((String) invokerInfo.getAttributes().get(TextractConstants.ACCESS_KEY), (String) invokerInfo.getAttributes().get(TextractConstants.SECRET_KEY));
        this.mediaClient = mediaClient;
    }

    public String extractTextFromFile(Object inputFile) {
        List<File> files = getFilesFromInputFile(inputFile);
        return processText(files);
    }

    private String processText(List<File> files) {
        for (File aFile : files) {
            try {
                if (aFile.getExtension() != null && aFile.getExtension().equalsIgnoreCase("docx")) {
                    throw new IllegalArgumentException(TextractConstants.UNSUPPORTED);
                }
                java.io.File ioFile = mediaClient.toJavaFile(aFile);
                return textract.processFileUsingTextractToDetect(ioFile);
            } catch (UnsupportedDocumentException cause) {
                throw new IllegalArgumentException(TextractConstants.UNSUPPORTED);
            } catch (IOException cause) {
                throw new IllegalArgumentException(cause.getMessage(), cause);
            }
        }
        throw new IllegalStateException(TextractConstants.MISSING_INPUT_FILE);
    }

    public Map<String, Object> extractTextFileByJobId(String jobId) {
        return getTextFile(jobId);
    }


    private Map<String, Object> getTextFile(String jobId) {
        try {
            GetDocumentTextDetectionResult result = textract.getTextResultByJobId(jobId, null);
            while (!isJobComplete(result)) {
                Thread.sleep(1000);
                result = textract.getTextResultByJobId(jobId, null);
            }
            return getTextFile(jobId, result);
        } catch (InvalidJobIdException cause) {
            throw new IllegalArgumentException(TextractConstants.INVALID_JOB_ID);
        } catch (IOException cause) {
            throw new IllegalArgumentException(TextractConstants.PROCESSING_ERROR + " Details: " + cause.getMessage(), cause);
        } catch (InterruptedException cause) {
            Thread.currentThread().interrupt();
            throw new IllegalArgumentException(TextractConstants.THREAD_INTERRUPTED, cause.getCause());
        }
    }

    private boolean isJobComplete(GetDocumentTextDetectionResult result) {
        String status = result.getJobStatus();
        return status.equals(TextractConstants.SUCCEEDED) || status.equals(TextractConstants.PARTIAL_SUCCESS);
    }

    private Map<String, Object> getTextFile(String jobId, GetDocumentTextDetectionResult result) throws IOException, InterruptedException {
        if (result.getJobStatus().equals(TextractConstants.SUCCEEDED) || result.getJobStatus().equals(TextractConstants.PARTIAL_SUCCESS)) {
            String fileName = KristaMediaClient.zipDir + "test" + jobId;
            java.io.File file = new java.io.File(fileName + ".txt");
            prepareFile(jobId, result, file);
            List<File> kristaFiles = getTextFiles(file);
            return Map.of(
                    TextractConstants.STATUS, TextractConstants.SUCCESS,
                    "Output Text File", kristaFiles
            );
        } else if (result.getJobStatus().equals(TextractConstants.IN_PROGRESS)) {
            return Map.of(
                    TextractConstants.STATUS, TextractConstants.IN_PROGRESS
            );
        } else {
            return Map.of(
                    TextractConstants.STATUS, TextractConstants.FAILED
            );
        }
    }


    private List<File> getTextFiles(java.io.File file) throws IOException {
        List<File> kristaFiles = new ArrayList<>();
        kristaFiles.add(mediaClient.toKristaFile(file));
        return kristaFiles;
    }

    private void prepareFile(String jobId, GetDocumentTextDetectionResult result, java.io.File fout) throws IOException {
        BufferedWriter bw = getBufferedWriterWithTexts(result, fout);
        while (result.getNextToken() != null) {
            result = textract.getTextResultByJobId(jobId, result.getNextToken());
            TextractHelper.writeTextBlockContents(result, bw);
        }
        bw.close();
    }

    private BufferedWriter getBufferedWriterWithTexts(GetDocumentTextDetectionResult result, java.io.File fout) throws IOException {
        FileOutputStream fos = new FileOutputStream(fout);
        BufferedWriter bw = new BufferedWriter(new OutputStreamWriter(fos));
        TextractHelper.writeTextBlockContents(result, bw);
        return bw;
    }
}
