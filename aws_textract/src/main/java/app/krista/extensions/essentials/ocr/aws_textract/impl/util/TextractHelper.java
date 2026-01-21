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

package app.krista.extensions.essentials.ocr.aws_textract.impl.util;

import app.krista.extensions.essentials.ocr.aws_textract.impl.mapper.JsonMapper;
import app.krista.model.base.File;
import com.amazonaws.services.textract.model.Block;
import com.amazonaws.services.textract.model.BlockType;
import com.amazonaws.services.textract.model.GetDocumentTextDetectionResult;
import com.google.gson.reflect.TypeToken;

import java.io.BufferedWriter;
import java.io.IOException;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

public final class TextractHelper {

    private TextractHelper() {
    }

    public static Map<String, Object> removeUnwantedUnmappedValues(Map<String, Object> processedKeyValData) {
        Map<String, Object> unmappedValues = new LinkedHashMap<>();
        Map<String, Object> modifiedProcessedKeyValData = new LinkedHashMap<>();
        processedKeyValData.forEach((k, v) -> {
            if (k.startsWith(TextractConstants.UNMAPPED.trim())) {
                unmappedValues.put(k, v);
            } else {
                modifiedProcessedKeyValData.put(k, v);
            }
        });
        removeUnwantedUnmappedValues(modifiedProcessedKeyValData, unmappedValues);
        return modifiedProcessedKeyValData;
    }

    private static void removeUnwantedUnmappedValues(Map<String, Object> modifiedProcessedKeyValData, Map<String, Object> unmappedVal) {
        AtomicInteger serialNo = new AtomicInteger(1);
        unmappedVal.forEach((k, v) -> {
            AtomicBoolean isPresent = new AtomicBoolean(false);
            modifiedProcessedKeyValData.forEach((key, val) -> {
                if (val.toString().equals(v.toString())) {
                    isPresent.set(true);
                }
            });
            if (!isPresent.get()) {
                modifiedProcessedKeyValData.put(TextractConstants.UNMAPPED + serialNo, v.toString());
                serialNo.getAndIncrement();
            }
        });
    }

    public static void writeTextBlockContents(GetDocumentTextDetectionResult result, BufferedWriter bw) throws IOException {
        for (Block block : result.getBlocks()) {
            if (block.getBlockType() != null && block.getBlockType().equals(BlockType.LINE.toString())) {
                bw.write(block.getText());
                bw.newLine();
            }
        }
    }

    public static Float getTopCoordinate(Block block) {
        return block.getGeometry().getBoundingBox().getTop();
    }

    public static Float getLeftCoordinate(Block block) {
        return block.getGeometry().getBoundingBox().getLeft();
    }

    public static Float getWidth(Block block) {
        return block.getGeometry().getBoundingBox().getWidth();
    }

    public static Float getHeightCoordinate(Block block) {
        return block.getGeometry().getBoundingBox().getHeight();
    }

    public static List<File> getFilesFromInputFile(Object inputFile) {
        Type fileListType = new TypeToken<ArrayList<File>>() {
        }.getType();
        return JsonMapper.fromJson(JsonMapper.toJson(inputFile), fileListType);
    }

}
