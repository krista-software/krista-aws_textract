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
import app.krista.extensions.essentials.ocr.aws_textract.impl.util.Validations;
import com.amazonaws.services.textract.model.Block;
import com.amazonaws.services.textract.model.BoundingBox;

import java.util.ArrayList;
import java.util.List;

public final class ValueWords {

    private ValueWords() {
    }

    public static List<String> extractValueWords(List<BoundingBox> tablesCoordinates, List<Block> wordList, List<Block> keyTextBlocks) {
        List<String> valTexts = new ArrayList<>();
        String valText = "";
        BoundingBox prevValTextCoordinates = new BoundingBox();
        Boolean firstEntry = true;
        for (Block word : wordList) {
            if (!Validations.isTablePart(word, tablesCoordinates)) {
                float leftCoordinate = word.getGeometry().getBoundingBox().getLeft();
                float topCoordinate = word.getGeometry().getBoundingBox().getTop();
                if (keyTextBlocks.contains(word)) {
                    if (!valText.equals("")) {
                        valTexts.add(valText);
                        valText = "";
                        firstEntry = true;
                    }
                } else {
                    if (firstEntry) {
                        if (word.getTextType().equals(TextractConstants.HANDWRITING)) {
                            valText += word.getText() + " ";
                            prevValTextCoordinates = word.getGeometry().getBoundingBox();
                            firstEntry = false;
                        }
                    } else {
                        if (word.getTextType().equals(TextractConstants.HANDWRITING)) {
                            float preValLeftCoordinate = prevValTextCoordinates.getLeft();
                            float preValWidth = prevValTextCoordinates.getWidth();
                            float preValTopCoordinate = prevValTextCoordinates.getTop();
                            if ((leftCoordinate - (preValLeftCoordinate + preValWidth)) < 0.04 && (leftCoordinate - (preValLeftCoordinate + preValWidth)) > 0.0 && topCoordinate - preValTopCoordinate < 0.05 && topCoordinate - preValTopCoordinate > -0.05) {
                                valText += word.getText() + " ";
                            } else {
                                valTexts.add(valText);
                                valTexts.add("");
                                valText = word.getText() + " ";
                            }
                            prevValTextCoordinates = word.getGeometry().getBoundingBox();
                        }
                    }
                }
            }
        }
        if (firstEntry.equals(false)) {
            valTexts.add(valText);
        }
        return valTexts;
    }
}
