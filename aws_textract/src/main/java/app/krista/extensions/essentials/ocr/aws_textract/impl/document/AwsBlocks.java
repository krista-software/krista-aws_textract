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

package app.krista.extensions.essentials.ocr.aws_textract.impl.document;

import com.amazonaws.services.textract.model.Block;

import java.util.List;

public final class AwsBlocks {

    private List<Block> keyBlocks;
    private List<Block> valueBlocks;
    private List<Block> blocks;

    public List<Block> getKeyBlocks() {
        return keyBlocks;
    }

    public List<Block> getValueBlocks() {
        return valueBlocks;
    }

    public List<Block> getBlocks() {
        return blocks;
    }

    public void setKeyBlocks(List<Block> keyBlocks) {
        this.keyBlocks = keyBlocks;
    }

    public void setValueBlocks(List<Block> valueBlocks) {
        this.valueBlocks = valueBlocks;
    }

    public void setBlocks(List<Block> blocks) {
        this.blocks = blocks;
    }
}
