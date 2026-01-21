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

import app.krista.extension.executor.Invoker;
import app.krista.extensions.development.api.soap.SoapApiAttributes;
import app.krista.extensions.development.api.soap.auth.AttributeStore;
import app.krista.extensions.development.api.soap.util.KristaMediaClient;
import app.krista.model.base.FreeForm;
import okhttp3.*;
import okio.BufferedSink;
import okio.Okio;
import org.jetbrains.annotations.NotNull;
import org.w3c.dom.*;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;

import javax.inject.Inject;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import java.io.*;
import java.net.ConnectException;
import java.net.SocketTimeoutException;
import java.util.*;
import javax.ws.rs.core.MediaType;

/**
 * Core HTTP execution engine for the SOAP API Extension.
 * <p>
 * This class is responsible for executing HTTP requests, processing responses, and handling
 * errors. It serves as the central execution layer that coordinates between the action classes
 * and the actual HTTP communication.
 * </p>
 * <p>
 * <b>Key Responsibilities:</b>
 * <ul>
 *   <li>Building and executing HTTP requests using OkHttp</li>
 *   <li>Parsing XML responses into structured data (List of Maps)</li>
 *   <li>Handling file downloads and uploads</li>
 *   <li>Managing authentication headers</li>
 *   <li>Providing detailed error messages with actionable resolutions</li>
 *   <li>Implementing XXE (XML External Entity) attack prevention</li>
 * </ul>
 * </p>
 * <p>
 * <b>Security Features:</b>
 * <ul>
 *   <li><b>XXE Prevention:</b> XML parsing is configured to disable external entities,
 *       preventing XML External Entity attacks</li>
 *   <li><b>Secure Authentication:</b> Credentials are retrieved from encrypted storage</li>
 *   <li><b>Input Validation:</b> URLs and parameters are validated before use</li>
 * </ul>
 * </p>
 * <p>
 * <b>Response Format:</b> All methods return a Map with two keys:
 * <ul>
 *   <li><b>"Response":</b> The parsed response data as a List of LinkedHashMaps</li>
 *   <li><b>"Response Info":</b> Status information including HTTP code and message</li>
 * </ul>
 * </p>
 * <p>
 * <b>Error Handling:</b> Errors are caught and converted into user-friendly messages
 * with specific guidance on how to resolve the issue. Common errors include:
 * <ul>
 *   <li>Connection timeouts</li>
 *   <li>Invalid URLs</li>
 *   <li>Authentication failures</li>
 *   <li>XML parsing errors</li>
 *   <li>Network connectivity issues</li>
 * </ul>
 * </p>
 *
 * @see HTTPRequest for HTTP request building
 * @see app.krista.extensions.development.api.soap.actions for action classes that use this engine
 * @since 2.0.2
 */
public class ActionableImpl {
    /**
     * Key for the response data in the returned map.
     * Contains the parsed XML response as a List of LinkedHashMaps.
     */
    public static final String RESPONSE = "Response";

    /**
     * Key for the response information in the returned map.
     * Contains status code, message, and other metadata.
     */
    public static final String RESPONSE_INFO = "Response Info";

    private static final String STATUS_AND_MESSAGE = "Status and Message";
    private static final String RESPONSE_FILE = "Response File";

    private final SoapApiAttributes soapApiAttributes;
    private final Invoker invoker;
    private final AttributeStore attributeStore;
    private final KristaMediaClient kristaMediaClient;

    /**
     * Constructs a new ActionableImpl with the specified dependencies.
     * <p>
     * This constructor is called by the action classes to create an execution engine
     * configured with the appropriate authentication credentials.
     * </p>
     *
     * @param soapApiAttributes the authentication credentials (can be null for unauthenticated requests)
     * @param invoker the Krista platform invoker for executing operations
     * @param attributeStore the store containing authentication credentials
     * @param kristaMediaClient the client for handling file operations
     */
    @Inject
    public ActionableImpl(SoapApiAttributes soapApiAttributes, Invoker invoker, AttributeStore attributeStore, KristaMediaClient kristaMediaClient) {
        this.soapApiAttributes = soapApiAttributes;
        this.invoker = invoker;
        this.attributeStore = attributeStore;
        this.kristaMediaClient = kristaMediaClient;
    }

    /**
     * Returns the Krista platform invoker.
     *
     * @return the invoker instance
     */
    public Invoker getInvoker() {
        return invoker;
    }

    /**
     * Executes an HTTP request and returns the parsed response.
     * <p>
     * This is the main entry point for executing HTTP requests. It handles the complete
     * request lifecycle including building the request, executing it, parsing the response,
     * and handling errors.
     * </p>
     * <p>
     * <b>Request Flow:</b>
     * <ol>
     *   <li>Build HTTP request with URL, method, parameters, headers, and payload</li>
     *   <li>Execute the request using OkHttp</li>
     *   <li>Check response status and body</li>
     *   <li>Parse XML response into structured data</li>
     *   <li>Return formatted response with status information</li>
     * </ol>
     * </p>
     * <p>
     * <b>Special Cases:</b>
     * <ul>
     *   <li><b>204 No Content:</b> Returns success message with empty response</li>
     *   <li><b>Null Body:</b> Returns success message with empty response</li>
     *   <li><b>Errors:</b> Returns detailed error information with resolution steps</li>
     * </ul>
     * </p>
     *
     * @param url the target service URL (must start with http:// or https://)
     * @param methodType the HTTP method (GET, POST, PUT, PATCH, DELETE)
     * @param queryParameters a list of maps containing "key" and "value" entries for query parameters
     * @param headers a list of maps containing "key" and "value" entries for HTTP headers
     * @param payload a map containing the request body with "key" and either "value" or "file"
     * @return a map containing:
     *         <ul>
     *           <li><b>"Response":</b> parsed XML response as a List of LinkedHashMaps</li>
     *           <li><b>"Response Info":</b> status code, message, and metadata</li>
     *         </ul>
     */
    public Map<String, Object> executeApiRequest(String url, String methodType, List<Map<String, Object>> queryParameters,
                                                 List<Map<String, Object>> headers, Map<String, Object> payload) {
        try {
            Response response = getResponse(url, methodType, queryParameters, headers, payload);
            FreeForm freeForm = new FreeForm();

            ResponseBody body = response.body();
            if (body == null || response.code() == 204) {
                freeForm.put(STATUS_AND_MESSAGE, "Text", "✓ Success (" + response.code() + ") - Request completed successfully with no content returned.\n\n" +
                        "This is normal for operations like:\n" +
                        "• DELETE requests\n" +
                        "• UPDATE requests that don't return data\n" +
                        "• Successful operations with no response body\n\n" +
                        "No action needed - your request was processed successfully.");
                return createApiResponseDetails(new ArrayList<>(), freeForm);
            }

            freeForm.put(STATUS_AND_MESSAGE, "Text", response.code() + " " + response.message());
            ArrayList<LinkedHashMap<Object, Object>> responseBodyXmlToMap = (ArrayList<LinkedHashMap<Object, Object>>) convertXmlResponseToMappedList(body);
            return createApiResponseDetails(responseBodyXmlToMap, freeForm);
        } catch (IOException | ParserConfigurationException | SAXException cause) {
            return createApiErrorResponse(url, cause);
        }
    }

    /**
     * Runtime exception thrown when XML parsing fails.
     * <p>
     * This exception wraps the underlying parsing exception and provides context
     * about the XML parsing failure. It is used internally to propagate parsing
     * errors up the call stack.
     * </p>
     */
    public static class XmlParsingRuntimeException extends RuntimeException {
        /**
         * Constructs a new XmlParsingRuntimeException with the specified message and cause.
         *
         * @param message the detail message explaining the parsing failure
         * @param cause the underlying exception that caused the parsing failure
         */
        public XmlParsingRuntimeException(String message, Throwable cause) {
            super(message, cause);
        }
    }

    /**
     * Converts an XML response body into a structured list of maps.
     * <p>
     * This method parses XML responses from SOAP services and converts them into a
     * Java data structure (List of LinkedHashMaps) that can be easily processed by
     * Krista workflows. Each top-level XML element becomes a map in the list.
     * </p>
     * <p>
     * <b>Security - XXE Prevention:</b> This method implements comprehensive protection
     * against XML External Entity (XXE) attacks by:
     * <ul>
     *   <li>Disabling DOCTYPE declarations</li>
     *   <li>Disabling external general entities</li>
     *   <li>Disabling external parameter entities</li>
     *   <li>Disabling external DTD loading</li>
     *   <li>Disabling XInclude processing</li>
     *   <li>Disabling entity reference expansion</li>
     * </ul>
     * These security measures prevent malicious XML from accessing local files or
     * making external network requests.
     * </p>
     * <p>
     * <b>XML Structure Handling:</b>
     * <ul>
     *   <li>Element names become map keys</li>
     *   <li>Element text content becomes map values</li>
     *   <li>XML attributes are included as key-value pairs</li>
     *   <li>Nested elements are represented as nested maps or lists</li>
     *   <li>Multiple elements with the same name become a list</li>
     * </ul>
     * </p>
     * <p>
     * <b>Error Handling:</b> If XML parsing fails, a detailed error response is returned
     * with the original XML content for troubleshooting.
     * </p>
     *
     * @param body the HTTP response body containing XML data
     * @return a list of LinkedHashMaps representing the parsed XML structure, where each
     *         map corresponds to a top-level XML element
     * @throws ParserConfigurationException if the XML parser cannot be configured
     * @throws IOException if reading the response body fails
     * @throws SAXException if XML parsing fails
     */
    public List<LinkedHashMap<Object, Object>> convertXmlResponseToMappedList(ResponseBody body)
            throws ParserConfigurationException, IOException, SAXException {
        String xmlResponse = body.string();
        ArrayList<LinkedHashMap<Object, Object>> responseBodyXmlToMap = new ArrayList<>();

        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        // Disable DTDs to prevent XXE
        factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
        factory.setFeature("http://xml.org/sax/features/external-general-entities", false);
        factory.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
        factory.setFeature("http://apache.org/xml/features/nonvalidating/load-external-dtd", false);
        factory.setXIncludeAware(false);
        factory.setExpandEntityReferences(false);

        try (StringReader reader = new StringReader(xmlResponse)) {
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document document = builder.parse(new InputSource(reader));
            document.getDocumentElement().normalize();

            NodeList childNodes = document.getDocumentElement().getChildNodes();
            for (int i = 0; i < childNodes.getLength(); i++) {
                Node node = childNodes.item(i);
                if (node.getNodeType() == Node.ELEMENT_NODE) {
                    LinkedHashMap<Object, Object> map = processNode(node);
                    responseBodyXmlToMap.add(map);
                }
            }
        } catch (ParserConfigurationException | SAXException | IOException cause) {
            return createErrorResponse("XML Parsing Failed: Unable to process the XML response from the service.\n\n" +
                    "Possible causes:\n" +
                    "• Service returned malformed XML\n" +
                    "• Response contains invalid characters\n" +
                    "• XML structure doesn't match expected format\n\n" +
                    "What to do:\n" +
                    "1. Check the raw response below for formatting issues\n" +
                    "2. Verify the service is returning valid XML\n" +
                    "3. Contact the service provider if XML is consistently malformed\n" +
                    "4. Check for special characters or encoding issues\n\n" +
                    "Technical details: " + cause.getMessage(), xmlResponse);
        }

        return responseBodyXmlToMap;
    }

    /**
     * Creates an error response with a user-friendly message and the raw response body.
     * <p>
     * This method is used when XML parsing or other processing fails. It creates a
     * structured error response that includes both the error message and the original
     * response body for troubleshooting.
     * </p>
     *
     * @param errorMessage a detailed, user-friendly error message with resolution steps
     * @param responseBody the raw response body (can be null)
     * @return a list containing a single map with "error" and optionally "body" keys
     */
    private List<LinkedHashMap<Object, Object>> createErrorResponse(String errorMessage, String responseBody) {
        LinkedHashMap<Object, Object> errorMap = new LinkedHashMap<>();
        errorMap.put("error", errorMessage);
        if (responseBody != null) {
            errorMap.put("body", responseBody);
        }

        List<LinkedHashMap<Object, Object>> errorResponse = new ArrayList<>();
        errorResponse.add(errorMap);
        return errorResponse;
    }

    /**
     * Processes an XML node and converts it into a LinkedHashMap.
     * <p>
     * This method handles both attributes and child nodes of the XML element,
     * creating a map representation of the XML structure.
     * </p>
     *
     * @param node the XML node to process
     * @return a LinkedHashMap containing the node's attributes and child elements
     */
    private LinkedHashMap<Object, Object> processNode(Node node) {
        LinkedHashMap<Object, Object> map = new LinkedHashMap<>();
        processAttributes(node, map);
        processChildNodes(node, map);
        return map;
    }

    /**
     * Processes XML attributes and adds them to the map.
     * <p>
     * This method extracts all attributes from an XML element and adds them as
     * key-value pairs to the provided map. Attribute names become keys and
     * attribute values become values.
     * </p>
     *
     * @param node the XML node whose attributes should be processed
     * @param map the map to which attributes will be added
     */
    private void processAttributes(Node node, LinkedHashMap<Object, Object> map) {
        NamedNodeMap attrMap = node.getAttributes();
        if (attrMap != null) {
            for (int i = 0; i < attrMap.getLength(); i++) {
                Node attr = attrMap.item(i);
                map.put(attr.getNodeName(), attr.getNodeValue());
            }
        }
    }

    private void processChildNodes(Node node, LinkedHashMap<Object, Object> map) {
        NodeList nodeList = node.getChildNodes();
        for (int i = 0; i < nodeList.getLength(); i++) {
            Node currentNode = nodeList.item(i);
            if (currentNode.getNodeType() == Node.ELEMENT_NODE) {
                processElementNode(currentNode, map);
            } else if (currentNode.getNodeType() == Node.TEXT_NODE && !currentNode.getNodeValue().trim().isEmpty()) {
                map.put("text", currentNode.getNodeValue());
            }
        }
    }

    @SuppressWarnings("unchecked")
    private void processElementNode(Node currentNode, LinkedHashMap<Object, Object> map) {
        LinkedHashMap<Object, Object> childMap = processNode(currentNode);
        Object existingValue = map.get(currentNode.getNodeName());

        if (existingValue == null) {
            map.put(currentNode.getNodeName(), childMap);
        } else {
            if (existingValue instanceof List) {
                // Already a list, add to it
                ((List<Object>) existingValue).add(childMap);
            } else {
                // Convert to list and add new child
                List<Object> newList = new ArrayList<>();
                newList.add(existingValue);
                newList.add(childMap);
                map.put(currentNode.getNodeName(), newList);
            }
        }
    }


    private Map<String, Object> createApiResponseDetails(ArrayList<LinkedHashMap<Object, Object>> responseBodyJsonToMap, FreeForm freeForm) {
        Map<String, Object> responseDetails = new HashMap<>();
        responseDetails.put(RESPONSE, responseBodyJsonToMap);
        responseDetails.put(RESPONSE_INFO, freeForm);
        return responseDetails;
    }

    private Map<String, Object> createApiErrorResponse(String url, Exception cause) {
        String errorMessage;
        String errorType;
        String resolution;

        if (cause instanceof ConnectException) {
            errorMessage = "Cannot reach the SOAP service";
            errorType = "⚠ Connection Failed";
            resolution = "Immediate actions:\n" +
                    "1. Verify the service URL is correct: " + url + "\n" +
                    "2. Check if the service is running and accessible\n" +
                    "3. Test the URL in a web browser or with curl\n" +
                    "4. Verify your network connection is working\n" +
                    "5. Check firewall settings aren't blocking the connection\n" +
                    "6. Confirm the service port is open and accessible\n\n" +
                    "If the problem persists, contact your network administrator or service provider.";
        } else if (cause instanceof SocketTimeoutException) {
            errorMessage = "Service is not responding within the expected time";
            errorType = "⏱ Request Timeout";
            resolution = "Immediate actions:\n" +
                    "1. Wait a moment and try your request again\n" +
                    "2. The service may be experiencing high load or slow response times\n" +
                    "3. Check if the service is operational\n" +
                    "4. Consider simplifying your request if it's complex\n" +
                    "5. Verify network connectivity is stable\n\n" +
                    "If timeouts continue, contact your system administrator to:\n" +
                    "• Check service performance\n" +
                    "• Review timeout settings\n" +
                    "• Investigate service health";
        } else if (cause instanceof IOException) {
            String message = cause.getMessage();
            if (message != null && !message.isBlank()) {
                errorMessage = "Network communication interrupted: " + message;
            } else {
                errorMessage = "Network communication was interrupted unexpectedly";
            }
            errorType = "🌐 Network Error";
            resolution = "Immediate actions:\n" +
                    "1. Check your internet/network connection\n" +
                    "2. Verify the service URL is accessible: " + url + "\n" +
                    "3. Try accessing the service from a web browser\n" +
                    "4. Check for proxy or VPN issues\n" +
                    "5. Verify DNS resolution is working\n" +
                    "6. Ensure no network interruptions occurred\n\n" +
                    "If the problem persists:\n" +
                    "• Contact your network administrator\n" +
                    "• Check service status with the provider\n" +
                    "• Review network logs for issues";
        } else {
            errorMessage = "An unexpected error occurred while processing your request";
            errorType = "⚠ System Error";
            resolution = "Immediate actions:\n" +
                    "1. Try your request again\n" +
                    "2. Verify all input parameters are correct\n" +
                    "3. Check system logs for detailed error information\n" +
                    "4. Ensure the service is functioning normally\n\n" +
                    "If the error continues:\n" +
                    "• Note the exact error message and time\n" +
                    "• Contact your system administrator with:\n" +
                    "  - Complete error details\n" +
                    "  - Steps to reproduce the issue\n" +
                    "  - Service URL (without sensitive data)\n" +
                    "  - Request parameters used";
        }

        String formattedErrorMessage = String.format("%s%n%n" +
                        "What happened:%n%s%n%n" +
                        "How to resolve:%n%s%n%n" +
                        "Service URL: %s",
                errorType, errorMessage, resolution, url);

        FreeForm freeForm = new FreeForm();
        freeForm.put(STATUS_AND_MESSAGE, "Text", formattedErrorMessage);
        return Map.of(RESPONSE_INFO, freeForm);
    }

    /**
     * Executes an HTTP request and returns the raw response.
     * <p>
     * This method builds an HTTP request using the provided parameters and executes it
     * using OkHttp. It handles all HTTP methods (GET, POST, PUT, PATCH, DELETE) and
     * automatically adds authentication headers if configured.
     * </p>
     * <p>
     * <b>Request Building:</b> The request is built by {@link HTTPRequest} which:
     * <ul>
     *   <li>Validates the URL and HTTP method</li>
     *   <li>Adds query parameters to the URL</li>
     *   <li>Adds custom headers</li>
     *   <li>Adds authentication headers (if configured)</li>
     *   <li>Creates the request body (for POST, PUT, PATCH)</li>
     * </ul>
     * </p>
     * <p>
     * <b>HTTP Client:</b> Uses OkHttp with default configuration. The client handles:
     * <ul>
     *   <li>Connection pooling</li>
     *   <li>Automatic retries for certain failures</li>
     *   <li>HTTPS/TLS support</li>
     *   <li>Timeout management</li>
     * </ul>
     * </p>
     *
     * @param url the target service URL (must start with http:// or https://)
     * @param methodType the HTTP method (GET, POST, PUT, PATCH, DELETE)
     * @param queryParameters a list of maps containing "key" and "value" entries for query parameters
     * @param headers a list of maps containing "key" and "value" entries for HTTP headers
     * @param payload a map containing the request body with "key" and either "value" or "file"
     * @return the HTTP response from the service
     * @throws IOException if the request fails due to network issues, timeouts, or other I/O errors
     */
    @NotNull
    public Response getResponse(String url, String methodType, List<Map<String, Object>> queryParameters,
                                List<Map<String, Object>> headers, Map<String, Object> payload) throws IOException {
        OkHttpClient client = new OkHttpClient().newBuilder().build();
        Request request = HTTPRequest.getInstance(attributeStore, kristaMediaClient)
                .create(url, methodType, headers, queryParameters, payload);
        return client.newCall(request).execute();
    }

    /**
     * Tests the connection to the configured service URL.
     * <p>
     * This method is used by the authentication configuration UI to verify that the
     * provided credentials and service URL are valid. It executes a simple GET request
     * to the configured API URL.
     * </p>
     * <p>
     * <b>Usage:</b> Called by {@link app.krista.extensions.development.api.soap.auth.AuthHelper}
     * when users save authentication credentials in the UI. If the test fails, the previous
     * credentials are restored.
     * </p>
     * <p>
     * <b>Note:</b> This method requires that {@code soapApiAttributes} is not null and
     * contains a valid API URL.
     * </p>
     *
     * @return the HTTP response from the test connection request
     * @throws IOException if the connection test fails
     */
    public Response testConnection() throws IOException {
        return getResponse(soapApiAttributes.getApiUrl(), Constants.HTTP_GET, null, null, null);
    }

    public Map<String, Object> fetchApiResponseFile(String url, String methodType, List<Map<String, Object>> queryParameters, List<Map<String, Object>> headers, Map<String, Object> payload) {
        try {
            Response response = getResponse(url, methodType, queryParameters, headers, payload);
            FreeForm freeForm = new FreeForm();
            freeForm.put(STATUS_AND_MESSAGE, "Text", response.code() + " " + response.message());
            Map<String, Object> responseDetails = new HashMap<>();
            responseDetails.put(RESPONSE_FILE, kristaMediaClient.toKristaFile(convertResponseToFile(response)));
            responseDetails.put(RESPONSE_INFO, freeForm);
            return responseDetails;

        } catch (IOException cause) {
            return createApiErrorResponse(url, cause);
        }
    }

    private File convertResponseToFile(Response response) throws IOException {
        if (response == null) {
            throw new IllegalArgumentException("Invalid Response: Cannot process a null response.\n\n" +
                    "This is an internal error. Please contact your system administrator.");
        }

        ResponseBody responseBody = response.body();
        if (responseBody == null) {
            throw new IOException("Empty Response Body: The service returned a response with no content.\n\n" +
                    "What to do:\n" +
                    "1. Verify the service endpoint is correct\n" +
                    "2. Check if the requested resource exists\n" +
                    "3. Review service documentation for expected responses\n" +
                    "4. Contact the service provider if this persists");
        }

        String contentType = response.header("Content-Type");
        String fileExtension = getFileExtension(contentType);
        File tempFile = new File("api_response" + fileExtension);

        try (BufferedSink sink = Okio.buffer(Okio.sink(tempFile))) {
            sink.writeAll(responseBody.source());
        } catch (IOException cause) {
            throw new IOException("File Write Error: Unable to save the response to a file.\n\n" +
                    "Possible causes:\n" +
                    "• Insufficient disk space\n" +
                    "• File permissions issue\n" +
                    "• Disk write error\n\n" +
                    "What to do:\n" +
                    "1. Check available disk space\n" +
                    "2. Verify write permissions for temporary directory\n" +
                    "3. Try the operation again\n" +
                    "4. Contact your system administrator if the issue persists\n\n" +
                    "Technical details: " + cause.getMessage(), cause);
        }
        return tempFile;
    }

    private String getFileExtension(String contentType) {
        if (contentType != null) {
            String baseContentType = contentType.split(";")[0];
            switch (baseContentType) {
                case MediaType.APPLICATION_JSON:
                    return ".json";
                case MediaType.APPLICATION_XML:
                case MediaType.TEXT_XML:
                    return ".xml";
                case MediaType.TEXT_HTML:
                    return ".html";
                case MediaType.TEXT_PLAIN:
                    return ".txt";
                case MediaType.APPLICATION_OCTET_STREAM:
                    return ".bin";
                case "application/pdf":
                    return ".pdf";
                case "image/jpeg":
                    return ".jpeg";
                case "image/png":
                    return ".png";
                default:
                    return ".bin";
            }
        }
        return ".bin"; // Default when contentType is null
    }

}
