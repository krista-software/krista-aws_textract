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

package app.krista.extensions.essentials.ocr.aws_textract;

import app.krista.extension.executor.Invoker;
import app.krista.extension.impl.anno.Extension;
import app.krista.extension.impl.anno.Field;
import app.krista.extension.impl.anno.InvokerRequest;
import app.krista.extension.impl.anno.Java;
import app.krista.extension.impl.anno.StaticResource;
import app.krista.extensions.essentials.ocr.aws_textract.impl.service.Textract;
import app.krista.extensions.essentials.ocr.aws_textract.impl.util.TextractConstants;
import com.amazonaws.services.textract.model.AmazonTextractException;
import com.amazonaws.services.textract.model.InvalidJobIdException;

import javax.inject.Inject;
import javax.inject.Named;
import java.io.IOException;
import java.util.Map;

@Field(type = "Text", name = TextractConstants.ACCESS_KEY)
@Field(type = "Text", name = TextractConstants.SECRET_KEY)
@Extension(version = "2.0.4", name = "Textract")
@StaticResource(path = "docs", file = "docs")
@Java(version = Java.Version.JAVA_21)
public final class AwsTextractExtension {

    private final Invoker textractInvoker;

    @Inject
    public AwsTextractExtension(@Named("self") Invoker textractInvoker) {
        this.textractInvoker = textractInvoker;
    }

    @InvokerRequest(InvokerRequest.Type.CUSTOM_TABS)
    public Map<String, String> getCustomTabs() {
        return Map.of("Documentation", "static/docs");
    }

    @InvokerRequest(InvokerRequest.Type.VALIDATE_ATTRIBUTES)
    public void validateAttributes(Map<String, Object> attributes) throws IOException {
        validateInvokerAttributes(attributes);
        testConnection(attributes);
    }

    @InvokerRequest(InvokerRequest.Type.TEST_CONNECTION)
    public void testConnection() throws IOException {
        validateInvokerAttributes(textractInvoker.getAttributes());
    }

    private void testConnection(Map<String, Object> attributes) throws IOException {
        Textract textract = new Textract((String) attributes.get(TextractConstants.ACCESS_KEY), (String) attributes.get(TextractConstants.SECRET_KEY));
        try {
            textract.getResultByJobId("DummyJobId", null);
        } catch (InvalidJobIdException cause) {
            /***
             This Exception is because of the wrong jobID which is being provided. We get this exception only after the connection is established so no need to throw exception here.
             ***/
        } catch (AmazonTextractException cause) {
            throw new IllegalStateException(TextractConstants.CONNECTION_FAILED);
        }
    }

    private void validateInvokerAttributes(Map<String, Object> attributes) throws IOException {
        Boolean validAccessKey = attributes.get(TextractConstants.ACCESS_KEY) != null && !attributes.get(TextractConstants.ACCESS_KEY).toString().trim().isEmpty();
        Boolean validSecretKey = attributes.get(TextractConstants.SECRET_KEY) != null && !attributes.get(TextractConstants.SECRET_KEY).toString().trim().isEmpty();

        if (!validAccessKey && !validSecretKey) {
            throw new IllegalStateException(TextractConstants.MISSING_REQUIRED_ATTRIBUTES);
        } else if (!validAccessKey) {
            throw new IllegalStateException(TextractConstants.MISSING_ACCESS_KEY);
        } else if (!validSecretKey) {
            throw new IllegalStateException(TextractConstants.MISSING_SECRET_KEY);
        }
    }
}
