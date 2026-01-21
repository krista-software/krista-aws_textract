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

package app.krista.extensions.essentials.ocr.aws_textract.impl.document.handwritten.executor;

import app.krista.extensions.essentials.ocr.aws_textract.impl.util.TextractConstants;
import com.amazonaws.services.textract.model.Block;

import java.util.List;
import java.util.Map;

public final class TextractOperation {

    public List<List<String>> addKeysWithNoValue(List<List<String>> keyValPairs, List<Block> keyLines) {
        for (Block key : keyLines) {
            /***Since the key does not have any value, we will add empty string as value.***/
            keyValPairs.add(List.of(key.getText().trim(), ""));
        }
        return keyValPairs;
    }

    public void addUnmappedValToKeyValPairsMap(Map<String, Object> keyValPairsMap, List<List<String>> unmappedVal) {
        int serialNo = 1;
        for (List<String> list : unmappedVal) {
            keyValPairsMap.put(TextractConstants.UNMAPPED + serialNo, list.get(1));
            serialNo++;
        }
    }
}
