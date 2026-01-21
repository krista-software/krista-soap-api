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

package app.krista.extensions.development.api.soap.catalog;

import app.krista.extensions.development.api.soap.impl.Constants;
import app.krista.model.base.FreeForm;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.HashMap;
import java.util.Map;

public class Response {

    private static final Logger LOGGER = LoggerFactory.getLogger(Response.class);
    private static final String STATUS_AND_MESSAGE = "Status and Message";
    private static final String RESPONSE_INFO = "Response Info";

    // Private constructor to prevent instantiation
    private Response() {
    }

    public static FreeForm create(Map<String, Object> responseMap) {
        FreeForm responseFreeform = new FreeForm();
        if (responseMap == null || responseMap.isEmpty()) {
            responseFreeform.put(Constants.STATUS_CODE, Constants.TEXT, "No Data");
            responseFreeform.put(Constants.MESSAGE, Constants.TEXT, "ℹ Empty Response Received\n\n" +
                    "The service returned no content. This is normal for:\n" +
                    "• Successful DELETE operations\n" +
                    "• UPDATE operations that don't return data\n" +
                    "• Status check requests\n" +
                    "• Resources that don't exist\n\n" +
                    "If you expected data:\n" +
                    "1. Verify your request parameters are correct\n" +
                    "2. Check if the resource exists at the specified location\n" +
                    "3. Review service documentation for expected responses\n" +
                    "4. Ensure you have proper permissions to access the data");
        } else {
            responseMap.forEach((key, value) -> responseFreeform.put(key, Constants.TEXT, String.valueOf(value)));
        }
        return responseFreeform;
    }

    public static Map<String, Object> create(Exception cause) {
        Map<String, Object> responseDetails = new HashMap<>();
        FreeForm freeForm = new FreeForm();
        if (cause == null) {
            LOGGER.info("No exception details available for error response.");
            freeForm.put(STATUS_AND_MESSAGE, Constants.TEXT, "⚠ Unknown Error Occurred\n\n" +
                    "An error occurred but specific details are not available.\n\n" +
                    "What to do:\n" +
                    "1. Try your request again\n" +
                    "2. Check system logs for detailed error information\n" +
                    "3. Note the exact time this error occurred\n" +
                    "4. Contact your system administrator with:\n" +
                    "   • The time of the error\n" +
                    "   • What you were trying to do\n" +
                    "   • Steps to reproduce the issue\n\n" +
                    "Your administrator can review system logs for more details.");
            responseDetails.put(RESPONSE_INFO, freeForm);
            return responseDetails;
        } else {
            LOGGER.info("Error occurred during SOAP operation: " + cause.getMessage(), cause);
            String userFriendlyMessage = createUserFriendlyErrorMessage(cause);
            freeForm.put(STATUS_AND_MESSAGE, Constants.TEXT, userFriendlyMessage);
            responseDetails.put(RESPONSE_INFO, freeForm);
            return responseDetails;
        }
    }

    private static String getStackTraceString(Exception cause) {
        StringWriter sw = new StringWriter();
        PrintWriter pw = new PrintWriter(sw);
        cause.printStackTrace(pw);
        return sw.toString();
    }

    private static String createUserFriendlyErrorMessage(Exception cause) {
        String errorType = "⚠ System Error";
        String description = "An unexpected error occurred while processing your request";
        String resolution = "Immediate actions:\n" +
                "1. Try your request again\n" +
                "2. Verify all input parameters are correct\n" +
                "3. Check system logs for detailed information\n\n" +
                "If the error persists:\n" +
                "• Note the exact error message and time\n" +
                "• Contact your system administrator with complete error details";

        String exceptionName = cause.getClass().getSimpleName();
        String originalMessage = cause.getMessage() != null ? cause.getMessage() : "No additional details available";

        // Categorize common exceptions
        if (cause instanceof java.net.ConnectException) {
            errorType = "⚠ Connection Failed";
            description = "Cannot establish connection to the SOAP service";
            resolution = "Immediate actions:\n" +
                    "1. Verify the service URL is correct\n" +
                    "2. Check if the service is running and accessible\n" +
                    "3. Test the URL in a web browser or with curl\n" +
                    "4. Verify your network connection is working\n" +
                    "5. Check firewall settings aren't blocking the connection\n\n" +
                    "If the problem persists:\n" +
                    "• Contact your network administrator\n" +
                    "• Verify the service is operational with the provider";
        } else if (cause instanceof java.net.SocketTimeoutException) {
            errorType = "⏱ Request Timeout";
            description = "The service did not respond within the expected time";
            resolution = "Immediate actions:\n" +
                    "1. Wait a moment and try your request again\n" +
                    "2. The service may be experiencing high load\n" +
                    "3. Check if the service is operational\n" +
                    "4. Consider simplifying your request if it's complex\n\n" +
                    "If timeouts continue:\n" +
                    "• Contact your system administrator to review timeout settings\n" +
                    "• Check service performance and health\n" +
                    "• Verify network connectivity is stable";
        } else if (cause instanceof java.io.IOException) {
            errorType = "🌐 Network Error";
            description = "Network communication was interrupted";
            resolution = "Immediate actions:\n" +
                    "1. Check your internet/network connection\n" +
                    "2. Verify the service URL is accessible\n" +
                    "3. Try accessing the service from a web browser\n" +
                    "4. Check for proxy or VPN issues\n" +
                    "5. Ensure no network interruptions occurred\n\n" +
                    "If the problem persists:\n" +
                    "• Contact your network administrator\n" +
                    "• Check service status with the provider\n" +
                    "• Review network logs for issues";
        } else if (cause instanceof IllegalArgumentException) {
            errorType = "❌ Invalid Input";
            description = "The provided input parameters are not valid";
            resolution = "Immediate actions:\n" +
                    "1. Review all input parameters for correctness\n" +
                    "2. Check the technical details below for specific issues\n" +
                    "3. Ensure all required fields are provided\n" +
                    "4. Verify data formats match requirements (URLs, dates, etc.)\n" +
                    "5. Remove any special characters that may cause issues\n\n" +
                    "Common issues:\n" +
                    "• Missing required parameters\n" +
                    "• Invalid URL format\n" +
                    "• Incorrect data types\n" +
                    "• Unsupported values";
        } else if (exceptionName.contains("XML") || exceptionName.contains("Parse")) {
            errorType = "📄 XML Processing Error";
            description = "Unable to process the XML response from the service";
            resolution = "Immediate actions:\n" +
                    "1. Check the technical details below for specific XML issues\n" +
                    "2. Verify the service is returning valid XML\n" +
                    "3. Review the raw response for formatting problems\n" +
                    "4. Check for special characters or encoding issues\n\n" +
                    "If the problem persists:\n" +
                    "• The service may be returning malformed XML\n" +
                    "• Contact the service provider with the error details\n" +
                    "• Verify the service endpoint is correct";
        }

        return String.format("%s%n%n" +
                        "What happened:%n%s%n%n" +
                        "How to resolve:%n%s%n%n" +
                        "Technical details:%n%s",
                errorType, description, resolution, originalMessage);
    }
}
