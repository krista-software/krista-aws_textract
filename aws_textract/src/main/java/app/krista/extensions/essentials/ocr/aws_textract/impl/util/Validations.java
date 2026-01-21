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

import com.amazonaws.services.textract.model.Block;
import com.amazonaws.services.textract.model.BoundingBox;

import java.util.List;

public final class Validations {

    private Validations() {
    }

    public static boolean isTablePart(Block line, List<BoundingBox> tablesCoordinates) {
        float leftCoordinate = line.getGeometry().getBoundingBox().getLeft();
        float width = line.getGeometry().getBoundingBox().getWidth();
        float heightCoordinate = line.getGeometry().getBoundingBox().getHeight();
        float topCoordinate = line.getGeometry().getBoundingBox().getTop();
        return isInsideTable(tablesCoordinates, leftCoordinate, width, heightCoordinate, topCoordinate);
    }

    private static boolean isInsideTable(List<BoundingBox> tablesCoordinates, float l, float w, float h, float t) {
        for (BoundingBox tableCoordinate : tablesCoordinates) {
            float leftCoordinate = tableCoordinate.getLeft();
            float width = tableCoordinate.getWidth();
            float heightCoordinate = tableCoordinate.getHeight();
            float topCoordinate = tableCoordinate.getTop();
            if (leftCoordinate <= l && topCoordinate <= t && (leftCoordinate + width) >= (l + w) && (topCoordinate + heightCoordinate) >= (t + h)) {
                return true;
            }
        }
        return false;
    }
}
