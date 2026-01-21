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

/**
 * Represents the status of an AWS Textract job.
 * Provides utility methods to check job completion status.
 */
public enum JobStatus {
    SUCCEEDED,
    PARTIAL_SUCCESS,
    IN_PROGRESS,
    FAILED;

    /**
     * Converts AWS Textract job status string to JobStatus enum.
     *
     * @param status The status string from AWS Textract API
     * @return JobStatus enum value
     */
    public static JobStatus from(String status) {
        if (TextractConstants.SUCCEEDED.equals(status)) {
            return SUCCEEDED;
        } else if (TextractConstants.PARTIAL_SUCCESS.equals(status)) {
            return PARTIAL_SUCCESS;
        } else if (TextractConstants.IN_PROGRESS.equals(status)) {
            return IN_PROGRESS;
        } else {
            return FAILED;
        }
    }

    /**
     * Checks if the job has completed successfully (either fully or partially).
     *
     * @return true if job is SUCCEEDED or PARTIAL_SUCCESS, false otherwise
     */
    public boolean isComplete() {
        return this == SUCCEEDED || this == PARTIAL_SUCCESS;
    }

    /**
     * Gets the display message for this status.
     *
     * @return Status message string
     */
    public String getMessage() {
        return this.name();
    }
}

