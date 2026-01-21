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

package app.krista.extensions.essentials.ocr.aws_textract.impl.document.table.extractor;

import app.krista.extensions.essentials.ocr.aws_textract.impl.document.table.Lines;
import app.krista.extensions.essentials.ocr.aws_textract.impl.document.table.TableData;
import com.amazonaws.services.textract.model.Block;
import com.amazonaws.services.textract.model.BoundingBox;

import java.util.ArrayList;
import java.util.List;

public final class TableInformation {

    public Lines extractTableLines(List<Block> tableList, List<Block> cellList, List<Block> wordList) {
        return new Lines(tableList, cellList, wordList);
    }

    public TableData extractTableEntries(List<Block> tableLines, int columnSpan, int rowSpan) {
        return new TableData(tableLines, columnSpan, rowSpan);
    }

    public List<BoundingBox> extractTableCoordinates(List<Block> tableBlockList) {
        List<BoundingBox> tablesCo = new ArrayList<>();
        for (Block table : tableBlockList) {
            BoundingBox coordinates = new BoundingBox();
            coordinates.setWidth(table.getGeometry().getBoundingBox().getWidth());
            coordinates.setLeft(table.getGeometry().getBoundingBox().getLeft());
            coordinates.setHeight(table.getGeometry().getBoundingBox().getHeight());
            coordinates.setTop(table.getGeometry().getBoundingBox().getTop());
            tablesCo.add(coordinates);
        }
        return tablesCo;
    }
}
