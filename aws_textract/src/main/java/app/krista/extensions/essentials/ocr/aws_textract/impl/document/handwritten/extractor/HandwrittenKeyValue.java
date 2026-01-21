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
import app.krista.extensions.essentials.ocr.aws_textract.impl.document.handwritten.executor.TextractOperation;
import com.amazonaws.services.textract.model.Block;
import com.amazonaws.services.textract.model.BoundingBox;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class HandwrittenKeyValue {

    private final HandwrittenDocInformation handwrittenDocInformationExtractor;
    private final KeyTextsCoordinates keyTextsCoordinatesExtractor;

    public HandwrittenKeyValue(){
        this.handwrittenDocInformationExtractor = new HandwrittenDocInformation();
        this.keyTextsCoordinatesExtractor = new KeyTextsCoordinates();
    }

    public Map<String, Object> extract(List<Block> keyBlockList, List<Block> valueBlockList, List<Block> blockList,
            List<Block> printedLines, List<BoundingBox> tablesCoordinates, List<Block> wordList, boolean sendLocation,
            List<Map<String, Object>> locations){
        Map<String, String> selectionKeyValuePairs = handwrittenDocInformationExtractor.extractSelectionBoxKeyVal(keyBlockList,
                valueBlockList, blockList, tablesCoordinates);
        List<BoundingBox> keyTextCoordinates = keyTextsCoordinatesExtractor.extractCoordinates(keyBlockList, blockList,
                tablesCoordinates);
        KeyTexts keyTextsInfoExtractor = handwrittenDocInformationExtractor.extractKeyTextsInfo(keyBlockList, blockList,
                tablesCoordinates);
        List<Block> keyLines = handwrittenDocInformationExtractor.extractKeyLineBlocks(keyTextsInfoExtractor.getKeyTexts(),
                keyTextCoordinates, printedLines, selectionKeyValuePairs);
        List<Block> valueLines = handwrittenDocInformationExtractor.extractValueLineBlocks(wordList,
                keyTextsInfoExtractor.getKeyTextBlocks(), tablesCoordinates);
        if (sendLocation){
            addCoordinatesToLocationList(blockList, locations, keyLines);
        }
        List<List<String>> keyValuePairs = handwrittenDocInformationExtractor.extractKeyValPairsList(keyLines, valueLines);
        List<List<String>> unmappedVal = handwrittenDocInformationExtractor.extractUnmappedValues(valueLines);
        TextractOperation operation = new TextractOperation();
        keyValuePairs = operation.addKeysWithNoValue(keyValuePairs, keyLines);
        Map<String, Object> keyValPairsMap = handwrittenDocInformationExtractor.extractHandwrittenFormKeyVal(selectionKeyValuePairs,
                keyValuePairs);
        operation.addUnmappedValToKeyValPairsMap(keyValPairsMap, unmappedVal);
        return keyValPairsMap;
    }

    private static void addCoordinatesToLocationList(List<Block> blockList, List<Map<String, Object>> locations, List<Block> keyLines) {
        for(int blockIndex = 0; blockIndex < keyLines.size(); blockIndex++){
            String key = keyLines.get(blockIndex).getText();
            Optional<Block> matchingBlock = blockList.stream()
                    .filter(block -> block.getText() != null && block.getText().startsWith(key))
                    .findFirst();
            if (matchingBlock.isPresent()) {
                Block block = matchingBlock.get();
                Map<String,Object> coordinates = new HashMap<>();
                coordinates.put("Key",key);
                coordinates.put("left",block.getGeometry().getBoundingBox().getLeft().doubleValue());
                coordinates.put("top",block.getGeometry().getBoundingBox().getTop().doubleValue());
                coordinates.put("height",block.getGeometry().getBoundingBox().getHeight().doubleValue());
                coordinates.put("width",block.getGeometry().getBoundingBox().getWidth().doubleValue());
                coordinates.put("page",block.getPage());
                locations.add(coordinates);
            }
        }
    }

}
