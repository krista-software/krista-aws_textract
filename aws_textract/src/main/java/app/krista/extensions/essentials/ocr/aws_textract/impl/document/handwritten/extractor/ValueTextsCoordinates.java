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

import app.krista.extensions.essentials.ocr.aws_textract.impl.util.TextractConstants;
import app.krista.extensions.essentials.ocr.aws_textract.impl.util.Validations;
import com.amazonaws.services.textract.model.Block;
import com.amazonaws.services.textract.model.BoundingBox;

import java.util.ArrayList;
import java.util.List;

public final class ValueTextsCoordinates {

    public List<BoundingBox> extractCoordinates(List<Block> wordList, List<Block> keyTextBlocks, List<BoundingBox> tablesCoordinates) {
        return getValWordCoordinates("", true, new BoundingBox(), new BoundingBox(), wordList, tablesCoordinates, keyTextBlocks);
    }

    private List<BoundingBox> getValWordCoordinates(String valText, Boolean firstEntry, BoundingBox prevValTextCoordinates, BoundingBox firstWordCoordinates, List<Block> wordList, List<BoundingBox> tablesCoordinates, List<Block> keyTextBlocks) {
        List<BoundingBox> valWordCoordinates = new ArrayList<>();
        for (Block word : wordList) {
            if (!Validations.isTablePart(word, tablesCoordinates)) {
                float leftCoordinate = word.getGeometry().getBoundingBox().getLeft();
                float topCoordinate = word.getGeometry().getBoundingBox().getTop();
                if (keyTextBlocks.contains(word)) {
                    if (!valText.equals("")) {
                        valWordCoordinates.add(firstWordCoordinates);
                        valText = "";
                        firstEntry = true;
                    }
                } else {
                    if (firstEntry) {
                        if (word.getTextType().equals(TextractConstants.HANDWRITING)) {
                            valText += word.getText() + " ";
                            prevValTextCoordinates = word.getGeometry().getBoundingBox();
                            firstWordCoordinates = prevValTextCoordinates;
                            firstEntry = false;
                        }
                    } else {
                        if (word.getTextType().equals(TextractConstants.HANDWRITING)) {
                            float leftPreValueTextCoordinate = prevValTextCoordinates.getLeft();
                            float prevValTextWidth = prevValTextCoordinates.getWidth();
                            float topPreValueTextCoordinate = prevValTextCoordinates.getTop();
                            /***
                             * Here we are getting best mapping results for these constant values (0.04, 0.0, 0.05 and -0.05)
                             * ***/
                            if ((leftCoordinate - (leftPreValueTextCoordinate + prevValTextWidth)) < 0.04 && (leftCoordinate - (leftPreValueTextCoordinate + prevValTextWidth)) > 0.0 && topCoordinate - topPreValueTextCoordinate < 0.05 && topCoordinate - topPreValueTextCoordinate > -0.05) {
                                valText += word.getText() + " ";
                                prevValTextCoordinates = word.getGeometry().getBoundingBox();
                            } else {
                                valWordCoordinates.add(firstWordCoordinates);
                                valWordCoordinates.add(new BoundingBox());
                                valText = word.getText() + " ";
                                prevValTextCoordinates = word.getGeometry().getBoundingBox();
                                firstWordCoordinates = prevValTextCoordinates;
                            }
                        }
                    }
                }
            }
        }

        if (firstEntry.equals(false)) {
            valWordCoordinates.add(firstWordCoordinates);
        }
        return valWordCoordinates;
    }
}
