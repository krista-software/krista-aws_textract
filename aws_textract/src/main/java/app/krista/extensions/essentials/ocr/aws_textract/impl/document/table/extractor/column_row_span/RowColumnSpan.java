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

package app.krista.extensions.essentials.ocr.aws_textract.impl.document.table.extractor.column_row_span;

import com.amazonaws.services.textract.model.Block;
import com.amazonaws.services.textract.model.Relationship;

import java.util.List;

public final class RowColumnSpan {

    public int extractColumnSpan(Block table, List<Block> cellList) {
        int colSpan = 0;
        for (Relationship relationship : table.getRelationships()) {
            for (String id : relationship.getIds()) {
                colSpan = getColSpan(cellList, colSpan, id);
            }
        }
        return colSpan;
    }

    public int extractRowSpan(Block table, List<Block> cellList) {
        int rowSpan = 0;
        for (Relationship relationship : table.getRelationships()) {
            for (String id : relationship.getIds()) {
                rowSpan = getRowSpan(cellList, rowSpan, id);
            }
        }
        return rowSpan;
    }

    private int getColSpan(List<Block> cellList, int colSpan, String id) {
        for (Block cell : cellList) {
            if (cell.getId().equals(id)) {
                colSpan = Math.max(colSpan, cell.getColumnIndex());
            }
        }
        return colSpan;
    }

    private int getRowSpan(List<Block> cellList, int rowSpan, String id) {
        for (Block cell : cellList) {
            if (cell.getId().equals(id)) {
                rowSpan = Math.max(rowSpan, cell.getRowIndex());
            }
        }
        return rowSpan;
    }
}
