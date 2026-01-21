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

package app.krista.extensions.essentials.ocr.aws_textract.impl.processor;
import app.krista.extensions.essentials.ocr.aws_textract.impl.mapper.AnalyzeDocumentResultMapper;
import app.krista.extensions.essentials.ocr.aws_textract.impl.mapper.HandwrittenFormKeyValMapper;
import app.krista.extensions.essentials.ocr.aws_textract.impl.mapper.PrintedFormKeyValueMapper;
import app.krista.extensions.essentials.ocr.aws_textract.impl.mapper.TableMapper;
import app.krista.extensions.essentials.ocr.aws_textract.impl.util.TextractHelper;
import app.krista.model.base.FreeForm;
import com.amazonaws.services.textract.model.AnalyzeDocumentResult;
import com.amazonaws.services.textract.model.GetDocumentAnalysisResult;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class DocumentResult {

    private final AnalyzeDocumentResultMapper analyzeDocumentResultMapper;

    public DocumentResult() {
        this.analyzeDocumentResultMapper = new AnalyzeDocumentResultMapper();
    }


    public Map<String, Object> processAnalyzeDocumentResult(AnalyzeDocumentResult result) {
        Map<String, Object> processedKeyValData = new LinkedHashMap<>();
        processedKeyValData.putAll(analyzeDocumentResultMapper.toHandwrittenKeyValMap(result));
        processedKeyValData.putAll(analyzeDocumentResultMapper.toPrintedKeyValMap(result));
        processedKeyValData = TextractHelper.removeUnwantedUnmappedValues(processedKeyValData);
        processedKeyValData.putAll(analyzeDocumentResultMapper.toTableKeyValMap(result));
        return processedKeyValData;
    }

    public Map<String, Object> processGetDocumentAnalysisResult(GetDocumentAnalysisResult result) {
        Map<String, Object> processedKeyValData = new LinkedHashMap<>();
        processedKeyValData.putAll(analyzeDocumentResultMapper.toHandwrittenKeyValMap(result));
        processedKeyValData.putAll(analyzeDocumentResultMapper.toPrintedKeyValMap(result));
        processedKeyValData = TextractHelper.removeUnwantedUnmappedValues(processedKeyValData);
        processedKeyValData.putAll(analyzeDocumentResultMapper.toTableKeyValMap(result));
        return processedKeyValData;
    }

    public FreeForm processResultWithLocation(AnalyzeDocumentResult result) {
        FreeForm data = new FreeForm();
        List<Map<String,Object>> locations = new ArrayList<>();
        addKeyValuestoData(data, new HandwrittenFormKeyValMapper().toHandwrittenKeyValMap(result,locations, true));
        addKeyValuestoData(data,new PrintedFormKeyValueMapper().toPrintedKeyValMap(result,locations, true));
        addTableValuesTodata(data,new TableMapper().toTableKeyValMap(result,locations,true));
        data.put("Coordinates","[{Key:Text,left:Number,top:Number,height:Number,width:Number,page:Number}]",locations);
        return data;
    }

    private void addTableValuesTodata(FreeForm data, Map<String, Object> tableKeyValues) {
        for(Map.Entry<String, Object> entry : tableKeyValues.entrySet()){
            data.put(entry.getKey(), "[[Text]]", entry.getValue());
        }
    }

    private void addKeyValuestoData(FreeForm data, Map<String, Object> keyValues) {
        for(Map.Entry<String, Object> entry : keyValues.entrySet()){
            data.put(entry.getKey(), "Text", entry.getValue());
        }
    }

    public FreeForm processGetDocumentAnalysisResultWithLocation(GetDocumentAnalysisResult result) {
        FreeForm data = new FreeForm();
        List<Map<String,Object>> locations = new ArrayList<>();
        addKeyValuestoData(data, new HandwrittenFormKeyValMapper().toHandwrittenKeyValMap(result,locations, true));
        addKeyValuestoData(data,new PrintedFormKeyValueMapper().toPrintedKeyValMap(result,locations, true));
        addTableValuesTodata(data,new TableMapper().toTableKeyValMap(result,locations,true));
        data.put("Coordinates","[{Key:Text,left:Number,top:Number,height:Number,width:Number,page:Number}]",locations);
        return data;
    }

}
