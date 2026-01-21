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

package app.krista.extensions.essentials.ocr.aws_textract.impl.document.printed.util;

import com.amazonaws.services.textract.model.Block;
import com.amazonaws.services.textract.model.BoundingBox;
import app.krista.extensions.essentials.ocr.aws_textract.impl.document.printed.extractor.PrintedDocInformation;
import app.krista.extensions.essentials.ocr.aws_textract.impl.util.Validations;

import java.util.*;

public final class PrintedKeyValue {

    private PrintedKeyValue() {
    }

    public static Map<String, Object> getKeyValMapRelationshipForPrintedForm(List<Block> keyBlockList, List<Block> valueBlockList, List<Block> blockList, List<BoundingBox> tablesCoordinates,
                                                                             List<Map<String, Object>> locations, boolean sendLocations) {
        List<List<String>> keyValList = getKeyValuePairsInPrintedForm(keyBlockList, valueBlockList, blockList, tablesCoordinates);
        Map<String, List<String>> keyValInfo = getKeyValMapFromKeyValList(keyValList);
        if (sendLocations) {
            addCoordinatesToLocationList(blockList, locations, keyValInfo);
        }
        return addSuffixToSameKeyWithMultipleValues(keyValInfo);
    }

    private static void addCoordinatesToLocationList(List<Block> blockList, List<Map<String, Object>> locations,
                                                     Map<String, List<String>> keyValInfo) {
        for (String key : keyValInfo.keySet()) {
            Optional<Block> matchingBlock = blockList.stream()
                    .filter(block -> block.getText() != null && block.getText().startsWith(key))
                    .findFirst();
            if (matchingBlock.isPresent()) {
                Block block = matchingBlock.get();
                Map<String, Object> coordinates = new HashMap<>();
                coordinates.put("Key", key);
                coordinates.put("left", block.getGeometry().getBoundingBox().getLeft().doubleValue());
                coordinates.put("top", block.getGeometry().getBoundingBox().getTop().doubleValue());
                coordinates.put("height", block.getGeometry().getBoundingBox().getHeight().doubleValue());
                coordinates.put("width", block.getGeometry().getBoundingBox().getWidth().doubleValue());
                coordinates.put("page", block.getPage());
                locations.add(coordinates);
            }
        }
    }

    private static Map<String, Object> addSuffixToSameKeyWithMultipleValues(Map<String, List<String>> keyValInfo) {
        Map<String, String> keyValMap = new LinkedHashMap<>();
        keyValInfo.forEach((k, v) -> addSuffixToSameKeyName(keyValMap, k, v));
        return new LinkedHashMap<>(keyValMap);
    }

    private static void addSuffixToSameKeyName(Map<String, String> keyValMap, String key, List<String> value) {
        int iterator = 1;
        if (value.size() > 1) {
            for (String val : value) {
                if (iterator == 1) {
                    keyValMap.put(key, val);
                } else {
                    keyValMap.put(key + " " + iterator, val);
                }
                iterator++;
            }
        } else
            keyValMap.put(key, value.get(0));
    }

    private static Map<String, List<String>> getKeyValMapFromKeyValList(List<List<String>> keyValuePairs) {
        Map<String, List<String>> keyValInfo = new LinkedHashMap<>();
        mapKeyVAlListToKeyValInfo(keyValuePairs, keyValInfo);
        return keyValInfo;
    }

    private static void mapKeyVAlListToKeyValInfo(List<List<String>> keyValuePairs, Map<String, List<String>> keyValInfo) {
        for (List<String> keyValList : keyValuePairs) {
            if (keyValInfo.containsKey(keyValList.get(0))) {
                keyValInfo.get(keyValList.get(0)).add(keyValList.get(1));
                keyValInfo.get(keyValList.get(0)).sort(Comparator.reverseOrder());
            } else {
                List<String> valList = new ArrayList<>();
                valList.add(keyValList.get(1));
                keyValInfo.put(keyValList.get(0), valList);
            }
        }
    }

    private static List<List<String>> getKeyValuePairsInPrintedForm(List<Block> keyBlockList, List<Block> valueBlockList, List<Block> blockList, List<BoundingBox> tablesCoordinates) {
        List<List<String>> keyValList = new ArrayList<>();
        PrintedDocInformation informationExtractor = new PrintedDocInformation();
        for (Block key_block : keyBlockList) {
            if (!Validations.isTablePart(key_block, tablesCoordinates)) {
                fillKeyValList(valueBlockList, blockList, keyValList, informationExtractor, key_block);
            }
        }
        return keyValList;
    }

    private static void fillKeyValList(List<Block> valueBlockList, List<Block> blockList, List<List<String>> keyValList, PrintedDocInformation informationExtractor, Block keyBlock) {
        Block valueBlock = informationExtractor.extractValueBlock(keyBlock, valueBlockList);
        String key = informationExtractor.extractKeyWord(keyBlock, blockList).trim();
        String val = informationExtractor.extractValueWord(valueBlock, blockList).trim();
        List<String> keyVal = new ArrayList<>();
        keyVal.add(key);
        keyVal.add(val);
        keyValList.add(keyVal);
    }
}
