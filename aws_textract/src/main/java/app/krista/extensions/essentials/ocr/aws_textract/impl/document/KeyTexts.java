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

import java.util.ArrayList;
import java.util.List;

public final class KeyTexts {
    private List<Block> keyTextBlocks;
    private List<String> keyTexts;

    public KeyTexts() {
        this.keyTextBlocks = new ArrayList<>();
        this.keyTexts = new ArrayList<>();
    }

    public List<Block> getKeyTextBlocks() {
        return keyTextBlocks;
    }

    public List<String> getKeyTexts() {
        return keyTexts;
    }

}
