/*
 * Soap Api Extension for Krista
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

package app.krista.extensions.development.api.soap.util;

import app.krista.extensions.development.api.soap.SoapApiAttributes;
import app.krista.extensions.development.api.soap.auth.AttributeStore;
import app.krista.extensions.development.api.soap.impl.Constants;

import java.io.IOException;

import static app.krista.extensions.development.api.soap.impl.Constants.GSON_JSON_MAPPER;

public class AuthUtils {

    public static String getAuthTypeKey(AttributeStore attributeStore) throws IOException {
        if (attributeStore.get(Constants.TOKEN) != null) {
            return Constants.TOKEN;
        } else if (attributeStore.get(Constants.BASIC) != null) {
            return Constants.BASIC;
        }
        System.err.println("Authentication configuration not found. Please configure authentication in the Extension Configuration tab before making requests.");
        return null;
    }

    public static SoapApiAttributes getSoapApiAttributes(AttributeStore attributeStore, String key) throws IOException {
        return GSON_JSON_MAPPER.fromString(
                GSON_JSON_MAPPER.toString(attributeStore.get(key)), SoapApiAttributes.class
        );
    }
}
