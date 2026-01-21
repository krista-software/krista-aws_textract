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

import app.krista.extensions.essentials.ocr.aws_textract.impl.document.KeyTexts;
import app.krista.extensions.essentials.ocr.aws_textract.impl.document.handwritten.util.SelectionBox;
import app.krista.extensions.essentials.ocr.aws_textract.impl.document.handwritten.util.ValueWords;
import app.krista.extensions.essentials.ocr.aws_textract.impl.util.TextractConstants;
import app.krista.extensions.essentials.ocr.aws_textract.impl.util.Validations;
import com.amazonaws.services.textract.model.Block;
import com.amazonaws.services.textract.model.BoundingBox;
import com.amazonaws.services.textract.model.Geometry;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static app.krista.extensions.essentials.ocr.aws_textract.impl.document.handwritten.util.KeyLine.*;
import static app.krista.extensions.essentials.ocr.aws_textract.impl.document.handwritten.util.KeyVal.getKeyVal;
import static app.krista.extensions.essentials.ocr.aws_textract.impl.document.handwritten.util.KeyVal.retrieveKeyVal;
import static app.krista.extensions.essentials.ocr.aws_textract.impl.document.handwritten.util.KeyWordBlock.retrieveKeyWordBlocks;

public final class HandwrittenDocInformation {

    private final KeyTexts keyTextsInfo;

    public HandwrittenDocInformation() {
        keyTextsInfo = new KeyTexts();
    }

    public Map<String, String> extractSelectionBoxKeyVal(List<Block> keyBlockList, List<Block> valueBlockList, List<Block> blockList, List<BoundingBox> tablesCoordinates) {
        Map<String, String> keyValPairs = new LinkedHashMap<>();
        String key;
        String val;
        for (Block key_block : keyBlockList) {
            if (!Validations.isTablePart(key_block, tablesCoordinates)) {
                Block valueBlock = SelectionBox.extractValueBlock(key_block, valueBlockList);
                key = SelectionBox.extractKeyWord(key_block, blockList).trim();
                val = SelectionBox.extractSelectionBoxValue(valueBlock, blockList).trim();
                keyValPairs.put(key, val);
            }
        }
        return SelectionBox.filterSelectionKeyVal(keyValPairs);
    }

    public Map<String, Object> extractHandwrittenFormKeyVal(Map<String, String> selectionKeyValuePairs, List<List<String>> keyValuePairs) {
        Map<String, List<String>> keyValInfo = retrieveKeyVal(keyValuePairs);
        keyValInfo.forEach((k, v) -> putKeyValInfoInSelectionKeyValMap(selectionKeyValuePairs, k, v));

        return new LinkedHashMap<>(selectionKeyValuePairs);
    }

    private void putKeyValInfoInSelectionKeyValMap(Map<String, String> selectionKeyValuePairs, String k, List<String> v) {
        int iterator = 1;
        if (v.size() > 1) {
            for (String val : v) {
                if (iterator == 1) {
                    selectionKeyValuePairs.put(k, val);
                } else {
                    selectionKeyValuePairs.put(k + " " + iterator, val);
                }
                iterator++;
            }
        } else
            selectionKeyValuePairs.put(k, v.get(0));
    }

    public KeyTexts extractKeyTextsInfo(List<Block> keyMap, List<Block> blockMap, List<BoundingBox> tablesCoordinates) {
        for (Block key_block : keyMap) {
            if (!Validations.isTablePart(key_block, tablesCoordinates)) {
                retrieveKeyWordBlocks(key_block, blockMap, keyTextsInfo.getKeyTexts(), keyTextsInfo.getKeyTextBlocks());
            }
        }
        return keyTextsInfo;
    }

    public List<Block> extractKeyLineBlocks(List<String> keyTexts, List<BoundingBox> keyTextCoordinates, List<Block> printedLines, Map<String, String> selectionKeyValuePairs) {
        List<Block> keyLinesFromKeyTexts = new ArrayList<>();
        for (int itr = 0; itr < keyTexts.size(); itr++) {
            Block keyLine = new Block();
            keyLine.setText(keyTexts.get(itr).trim());
            keyLine.setGeometry(new Geometry());
            keyLine.getGeometry().setBoundingBox(new BoundingBox());
            keyLine.getGeometry().setBoundingBox(keyTextCoordinates.get(itr));
            keyLinesFromKeyTexts.add(keyLine);
        }
        return refineKeyLines(keyLinesFromKeyTexts, printedLines, selectionKeyValuePairs);
    }

    private List<Block> refineKeyLines(List<Block> keyLinesFromKeyTexts, List<Block> printedLines, Map<String, String> selectionKeyValuePairs) {
        List<Block> processedKeyLines = removeEmptyBlocks(keyLinesFromKeyTexts);
        getKeyLinesInSequenceTopToBottom(processedKeyLines);
        processedKeyLines = addMissingBlocks(processedKeyLines, printedLines);
        getKeyLinesInSequenceTopToBottom(processedKeyLines);
        removeRedundantBlocks(processedKeyLines);
        removeCheckBoxKeys(processedKeyLines, selectionKeyValuePairs);
        return processedKeyLines;
    }

    public List<Block> extractValueLineBlocks(List<Block> wordList, List<Block> keyTextBlocks, List<BoundingBox> tablesCoordinates) {
        List<String> valTexts = ValueWords.extractValueWords(tablesCoordinates, wordList, keyTextBlocks);
        ValueTextsCoordinates valueTextsCoordinates = new ValueTextsCoordinates();
        List<BoundingBox> valTextCoordinates = valueTextsCoordinates.extractCoordinates(wordList, keyTextBlocks, tablesCoordinates);
        return getValLines(valTexts, valTextCoordinates);
    }

    private List<Block> getValLines(List<String> valTexts, List<BoundingBox> valTextCoordinates) {
        List<Block> valLines = new ArrayList<>();
        for (int itr = 0; itr < valTexts.size(); itr++) {
            Block keyLine = new Block();
            if (valTexts.get(itr).equals("")) {
                continue;
            } else {
                keyLine.setText(valTexts.get(itr));
                keyLine.setGeometry(new Geometry());
                keyLine.getGeometry().setBoundingBox(new BoundingBox());
                keyLine.getGeometry().setBoundingBox(valTextCoordinates.get(itr));
                valLines.add(keyLine);
            }
        }
        return valLines;
    }

    public List<List<String>> extractKeyValPairsList(List<Block> keyLines, List<Block> valueLines) {
        return getKeyVal(keyLines, valueLines);
    }

    public List<List<String>> extractUnmappedValues(List<Block> valueLines) {
        List<List<String>> unmappedValues = new ArrayList<>();
        for (int itr = 0; itr < valueLines.size(); itr++) {
            List<String> unMapValue = new ArrayList<>();
            unMapValue.add(TextractConstants.UNMAPPED + (itr + 1));
            unMapValue.add(valueLines.get(itr).getText().trim());
            unmappedValues.add(unMapValue);
        }
        return unmappedValues;
    }

}
