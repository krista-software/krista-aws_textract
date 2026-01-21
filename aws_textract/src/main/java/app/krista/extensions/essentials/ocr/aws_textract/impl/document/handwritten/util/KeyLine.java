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

package app.krista.extensions.essentials.ocr.aws_textract.impl.document.handwritten.util;

import app.krista.extensions.essentials.ocr.aws_textract.impl.util.TextractConstants;
import com.amazonaws.services.textract.model.Block;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public final class KeyLine {

    private KeyLine() {
    }

    public static List<Block> removeEmptyBlocks(List<Block> keyLines) {
        return keyLines.stream().filter(key -> key.getText().isEmpty()).collect(Collectors.toList());
    }

    /*** Here we multiply the coordinate difference by 100000 for better sorting.(We will be considering upto 5 decimal places)***/
    public static void getKeyLinesInSequenceTopToBottom(List<Block> keyLines) {
        Collections.sort(keyLines, (o1, o2) -> (int) (100000 * (o1.getGeometry().getBoundingBox().getTop() - o2.getGeometry().getBoundingBox().getTop())));
    }

    public static List<Block> addMissingBlocks(List<Block> keyLines, List<Block> printedLines) {
        return getValidKeyLines(printedLines, keyLines);
    }

    private static List<Block> getValidKeyLines(List<Block> missingLines, List<Block> keyLines) {
        for (Block key : missingLines) {
            for (String name : TextractConstants.VALID_KEY_NAMES) {
                if (key.getText().trim().toLowerCase().endsWith(name)) {
                    if (isNotSame(key, keyLines)) {
                        Block validKey = new Block();
                        validKey.setText(key.getText().trim());
                        validKey.setGeometry(key.getGeometry());
                        keyLines.add(validKey);
                    }
                    break;
                }
            }
        }
        return keyLines;
    }

    private static boolean isNotSame(Block key, List<Block> keyLines) {
        float keyLeftCoordinate = key.getGeometry().getBoundingBox().getLeft();
        float keyWidth = key.getGeometry().getBoundingBox().getWidth();
        float keyTopCoordinate = key.getGeometry().getBoundingBox().getTop();
        for (Block keyBlock : keyLines) {
            float keyLineLeftCoordinate = keyBlock.getGeometry().getBoundingBox().getLeft();
            float keyLineWidth = keyBlock.getGeometry().getBoundingBox().getWidth();
            float keyLineTopCoordinate = keyBlock.getGeometry().getBoundingBox().getTop();
            if (key.getText().trim().equals(keyBlock.getText().trim()) && ((float) (Math.round((keyLeftCoordinate + keyWidth) * 1000000d) / 1000000d) == (float) (Math.round((keyLineLeftCoordinate + keyLineWidth) * 1000000d) / 1000000d)) && Math.abs(keyTopCoordinate - keyLineTopCoordinate) < 0.009) {
                return false;
            }
        }
        return true;

    }

    public static void removeRedundantBlocks(List<Block> keyLines) {
        for (int itr = 1; itr < keyLines.size(); itr++) {
            if (keyLines.get(itr).getText().trim().equals(keyLines.get(itr - 1).getText().trim()))
                keyLines.remove(itr - 1);
        }
    }

    public static void removeCheckBoxKeys(List<Block> keyLines, Map<String, String> selectionKeyValuePairs) {
        List<Block> removingKeyBlock = new ArrayList<>();
        for (Block key : keyLines) {
            if (selectionKeyValuePairs.containsKey(key.getText().trim())) {
                removingKeyBlock.add(key);
            }
        }
        removeBlocks(removingKeyBlock, keyLines);
    }

    public static List<Block> removeBlocks(List<Block> removingBlock, List<Block> originalBlock) {
        for (Block val : removingBlock) {
            originalBlock.remove(val);
        }
        return originalBlock;
    }
}
