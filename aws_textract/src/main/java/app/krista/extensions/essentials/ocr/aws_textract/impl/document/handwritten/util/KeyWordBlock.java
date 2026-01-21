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

import java.util.List;

public final class KeyWordBlock {

    private KeyWordBlock() {
    }

    public static void retrieveKeyWordBlocks(Block key_block, List<Block> block_map, List<String> keyWords, List<Block> keyWordBlocks) {
        Block word2 = new Block();
        String text = "";
        addValidWordToKeyWordsFromKeyBlock(key_block, block_map, keyWords, keyWordBlocks, word2, text);
    }

    private static void addValidWordToKeyWordsFromKeyBlock(Block key_block, List<Block> block_map, List<String> keyWords, List<Block> keyWordBlocks, Block word2, String text) {
        if (key_block != null
                && key_block.getRelationships() != null && !key_block.getRelationships().isEmpty()) {
            for (Relationship relationship : key_block.getRelationships()) {
                text = addWordFromValidRelationshipIds(block_map, keyWordBlocks, word2, text, relationship);
            }
        }
        keyWords.add(text);
    }

    private static String addWordFromValidRelationshipIds(List<Block> block_map, List<Block> keyWordBlocks, Block word2, String text, Relationship relationship) {
        if (relationship.getType().equals(TextractConstants.CHILD)) {
            StringBuilder textBuilder = new StringBuilder(text);
            text = getTextForValidRelationshipIds(block_map, keyWordBlocks, word2, relationship, textBuilder);
        }
        return text;
    }

    private static String getTextForValidRelationshipIds(List<Block> block_map, List<Block> keyWordBlocks, Block word2, Relationship relationship, StringBuilder textBuilder) {
        String text;
        for (String id : relationship.getIds()) {
            Block word = (block_map.stream().filter(x -> x.getId().equals(id)).findFirst().orElse(word2));
            if (word.getBlockType() != null && word.getBlockType().equals(TextractConstants.WORD)) {
                textBuilder.append(word.getText()).append(" ");
                keyWordBlocks.add(word);
            }
        }
        text = textBuilder.toString();
        return text;
    }
}
