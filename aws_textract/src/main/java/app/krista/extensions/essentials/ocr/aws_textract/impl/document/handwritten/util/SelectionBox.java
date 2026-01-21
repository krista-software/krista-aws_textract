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
import com.amazonaws.services.textract.model.Relationship;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class SelectionBox {

    private SelectionBox() {
    }

    public static String extractSelectionBoxValue(Block value_block, List<Block> blockList) {
        String text = "";
        Block word2 = new Block();
        if (value_block != null
                && value_block.getRelationships() != null && !value_block.getRelationships().isEmpty()) {
            text = getSelectionBoxValueText(value_block, blockList, text, word2);
        }

        return text;
    }

    private static String getSelectionBoxValueText(Block value_block, List<Block> blockList, String text, Block word2) {
        for (Relationship relationship : value_block.getRelationships()) {
            if (relationship.getType().equals(TextractConstants.CHILD)) {
                text = getSelectionBoxValueTextFromValidIds(blockList, text, word2, relationship);
            }
        }
        return text;
    }

    private static String getSelectionBoxValueTextFromValidIds(List<Block> blockList, String text, Block word2, Relationship relationship) {
        for (String id : relationship.getIds()) {
            Block word = (blockList.stream().filter(x -> x.getId().equals(id)).findFirst().orElse(word2));
            if (word.getBlockType() != null && word.getBlockType().equals(TextractConstants.SELECTION_ELEMENT)) {
                if (word.getSelectionStatus().equals(TextractConstants.SELECTED)) {
                    text += "Selected";
                } else if (word.getSelectionStatus().equals(TextractConstants.NOT_SELECTED)) {
                    text += "Not Selected";
                }
            }
        }
        return text;
    }

    public static String extractKeyWord(Block key_block, List<Block> blockList) {
        return getKeyWordFromValidRelationship(key_block, blockList, "", new Block());
    }

    private static String getKeyWordFromValidRelationship(Block key_block, List<Block> blockList, String text, Block word2) {
        if (key_block != null
                && key_block.getRelationships() != null && !key_block.getRelationships().isEmpty()) {
            for (Relationship relationship : key_block.getRelationships()) {
                if (relationship.getType().equals(TextractConstants.CHILD)) {
                    text = getTextFromValidRelationshipIds(blockList, text, word2, relationship);
                }
            }
        }
        return text;
    }

    private static String getTextFromValidRelationshipIds(List<Block> blockList, String text, Block word2, Relationship relationship) {
        for (String id : relationship.getIds()) {
            Block word = (blockList.stream().filter(x -> x.getId().equals(id)).findFirst().orElse(word2));
            if (word.getBlockType() != null && word.getBlockType().equals(TextractConstants.WORD)) {
                text += word.getText() + " ";
            }
        }
        return text;
    }

    public static Block extractValueBlock(Block key_block, List<Block> valueBlockList) {
        Block value_block = new Block();
        for (Relationship relationship : key_block.getRelationships()) {
            if (relationship.getType().equals(TextractConstants.VALUE)) {
                for (String value_id : relationship.getIds()) {
                    for (Block value : valueBlockList) {
                        if (value.getId().equals(value_id)) {
                            value_block = value;
                        }
                    }
                }
            }
        }
        return value_block;
    }

    public static Map<String, String> filterSelectionKeyVal(Map<String, String> keyValPairs) {
        Map<String, String> selectionKV = new LinkedHashMap<>();
        keyValPairs.forEach((k, v) -> {
            if (v.equals("Selected") || v.equals("Not Selected")) {
                selectionKV.put(k, v);
            }
        });
        return selectionKV;
    }
}
