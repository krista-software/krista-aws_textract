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

import com.amazonaws.services.textract.model.Block;

import java.util.*;

import static app.krista.extensions.essentials.ocr.aws_textract.impl.util.TextractHelper.*;

public final class KeyVal {

    private KeyVal() {
    }

    public static List<List<String>> getKeyVal(List<Block> keyLines, List<Block> valueLines) {
        List<List<String>> keyVal = getKeyValFromCriteriaTopToBottom(keyLines, valueLines);
        formKeyValCriteriaLeftToRight(keyLines, valueLines, keyVal);
        formKeyValCriteriaLeftToRightForDistantValues(keyLines, valueLines, keyVal);
        return keyVal;
    }

    private static List<List<String>> getKeyValFromCriteriaTopToBottom(List<Block> keyLines, List<Block> valueLines) {
        List<List<String>> keyVal = new ArrayList<>();
        Iterator<Block> valIterator = valueLines.listIterator();
        while (valIterator.hasNext()) {
            Block val = valIterator.next();
            float leftCoordinate = getLeftCoordinate(val);
            float heightCoordinate = getHeightCoordinate(val);
            float topCoordinate = getTopCoordinate(val);
            Iterator<Block> keyIterator = keyLines.listIterator();
            while (keyIterator.hasNext()) {
                Block key = keyIterator.next();
                float keyLeftCoordinate = getLeftCoordinate(key);
                float keyTopCoordinate = getTopCoordinate(key);
                float keyWidth = getWidth(key);
                /***
                 * Here we are getting best mapping results for these constant values (0.009, -0.005, 0.1 and -0.1)
                 * ***/
                if ((topCoordinate + heightCoordinate - keyTopCoordinate) < 0.009 && (topCoordinate + heightCoordinate - keyTopCoordinate) > -0.005 && (leftCoordinate - keyLeftCoordinate - keyWidth) < 0.1 && (leftCoordinate - keyLeftCoordinate - keyWidth) > -0.1) {
                    addEntriesToKeyVal(keyVal, valIterator, val, keyIterator, key);
                }
            }
        }
        return keyVal;
    }

    private static void formKeyValCriteriaLeftToRight(List<Block> keyLines, List<Block> valueLines, List<List<String>> keyVal) {
        Iterator<Block> valIterator = valueLines.listIterator();
        while (valIterator.hasNext()) {
            Block val = valIterator.next();
            float leftCoordinate = getLeftCoordinate(val);
            float topCoordinate = getTopCoordinate(val);
            Iterator<Block> keyIterator = keyLines.listIterator();
            filterByCriteriaLeftToRightForCloseValues(keyVal, valIterator, val, leftCoordinate, topCoordinate, keyIterator);
        }
    }

    private static void filterByCriteriaLeftToRightForCloseValues(List<List<String>> keyVal, Iterator<Block> valIterator, Block val, float l, float t, Iterator<Block> keyIterator) {
        while (keyIterator.hasNext()) {
            Block key = keyIterator.next();
            float leftCoordinate = getLeftCoordinate(key);
            float topCoordinate = getTopCoordinate(key);
            float width = getWidth(key);
            /***
             * Here we are getting best mapping results for these constant values (0.009, -0.009, 0.1 and 0.0)
             * ***/
            if ((t - topCoordinate) < 0.009 && (t - topCoordinate) > -0.009 && (l - leftCoordinate - width) < 0.1 && (l - leftCoordinate - width) > 0.0) {
                addEntriesToKeyVal(keyVal, valIterator, val, keyIterator, key);
                break;
            }
        }
    }

    private static void formKeyValCriteriaLeftToRightForDistantValues(List<Block> keyLines, List<Block> valueLines, List<List<String>> keyVal) {
        Iterator<Block> valIterator = valueLines.listIterator();
        while (valIterator.hasNext()) {
            Block val = valIterator.next();
            float leftCoordinate = getLeftCoordinate(val);
            float topCoordinate = getTopCoordinate(val);
            Iterator<Block> keyIterator = keyLines.listIterator();
            filterByCriteriaLeftToRightForDistantValues(keyVal, valIterator, val, leftCoordinate, topCoordinate, keyIterator);
        }
    }


    private static void filterByCriteriaLeftToRightForDistantValues(List<List<String>> keyVal, Iterator<Block> valIterator, Block val, float l, float t, Iterator<Block> keyIterator) {
        while (keyIterator.hasNext()) {
            Block key = keyIterator.next();
            float leftCoordinate = getLeftCoordinate(key);
            float topCoordinate = getTopCoordinate(key);
            float width = getWidth(key);
            /***
             * Here we are getting best mapping results for these constant values (0.009, -0.05, 0.1 and 0.0)
             * ***/
            if ((t - topCoordinate) < 0.009 && (t - topCoordinate) > -0.05 && (l - leftCoordinate - width) < 0.1 && (l - leftCoordinate - width) > 0.0) {
                addEntriesToKeyVal(keyVal, valIterator, val, keyIterator, key);
            }
        }
    }

    public static Map<String, List<String>> retrieveKeyVal(List<List<String>> keyValuePairs) {
        Map<String, List<String>> keyValInfo = new LinkedHashMap<>();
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
        return keyValInfo;
    }

    private static void addEntriesToKeyVal(List<List<String>> keyVal, Iterator<Block> valIterator, Block val, Iterator<Block> keyIterator, Block key) {
        keyVal.add(List.of(key.getText().trim(), val.getText().trim()));
        keyIterator.remove();
        valIterator.remove();
        return;
    }
}
