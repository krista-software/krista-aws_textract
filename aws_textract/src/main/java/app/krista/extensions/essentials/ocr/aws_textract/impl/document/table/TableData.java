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

package app.krista.extensions.essentials.ocr.aws_textract.impl.document.table;

import com.amazonaws.services.textract.model.Block;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public final class TableData {

    private final List<Block> tableLines;
    private final int columnSpan;
    private final int rowSpan;

    public TableData(List<Block> tableLines, int columnSpan, int rowSpan) {
        this.tableLines = tableLines;
        this.columnSpan = columnSpan;
        this.rowSpan = rowSpan;
    }

    public List<List<String>> fetch() {
        List<List<String>> tableEntry = new ArrayList<>();
        int numberOfIteration = 0;
        int columnNo = 1;
        List<String> entry = new ArrayList<>();
        fillTableEntry(tableEntry, numberOfIteration, columnNo, entry, new CopyOnWriteArrayList<>(tableLines));
        tableEntry.add(entry);
        return tableEntry;
    }

    private void fillTableEntry(List<List<String>> tableEntry, int numberOfIteration, int columnNo, List<String> entry, CopyOnWriteArrayList<Block> lines) {
        for (Block line : lines) {
            if (numberOfIteration < (rowSpan * columnSpan)) {
                if (columnNo <= columnSpan) {
                    entry.add(line.getText());
                    tableLines.remove(line);
                    columnNo++;
                } else {
                    CopyOnWriteArrayList<String> entryCopy = new CopyOnWriteArrayList<>(entry);
                    tableEntry.add(entryCopy);
                    entry.clear();
                    entry.add(line.getText());
                    tableLines.remove(line);
                    columnNo = 2;
                }
                numberOfIteration++;
            }
        }
    }
}
