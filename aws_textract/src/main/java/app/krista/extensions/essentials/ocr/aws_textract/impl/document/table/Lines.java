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
import com.amazonaws.services.textract.model.Relationship;

import java.util.ArrayList;
import java.util.List;

public final class Lines {

    private final List<Block> tableList;
    private final List<Block> cellList;
    private final List<Block> wordList;

    public Lines(List<Block> tableList, List<Block> cellList, List<Block> wordList) {
        this.tableList = tableList;
        this.cellList = cellList;
        this.wordList = wordList;
    }
    public List<Block> fetch() {
        List<Block> lines = new ArrayList<>();
        for (Block table : tableList) {
            for (Relationship relationshipTable : table.getRelationships()) {
                for (String idTable : relationshipTable.getIds()) {
                    for (Block cell : cellList) {
                        if (cell.getId().equals(idTable)) {
                            String text = "";
                            Block newLine = new Block();
                            if (cell.getRelationships() != null) {
                                for (Relationship relationship : cell.getRelationships()) {
                                    int idNo = 0;
                                    for (String id : relationship.getIds()) {
                                        for (Block word : wordList) {
                                            if (word.getId().equals(id)) {
                                                if (idNo == 0) {
                                                    text += word.getText() + " ";
                                                    setNewLine(cell, newLine, word);
                                                    idNo++;
                                                } else
                                                    text += word.getText() + " ";
                                            }
                                        }
                                    }
                                }
                            } else {
                                setNewLine(cell, newLine, cell);
                            }
                            newLine.setText(text);
                            lines.add(newLine);
                        }
                    }
                }
            }
        }
        return lines;
    }

    private void setNewLine(Block cell, Block newLine, Block word) {
        newLine.setGeometry(word.getGeometry());
        newLine.setRowIndex(cell.getRowIndex());
        newLine.setColumnIndex(cell.getColumnIndex());
    }
}
