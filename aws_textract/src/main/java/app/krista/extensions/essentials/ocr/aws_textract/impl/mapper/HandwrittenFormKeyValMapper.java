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

import app.krista.extensions.essentials.ocr.aws_textract.impl.util.TextractConstants;
import com.amazonaws.services.textract.model.AnalyzeDocumentResult;
import com.amazonaws.services.textract.model.Block;
import com.amazonaws.services.textract.model.BoundingBox;
import app.krista.extensions.essentials.ocr.aws_textract.impl.document.AwsBlocks;
import app.krista.extensions.essentials.ocr.aws_textract.impl.document.handwritten.extractor.AwsKeyValBlock;
import app.krista.extensions.essentials.ocr.aws_textract.impl.document.handwritten.extractor.HandwrittenKeyValue;
import app.krista.extensions.essentials.ocr.aws_textract.impl.document.handwritten.extractor.PrintedBlocks;
import app.krista.extensions.essentials.ocr.aws_textract.impl.document.table.extractor.TableInformation;
import com.amazonaws.services.textract.model.GetDocumentAnalysisResult;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public final class HandwrittenFormKeyValMapper {

    public Map<String, Object> toHandwrittenKeyValMap(AnalyzeDocumentResult result, List<Map<String,Object>> locations, boolean sendLocation) {
        AwsKeyValBlock awsKeyValBlock = new AwsKeyValBlock();
        List<BoundingBox> tablesCoordinates = getTableCoordinates(result);
        List<Block> printedLines = new PrintedBlocks().extract(result, tablesCoordinates);
        List<Block> wordList = result.getBlocks().stream().filter(block -> block.getBlockType() != null && TextractConstants.WORD.equals(block.getBlockType())).collect(Collectors.toList());
        AwsBlocks awsBlocks = awsKeyValBlock.extract(result);
        return new HandwrittenKeyValue().extract(awsBlocks.getKeyBlocks(),
                awsBlocks.getValueBlocks(), awsBlocks.getBlocks(), printedLines, tablesCoordinates, wordList,sendLocation, locations);
    }

    public Map<String, Object> toHandwrittenKeyValMap(GetDocumentAnalysisResult result, List<Map<String,Object>> locations, boolean sendLocation) {
        AwsKeyValBlock awsKeyValBlock = new AwsKeyValBlock();
        List<BoundingBox> tablesCoordinates = getTableCoordinates(result);
        List<Block> printedLines = new PrintedBlocks().extract(result, tablesCoordinates);
        List<Block> wordList = result.getBlocks().stream().filter(block -> block.getBlockType() != null && TextractConstants.WORD.equals(block.getBlockType())).collect(Collectors.toList());
        AwsBlocks awsBlocks = awsKeyValBlock.extract(result);
        return new HandwrittenKeyValue().extract(awsBlocks.getKeyBlocks(),
                awsBlocks.getValueBlocks(), awsBlocks.getBlocks(), printedLines, tablesCoordinates, wordList,sendLocation,
                locations);
    }

    private List<BoundingBox> getTableCoordinates(AnalyzeDocumentResult result) {
        List<Block> tableList = result.getBlocks().stream().filter(block -> block.getBlockType() != null && TextractConstants.TABLE.equals(block.getBlockType())).collect(Collectors.toList());
        return getTableCoordinates(tableList);
    }

    private List<BoundingBox> getTableCoordinates(GetDocumentAnalysisResult result) {
        List<Block> tableList = result.getBlocks().stream().filter(block -> block.getBlockType() != null && TextractConstants.TABLE.equals(block.getBlockType())).collect(Collectors.toList());
        return getTableCoordinates(tableList);
    }

    private List<BoundingBox> getTableCoordinates(List<Block> tableList) {
        TableInformation tableInformationExtractor = new TableInformation();
        return tableInformationExtractor.extractTableCoordinates(tableList);
    }

}
