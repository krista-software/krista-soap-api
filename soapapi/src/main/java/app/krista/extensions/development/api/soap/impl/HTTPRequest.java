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

import app.krista.extensions.development.api.soap.SoapApiAttributes;
import app.krista.extensions.development.api.soap.auth.AttributeStore;
import app.krista.extensions.development.api.soap.auth.AuthPayload;
import app.krista.extensions.development.api.soap.util.AuthUtils;
import app.krista.extensions.development.api.soap.util.KristaMediaClient;
import com.google.gson.reflect.TypeToken;
import com.kristasoft.common.jaxrs.impl.BasicAuthorizationHeader;
import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.Request;
import okhttp3.RequestBody;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.lang.reflect.Type;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class HTTPRequest {

    private final Logger logger = LoggerFactory.getLogger(HTTPRequest.class);
    public static final String BEARER = "Bearer ";
    private static final MediaType STREAM_MIME_TYPE = MediaType.parse("application/octet-stream");
    private final AttributeStore attributeStore;
    private final KristaMediaClient kristaMediaClient;

    public HTTPRequest(AttributeStore attributeStore, KristaMediaClient kristaMediaClient) {
        this.attributeStore = attributeStore;
        this.kristaMediaClient = kristaMediaClient;
    }

    public static HTTPRequest getInstance(AttributeStore attributeStore, KristaMediaClient kristaMediaClient) {
        return new HTTPRequest(attributeStore, kristaMediaClient);
    }

    public Request create(String url, String methodType, List<Map<String, Object>> headers,
                          List<Map<String, Object>> queryParameters, Map<String, Object> payload) throws IOException {
        if (url == null) {
            throw new IllegalArgumentException("Missing Service URL: A valid URL is required to connect to the SOAP service.\n\n" +
                    "What to do:\n" +
                    "1. Provide a complete URL including the protocol (http:// or https://)\n" +
                    "2. Example: https://api.example.com/soap/service\n" +
                    "3. Verify the URL with your service provider if unsure");
        }

        String urlWithQueryParams = getUrl(url, queryParameters);
        if (!isUrlValid(urlWithQueryParams)) {
            if (logger.isDebugEnabled()) {
                logger.debug("Invalid URL provided: '{}'", url);
            }
            throw new IllegalArgumentException("Invalid URL Format: The provided URL '" + url + "' is not properly formatted.\n\n" +
                    "What to do:\n" +
                    "1. Ensure the URL starts with 'http://' or 'https://'\n" +
                    "2. Check for typos or missing parts in the URL\n" +
                    "3. Valid example: https://api.example.com/soap/service\n" +
                    "4. Remove any extra spaces or special characters");
        }

        if (!isMethodTypeValid(methodType)) {
            if (logger.isDebugEnabled()) {
                logger.debug("Invalid HTTP method type provided: '{}'", methodType);
            }
            throw new IllegalArgumentException("Unsupported HTTP Method: The method '" + methodType + "' is not supported.\n\n" +
                    "What to do:\n" +
                    "1. Use one of these supported methods: GET, POST, PUT, PATCH, DELETE\n" +
                    "2. Check your service documentation for the correct method\n" +
                    "3. Most SOAP services use POST method\n" +
                    "4. Verify the method name is spelled correctly (case-insensitive)");
        }

        Request.Builder requestBuilder = new Request.Builder()
                .url(urlWithQueryParams)
                .method(methodType, getBody(payload, methodType, headers));
        createAuthHeader(requestBuilder);
        addCustomHeaders(headers, requestBuilder);
        return requestBuilder.build();
    }

    /**
     * This method adds authentication Header if Authentication is provided with Authentication Tab
     *
     * @param requestBuilder builder pattern used to create HTTP requests
     */
    private void createAuthHeader(Request.Builder requestBuilder) throws IOException {

        String key = AuthUtils.getAuthTypeKey(attributeStore);
        if (key == null) {
            logger.debug("No authentication type found in the attributeStore");
        } else {
            SoapApiAttributes soapApiAttributesForHeader = AuthUtils.getSoapApiAttributes(attributeStore, key);
            if (soapApiAttributesForHeader.getAuthType().equals(AuthPayload.AuthType.Basic)) {
                BasicAuthorizationHeader basicAuthorizationHeader = BasicAuthorizationHeader
                        .create(soapApiAttributesForHeader.getUserName(), soapApiAttributesForHeader.getPassWord());
                String authorization = basicAuthorizationHeader.getAuthorization();
                requestBuilder.addHeader("Authorization", "Basic " + authorization);
            } else {
                if (soapApiAttributesForHeader.getTokenType().equalsIgnoreCase("Bearer")) {
                    requestBuilder.addHeader("Authorization", BEARER + soapApiAttributesForHeader.getToken());
                } else {
                    requestBuilder.addHeader(soapApiAttributesForHeader.getTokenType(), soapApiAttributesForHeader.getToken());
                }
            }
        }
    }

    private String getUrl(String url, List<Map<String, Object>> queryParameters) {
        if (url == null || url.isEmpty() || queryParameters == null || queryParameters.isEmpty())
            return url;

        StringBuilder queryParamBuilder = new StringBuilder();
        queryParamBuilder.append(url).append("?");

        for (Map<String, Object> queryParam : queryParameters) {
            Object key = queryParam.get("key");
            Object value = queryParam.get(Constants.VALUE);
            if (key != null && value != null) {
                queryParamBuilder.append(key).append("=").append(value).append("&");
            }
        }

        if (queryParamBuilder.charAt(queryParamBuilder.length() - 1) == '&') {
            queryParamBuilder.deleteCharAt(queryParamBuilder.length() - 1);
        }

        return queryParamBuilder.toString();
    }


    private void addCustomHeaders(List<Map<String, Object>> headers, Request.Builder requestBuilder) {
        if (headers != null && requestBuilder != null) {
            for (Map<String, Object> queryParam : headers) {
                Object key = queryParam.get("key");
                Object value = queryParam.get(Constants.VALUE);
                if (key != null && value != null) {
                    requestBuilder.addHeader(key.toString(), value.toString());
                }
            }
        }
    }

    private RequestBody createRequestBodyFromFile(java.io.File file) {
        return new MultipartBody.Builder()
                .setType(MultipartBody.FORM)
                .addFormDataPart("file", file.getName(), RequestBody.Companion.create(file, STREAM_MIME_TYPE))
                .build();
    }

    private RequestBody getBody(Map<String, Object> payload, String methodType, List<Map<String, Object>> headers) {
        if (Constants.HTTP_GET.equalsIgnoreCase(methodType)) {
            return null;
        }

        if (hasFilePayload(payload)) {
            List<java.io.File> ticketFiles = downloadFilesFromPayload(payload);
            if (!ticketFiles.isEmpty()) {
                return createRequestBodyFromFile(ticketFiles.get(0));
            }
        }

        return createXmlRequestBody(payload, headers);
    }

    private boolean hasFilePayload(Map<String, Object> payload) {
        return payload.get("file") != null;
    }

    private List<java.io.File> downloadFilesFromPayload(Map<String, Object> payload) {
        List<java.io.File> ticketFiles = new ArrayList<>();
        List<app.krista.model.base.File> kristaFiles = getKristaFilesFromPayload(payload);

        for (app.krista.model.base.File currentFile : kristaFiles) {
            try {
                ticketFiles.add(kristaMediaClient.toJavaFile(currentFile));
            } catch (IOException cause) {
                logger.debug(cause.getMessage());
            }
        }

        return ticketFiles;
    }

    @SuppressWarnings("unchecked")
    private List<app.krista.model.base.File> getKristaFilesFromPayload(Map<String, Object> payload) {
        Type fileListType = new TypeToken<ArrayList<app.krista.model.base.File>>() {
        }.getType();
        List<app.krista.model.base.File> files = (List<app.krista.model.base.File>) payload.get("file");
        String serializedFiles = Constants.GSON_JSON_MAPPER.toString(files);
        return Constants.GSON_JSON_MAPPER.fromString(serializedFiles, fileListType);
    }

    private RequestBody createXmlRequestBody(Map<String, Object> payload, List<Map<String, Object>> headers) {
        Object payloadObj = payload.get(Constants.VALUE);
        MediaType mediaType = determineMediaType(headers);

        if (payloadObj instanceof String) {
            return RequestBody.Companion.create((String) payloadObj, mediaType);
        } else if (payloadObj == null) {
            return RequestBody.Companion.create("", mediaType);
        } else {
            throw new IllegalArgumentException("Invalid Payload Type: Expected XML as a text string, but received " + payloadObj.getClass().getSimpleName() + ".\n\n" +
                    "What to do:\n" +
                    "1. Ensure your payload is a text string containing valid XML\n" +
                    "2. Example: \"<soap:Envelope>...</soap:Envelope>\"\n" +
                    "3. Do not send objects, arrays, or other data types\n" +
                    "4. Verify your XML is properly formatted before sending");
        }
    }

    private MediaType determineMediaType(List<Map<String, Object>> headers) {
        if (headers != null) {
            for (Map<String, Object> header : headers) {
                String key = (String) header.get("key");
                String value = (String) header.get(Constants.VALUE);
                if ("Content-Type".equalsIgnoreCase(key) && value.contains("text/xml")) {
                    return MediaType.parse("text/xml");
                }
            }
        }
        return Constants.XML_MIME_TYPE; // Default to application/xml
    }

    private boolean isUrlValid(String url) {
        if (url == null || url.isEmpty() || url.isBlank())
            return false;
        try {
            new URL(url);
            return true;
        } catch (Exception cause) {
            logger.debug("URL validation failed for: '{}'. Error: {}", url, cause.getMessage());
            return false;
        }
    }

    private boolean isMethodTypeValid(String methodType) {
        return Constants.HTTP_GET.equalsIgnoreCase(methodType) ||
                (Constants.HTTP_PUT.equalsIgnoreCase(methodType) ||
                        (Constants.HTTP_PATCH.equalsIgnoreCase(methodType) ||
                                (Constants.HTTP_POST.equalsIgnoreCase(methodType) ||
                                        (Constants.HTTP_DELETE.equalsIgnoreCase(methodType)))));
    }


}
