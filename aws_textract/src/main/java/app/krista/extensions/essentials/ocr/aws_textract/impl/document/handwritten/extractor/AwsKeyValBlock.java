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

import app.krista.extensions.essentials.ocr.aws_textract.impl.document.AwsBlocks;
import app.krista.extensions.essentials.ocr.aws_textract.impl.util.TextractConstants;
import com.amazonaws.services.textract.model.AnalyzeDocumentResult;
import com.amazonaws.services.textract.model.Block;
import com.amazonaws.services.textract.model.GetDocumentAnalysisResult;

import java.util.ArrayList;
import java.util.List;

public final class AwsKeyValBlock {

    public AwsBlocks extract(AnalyzeDocumentResult result) {
        return getAwsBlocks(result.getBlocks());
    }

    public AwsBlocks extract(GetDocumentAnalysisResult result) {
        return getAwsBlocks(result.getBlocks());
    }

    private AwsBlocks getAwsBlocks(List<Block> blocks) {
        AwsBlocks awsBlocks = createAwsBlocks(blocks);
        for (Block block : awsBlocks.getBlocks()) {
            if (block.getBlockType() != null && block.getBlockType().equals(TextractConstants.KEY_VAL_SET)) {
                if (block.getEntityTypes().contains(TextractConstants.KEY)) {
                    awsBlocks.getKeyBlocks().add(block);
                } else {
                    awsBlocks.getValueBlocks().add(block);
                }
            }
        }
        return awsBlocks;
    }

    private AwsBlocks createAwsBlocks(List<Block> blocks) {
        AwsBlocks awsBlocks = new AwsBlocks();
        awsBlocks.setBlocks(blocks);
        awsBlocks.setKeyBlocks(new ArrayList<>());
        awsBlocks.setValueBlocks(new ArrayList<>());
        return awsBlocks;
    }
}
