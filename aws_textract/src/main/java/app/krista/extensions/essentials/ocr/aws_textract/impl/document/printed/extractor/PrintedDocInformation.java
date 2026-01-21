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

package app.krista.extensions.essentials.ocr.aws_textract.impl.document.printed.extractor;

import app.krista.extensions.essentials.ocr.aws_textract.impl.util.TextractConstants;
import com.amazonaws.services.textract.model.Block;
import com.amazonaws.services.textract.model.Relationship;

import java.util.List;

public final class PrintedDocInformation {

    public Block extractValueBlock(Block key_block, List<Block> value_map) {
        return getValueBlock(key_block, value_map, new Block());
    }

    private Block getValueBlock(Block key_block, List<Block> value_map, Block value_block) {
        for (Relationship relationship : key_block.getRelationships()) {
            if (relationship.getType().equals(TextractConstants.VALUE)) {
                value_block = retrieveValueBlock(value_map, value_block, relationship);
            }
        }
        return value_block;
    }

    private Block retrieveValueBlock(List<Block> value_map, Block value_block, Relationship relationship) {
        for (String value_id : relationship.getIds()) {
            for (Block value : value_map) {
                if (value.getId().equals(value_id)) {
                    value_block = value;
                }
            }
        }
        return value_block;
    }

    public String extractKeyWord(Block keyBlock, List<Block> blockList) {
        if (keyBlock != null
                && keyBlock.getRelationships() != null && !keyBlock.getRelationships().isEmpty()) {
         return getKeyText(keyBlock, blockList, "", new Block());
        }
        return "";
    }

    private String getKeyText(Block keyBlock, List<Block> blockList, String text, Block word2) {
        for (Relationship relationship : keyBlock.getRelationships()) {
            if (relationship.getType().equals(TextractConstants.CHILD)) {
                for (String id : relationship.getIds()) {
                    Block word = (blockList.stream().filter(x -> x.getId().equals(id)).findFirst().orElse(word2));
                    if (word.getBlockType() != null && word.getBlockType().equals(TextractConstants.WORD)) {
                        text += word.getText() + " ";
                    }
                }
            }
        }
        return text;
    }

    public String extractValueWord(Block value_block, List<Block> block_map) {
        if (value_block != null
                && value_block.getRelationships() != null && !value_block.getRelationships().isEmpty()) {
            return getValueWord(value_block, block_map, "", new Block());
        }
        return "";
    }

    private String getValueWord(Block valueBlock, List<Block> blockMap, String text, Block word2) {
        for (Relationship relationship : valueBlock.getRelationships()) {
            if (relationship.getType().equals(TextractConstants.CHILD)) {
                for (String id : relationship.getIds()) {
                    text = getValueText(blockMap, text, word2, id);
                }
            }
        }
        return text;
    }

    private String getValueText(List<Block> blockMap, String text, Block word2, String id) {
        Block word = (blockMap.stream().filter(x -> x.getId().equals(id)).findFirst().orElse(word2));
        if (word.getBlockType() != null && word.getBlockType().equals(TextractConstants.WORD)) {
            text += word.getText() + " ";
        } else if (word.getBlockType() != null && word.getBlockType().equals(TextractConstants.SELECTION_ELEMENT)) {
            if (word.getSelectionStatus().equals(TextractConstants.SELECTED)) {
                text += "Selected";
            } else if (word.getSelectionStatus().equals(TextractConstants.NOT_SELECTED)) {
                text += "Not Selected";
            }
        }
        return text;
    }
}
