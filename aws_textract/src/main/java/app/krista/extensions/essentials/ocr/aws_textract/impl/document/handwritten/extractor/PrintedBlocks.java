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

package app.krista.extensions.essentials.ocr.aws_textract.impl.document.handwritten.extractor;

import app.krista.extensions.essentials.ocr.aws_textract.impl.util.TextractConstants;
import app.krista.extensions.essentials.ocr.aws_textract.impl.util.Validations;
import com.amazonaws.services.textract.model.*;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public final class PrintedBlocks {

    public List<Block> extract(AnalyzeDocumentResult result, List<BoundingBox> tablesCoordinates) {
        List<Block> wordList = result.getBlocks().stream().filter(block -> block.getBlockType() != null && TextractConstants.WORD.equals(block.getBlockType())).collect(Collectors.toList());
        List<Block> lineList = result.getBlocks().stream().filter(block -> block.getBlockType() != null && TextractConstants.LINE.equals(block.getBlockType())).collect(Collectors.toList());
        List<Block> printedLines = new ArrayList<>();
        fillPrintedLines(tablesCoordinates, wordList, lineList, printedLines);
        return printedLines;
    }

    private void fillPrintedLines(List<BoundingBox> tablesCoordinates, List<Block> wordList, List<Block> lineList, List<Block> printedLines) {
        for (Block line : lineList) {
            if (!Validations.isTablePart(line, tablesCoordinates)) {
                List<Relationship> relationships = line.getRelationships();
                addLinesFromValidRelationships(wordList, printedLines, line, relationships);
            }
        }
    }

    private void addLinesFromValidRelationships(List<Block> wordList, List<Block> printedLines, Block line, List<Relationship> relationships) {
        for (Relationship relationship : relationships) {
            List<String> ids = relationship.getIds();
            addLinesFromValidIds(wordList, printedLines, line, ids);
        }
    }

    private void addLinesFromValidIds(List<Block> wordList, List<Block> printedLines, Block line, List<String> ids) {
        int numberOfWords = 0;
        int idSize = ids.size();
        for (String id : ids) {
            numberOfWords = addLinesFromValidWords(wordList, printedLines, line, numberOfWords, idSize, id);
        }
    }

    private int addLinesFromValidWords(List<Block> wordList,
                                       List<Block> printedLines, Block line, int numberOfWords, int idSize, String id) {
        for (Block word : wordList) {
            if (word.getId().equals(id) && word.getTextType().equals(TextractConstants.PRINTED)) {
                    numberOfWords++;
                    break;
                }

        }
        if (numberOfWords == idSize) {
            printedLines.add(line);
        }
        return numberOfWords;
    }

    public List<Block> extract(GetDocumentAnalysisResult result, List<BoundingBox> tablesCoordinates) {
        List<Block> wordList = result.getBlocks().stream().filter(block -> block.getBlockType() != null && TextractConstants.WORD.equals(block.getBlockType())).collect(Collectors.toList());
        List<Block> lineList = result.getBlocks().stream().filter(block -> block.getBlockType() != null && TextractConstants.LINE.equals(block.getBlockType())).collect(Collectors.toList());
        List<Block> printedLines = new ArrayList<>();
        fillPrintedLines(tablesCoordinates, wordList, lineList, printedLines);
        return printedLines;
    }
}
