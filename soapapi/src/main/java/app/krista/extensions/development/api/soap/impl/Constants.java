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

package app.krista.extensions.development.api.soap.impl;

import app.krista.model.field.util.GsonJsonMapper;
import okhttp3.MediaType;

public class Constants {

    private Constants() {
        // Private constructor to prevent instantiation
    }

    public static final String VALUE = "value";
    public static final GsonJsonMapper GSON_JSON_MAPPER = GsonJsonMapper.create();
    public static final String BASIC = "Basic";
    public static final String TEXT = "Text";
    public static final MediaType XML_MIME_TYPE = MediaType.parse("application/xml");
    public static final String API_URL = "Api Url";
    public static final String AUTH_TYPE = "Auth Type";
    public static final String USERNAME = "Username";
    public static final String TOKEN = "Token";
    public static final String TOKEN_TYPE = "Token Type";
    public static final String PASSWORD = "password";
    public static final String HTTP_GET = "GET";
    public static final String HTTP_PUT = "PUT";
    public static final String HTTP_PATCH = "PATCH";
    public static final String HTTP_POST = "POST";
    public static final String HTTP_DELETE = "DELETE";
    public static final String STATUS_CODE = "Status Code";
    public static final String MESSAGE = "Error Message";
    public static final String DETAILS = "Details";

}