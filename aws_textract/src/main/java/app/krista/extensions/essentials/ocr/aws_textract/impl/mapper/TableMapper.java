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

import app.krista.extensions.essentials.ocr.aws_textract.impl.document.table.Lines;
import app.krista.extensions.essentials.ocr.aws_textract.impl.document.table.extractor.TableInformation;
import app.krista.extensions.essentials.ocr.aws_textract.impl.document.table.processor.TableProcessor;
import app.krista.extensions.essentials.ocr.aws_textract.impl.util.TextractConstants;
import com.amazonaws.services.textract.model.AnalyzeDocumentResult;
import com.amazonaws.services.textract.model.Block;
import com.amazonaws.services.textract.model.GetDocumentAnalysisResult;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public final class TableMapper {

    private final TableInformation tableInformationExtractor;
    private final TableProcessor tableProcessor;

    public TableMapper() {
        this.tableInformationExtractor = new TableInformation();
        this.tableProcessor = new TableProcessor();
    }

    public Map<String, Object> toTableKeyValMap(AnalyzeDocumentResult result, List<Map<String, Object>> locations, boolean sendLocation) {
        List<Block> tableList = result.getBlocks().stream().filter(block -> block.getBlockType() != null && TextractConstants.TABLE.equals(block.getBlockType())).collect(Collectors.toList());
        List<Block> cellList = result.getBlocks().stream().filter(block -> block.getBlockType() != null && TextractConstants.CELL.equals(block.getBlockType())).collect(Collectors.toList());
        Lines tableLines = tableInformationExtractor.extractTableLines(tableList, cellList, result.getBlocks().stream().filter(block -> block.getBlockType() != null && TextractConstants.WORD.equals(block.getBlockType())).collect(Collectors.toList()));
        return tableProcessor.getTableKeyValMap(tableList, cellList, tableLines.fetch(), tableInformationExtractor, locations, sendLocation);
    }

    public Map<String, Object> toTableKeyValMap(GetDocumentAnalysisResult result, List<Map<String, Object>> locations, boolean sendLocation) {
        List<Block> tableList = result.getBlocks().stream().filter(block -> block.getBlockType() != null && TextractConstants.TABLE.equals(block.getBlockType())).collect(Collectors.toList());
        List<Block> cellList = result.getBlocks().stream().filter(block -> block.getBlockType() != null && TextractConstants.CELL.equals(block.getBlockType())).collect(Collectors.toList());
        Lines tableLines = tableInformationExtractor.extractTableLines(tableList, cellList, result.getBlocks().stream().filter(block -> block.getBlockType() != null && TextractConstants.WORD.equals(block.getBlockType())).collect(Collectors.toList()));
        return tableProcessor.getTableKeyValMap(tableList, cellList, tableLines.fetch(), tableInformationExtractor,
                locations, sendLocation);
    }
}
