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

package app.krista.extensions.essentials.ocr.aws_textract.impl.document.table.processor;

import app.krista.extensions.essentials.ocr.aws_textract.impl.document.table.TableData;
import app.krista.extensions.essentials.ocr.aws_textract.impl.document.table.extractor.TableInformation;
import app.krista.extensions.essentials.ocr.aws_textract.impl.document.table.extractor.column_row_span.RowColumnSpan;
import com.amazonaws.services.textract.model.Block;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class TableProcessor {

    public Map<String, Object> getTableKeyValMap(List<Block> tableList, List<Block> cellList, List<Block> tableLines, TableInformation tableInformationExtractor,
            List<Map<String, Object>> locations, boolean sendLocation) {
        return getTableContents(tableList, cellList, tableLines, tableInformationExtractor, locations, sendLocation);
    }

    private Map<String, Object> getTableContents(List<Block> tableList, List<Block> cellList, List<Block> tableLines, TableInformation tableInformationExtractor,
            List<Map<String, Object>> locations, boolean sendLocation) {
        Map<String, Object> tableContents = new LinkedHashMap<>();
        getDataForEachTable(tableList, cellList, tableLines, tableInformationExtractor, tableContents, new RowColumnSpan(), locations, sendLocation);
        return tableContents;
    }

    private void getDataForEachTable(List<Block> tableList, List<Block> cellList, List<Block> tableLines, TableInformation tableInformationExtractor, Map<String, Object> tableContents, RowColumnSpan spanExtractor,
            List<Map<String, Object>> locations, boolean sendLocation) {
        int tableCount = 1;
        for (Block table : tableList) {
            int columnSpan = spanExtractor.extractColumnSpan(table, cellList);
            int rowSpan = spanExtractor.extractRowSpan(table, cellList);
            TableData tableData = tableInformationExtractor.extractTableEntries(tableLines, columnSpan, rowSpan);
            tableContents.put("Table " + tableCount, tableData.fetch());
            if(sendLocation){
                Map<String,Object> coordinates = new HashMap<>();
                coordinates.put("Key","Table " + tableCount);
                coordinates.put("left",table.getGeometry().getBoundingBox().getLeft().doubleValue());
                coordinates.put("top",table.getGeometry().getBoundingBox().getTop().doubleValue());
                coordinates.put("height",table.getGeometry().getBoundingBox().getHeight().doubleValue());
                coordinates.put("width",table.getGeometry().getBoundingBox().getWidth().doubleValue());
                coordinates.put("page", table.getPage());
                locations.add(coordinates);
            }
            tableCount++;
        }
    }
}
