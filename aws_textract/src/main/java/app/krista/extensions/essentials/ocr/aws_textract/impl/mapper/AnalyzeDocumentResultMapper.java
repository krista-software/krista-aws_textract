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

package app.krista.extensions.essentials.ocr.aws_textract.impl.mapper;


import com.amazonaws.services.textract.model.AnalyzeDocumentResult;
import com.amazonaws.services.textract.model.GetDocumentAnalysisResult;

import java.util.*;

public final class AnalyzeDocumentResultMapper {

    public Map<String, Object> toHandwrittenKeyValMap(AnalyzeDocumentResult result) {
        HandwrittenFormKeyValMapper keyValMapper = new HandwrittenFormKeyValMapper();
        return keyValMapper.toHandwrittenKeyValMap(result, null, false);
    }


    public Map<String, Object> toPrintedKeyValMap(AnalyzeDocumentResult result) {
        PrintedFormKeyValueMapper keyValMapper = new PrintedFormKeyValueMapper();
        return keyValMapper.toPrintedKeyValMap(result, null, false);
    }

    public Map<String, Object> toTableKeyValMap(AnalyzeDocumentResult result) {
        TableMapper tableMapper = new TableMapper();
        return tableMapper.toTableKeyValMap(result, null, false);
    }

    public Map<String, Object> toTableKeyValMap(GetDocumentAnalysisResult result) {
        TableMapper tableMapper = new TableMapper();
        return tableMapper.toTableKeyValMap(result, null, false);
    }

    public Map<String, Object> toHandwrittenKeyValMap(GetDocumentAnalysisResult result) {
        HandwrittenFormKeyValMapper keyValMapper = new HandwrittenFormKeyValMapper();
        return keyValMapper.toHandwrittenKeyValMap(result, null, false);
    }


    public Map<String, Object> toPrintedKeyValMap(GetDocumentAnalysisResult result) {
        PrintedFormKeyValueMapper keyValMapper = new PrintedFormKeyValueMapper();
        return keyValMapper.toPrintedKeyValMap(result, null, false);
    }


}
