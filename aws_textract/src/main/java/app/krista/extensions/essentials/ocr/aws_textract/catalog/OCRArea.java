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

package app.krista.extensions.essentials.ocr.aws_textract.catalog;

import app.krista.extension.impl.anno.Attribute;
import app.krista.extension.impl.anno.CatalogRequest;
import app.krista.extension.impl.anno.Domain;
import app.krista.extension.impl.anno.Field;
import app.krista.extensions.essentials.ocr.aws_textract.impl.extractor.DataProcessor;
import app.krista.extensions.essentials.ocr.aws_textract.impl.extractor.TextProcessor;
import app.krista.model.base.*;

import javax.inject.Inject;
import javax.ws.rs.InternalServerErrorException;
import java.util.List;
import java.util.Map;

@Domain(id = "catEntryDomain_4335f6fe-ffc9-499c-91c2-a5d32e81ad06",
        name = "OCR",
        ecosystemId = "catEntryEcosystem_84b53163-327b-4b1b-8c96-9334d292f9f5",
        ecosystemName = "Essentials",
        ecosystemVersion = "c3fce641-f5c4-4a8b-a86d-114c32f67a11")
public final class OCRArea {
    public static final String JOB_ID_IS_REQUIRED = "JobId is required";
    private final DataProcessor dataProcessor;
    private final TextProcessor textProcessor;

    @Inject
    public OCRArea(DataProcessor dataProcessor, TextProcessor textProcessor) {
        this.dataProcessor = dataProcessor;
        this.textProcessor = textProcessor;
    }

    @CatalogRequest(
            id = "localDomainRequest_d3088d83-2ca8-4a26-8eaf-341b9b1b65c3",
            name = "Process File",
            description = "Process File",
            area = "OCR",
            type = CatalogRequest.Type.CHANGE_SYSTEM
    )
    @Field(name = "OCR Output", type = "Composite")
    public Object processFile(@Field(name = "Input File", type = "File") Object inputFile) throws InternalServerErrorException {
        return dataProcessor.extractKeyValMapForImage(inputFile);
    }

    @CatalogRequest(
            id = "localDomainRequest_6e244f25-1fb7-43e7-914d-a52710a42b66",
            name = "Process Files",
            description = "Process Files",
            area = "OCR",
            type = CatalogRequest.Type.CHANGE_SYSTEM)
    @Field(name = "Job Ids", type = "List", attributes = {@Attribute(name = "field", value = "{\"fieldType\":\"com.krista.fields.Identifier\",\"attributes\":{\"trim\":true,\"visualWidth\":\"S\"},\"options\":{\"required\":{\"value\":true,\"fieldType\":\"Boolean\"},\"nlpHints\":{\"value\":[],\"fieldType\":\"TypedValue[]\"}}}")}, options = {})
    public List<String> processFiles(
            @Field(name = "Files", type = "File", attributes = {}, options = {}) Object files) {
        return dataProcessor.extractJobIds(files);
    }

    @CatalogRequest(
            id = "localDomainRequest_7d487956-6bd7-481c-ae13-37eb270bfa3d",
            name = "Get Result By Job Id",
            description = "Get Result By Job Id",
            area = "OCR",
            type = CatalogRequest.Type.CHANGE_SYSTEM)
    @Field(name = "Result", type = "Composite", attributes = {}, options = {})
    public Object getResultByJobId(
            @Field(name = "Job Id", type = "Text", attributes = {}, options = {}) String jobId) {
        if (jobId.isBlank() || jobId.isEmpty() || jobId == null) {
            throw new IllegalArgumentException(JOB_ID_IS_REQUIRED);
        }
        return dataProcessor.extractKeyValMapForPdfOrImageUsingJobId(jobId);
    }

    @CatalogRequest(
            id = "localDomainRequest_2e6ff2d4-d3fc-4e6b-94cf-902a1f2bc850",
            name = "Process Files For Text",
            description = "Process Files For Text",
            area = "OCR",
            type = CatalogRequest.Type.CHANGE_SYSTEM)
    @Field(name = "Job Id", type = "Text", attributes = {}, options = {})
    public String processFilesForText(
            @Field(name = "Input File", type = "File", attributes = {}, options = {}) Object inputFile) {
        return textProcessor.extractTextFromFile(inputFile);
    }

    @CatalogRequest(
            id = "localDomainRequest_94fe64b1-80a1-41a4-86ed-cecc8f9beff7",
            name = "Get Text File By Job Id",
            description = "Get Text File By Job Id",
            area = "OCR",
            type = CatalogRequest.Type.CHANGE_SYSTEM)
    @Field(name = "Output Text File", type = "File", attributes = {}, options = {})
    @Field(name = "Status", type = "Text", attributes = {}, options = {})
    public Map<String, Object> getTextFileByJobId(
            @Field(name = "Job Id", type = "Text", attributes = {}, options = {}) String jobId) {
        if (jobId.isBlank() || jobId.isEmpty() || jobId == null) {
            throw new IllegalArgumentException(JOB_ID_IS_REQUIRED);
        }
        return textProcessor.extractTextFileByJobId(jobId);
    }

    @CatalogRequest(
            id = "localDomainRequest_56001999-a9bb-427f-8090-00f9b84ec418",
            name = "Process file for location",
            description = "Process file for location",
            area = "OCR",
            type = CatalogRequest.Type.CHANGE_SYSTEM)
    @Field(name = "Data", type = "FreeForm", required = true, attributes = {}, options = {})
    public FreeForm processFileForLocation(
            @Field.File(name = "File", multipleFileUpload = false, required = true, attributes = {}, options = {}) File file) {
        return dataProcessor.processFileWithLocation(file);
    }

    @CatalogRequest(
            id = "localDomainRequest_8664fc22-56a8-4e7a-84f3-45647f20b13b",
            name = "Process large file with location",
            description = "Process large file with location",
            area = "OCR",
            type = CatalogRequest.Type.CHANGE_SYSTEM)
    @Field.Text(name = "Job Id", required = true, attributes = {}, options = {})
    public String processLargeFileWithLocation(
            @Field.File(name = "File", multipleFileUpload = false, required = true, attributes = {}, options = {}) File file) {
        return dataProcessor.processLargeFileWithLocation(file);
    }

    @CatalogRequest(
            id = "localDomainRequest_962c1b2b-2f89-4a65-b70c-f66f6295117d",
            name = "Get result by Job Id with location",
            description = "Get result by Job Id with location",
            area = "OCR",
            type = CatalogRequest.Type.CHANGE_SYSTEM)
    @Field(name = "Data", type = "FreeForm", required = true, attributes = {}, options = {})
    public FreeForm getResultByJobIdWithLocation(
            @Field.Text(name = "Job Id", required = true, attributes = {}, options = {}) String jobId) {
        if (jobId.isBlank() || jobId.isEmpty() || jobId == null) {
            throw new IllegalArgumentException(JOB_ID_IS_REQUIRED);
        }
        return dataProcessor.extractPDFResultsWithLocation(jobId);
    }


}
