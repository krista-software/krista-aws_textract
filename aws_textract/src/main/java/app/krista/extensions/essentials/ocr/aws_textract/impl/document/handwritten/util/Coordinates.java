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
import com.amazonaws.services.textract.model.BoundingBox;
import com.amazonaws.services.textract.model.Relationship;

import java.util.List;

public final class Coordinates {

    private Coordinates() {
    }

    public static BoundingBox getTextCoordinates(Block key_block, List<Block> block_map) {
        return getTextCoOrd(key_block, block_map, new BoundingBox(), new Block());
    }

    private static BoundingBox getTextCoOrd(Block key_block, List<Block> block_map, BoundingBox textCoOrd, Block word2) {
        if (key_block != null
                && key_block.getRelationships() != null && !key_block.getRelationships().isEmpty()) {
            for (Relationship relationship : key_block.getRelationships()) {
                if (relationship.getType().equals(TextractConstants.CHILD)) {
                    for (String id : relationship.getIds()) {
                        Block word = (block_map.stream().filter(x -> x.getId().equals(id)).findFirst().orElse(word2));
                        if(word.getGeometry()!= null){
                            textCoOrd = word.getGeometry().getBoundingBox();
                        }
                    }
                }
            }
        }
        return textCoOrd;
    }
}
