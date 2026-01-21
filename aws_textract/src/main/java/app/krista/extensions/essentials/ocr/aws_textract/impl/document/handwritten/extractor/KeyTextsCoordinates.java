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

import app.krista.extensions.essentials.ocr.aws_textract.impl.util.Validations;
import com.amazonaws.services.textract.model.Block;
import com.amazonaws.services.textract.model.BoundingBox;

import java.util.ArrayList;
import java.util.List;

import static app.krista.extensions.essentials.ocr.aws_textract.impl.document.handwritten.util.Coordinates.getTextCoordinates;

public final class KeyTextsCoordinates {

    public List<BoundingBox> extractCoordinates(List<Block> keyMap, List<Block> blockMap, List<BoundingBox> tablesCoordinates) {
        List<BoundingBox> keyTextCoordinates = new ArrayList<>();
        for (Block key_block : keyMap) {
            if (!Validations.isTablePart(key_block, tablesCoordinates)) {
                BoundingBox keyCoOrd = getTextCoordinates(key_block, blockMap);
                keyTextCoordinates.add(keyCoOrd);
            }
        }
        return keyTextCoordinates;
    }
}
