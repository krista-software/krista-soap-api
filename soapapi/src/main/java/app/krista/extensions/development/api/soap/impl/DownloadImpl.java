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

import app.krista.extensions.development.api.soap.util.KristaMediaClient;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class DownloadImpl {

    private  final KristaMediaClient kristaMediaClient;

    private final Logger logger = LoggerFactory.getLogger(DownloadImpl.class);

    public DownloadImpl(KristaMediaClient kristaMediaClient) {
        this.kristaMediaClient = kristaMediaClient;
    }

    public app.krista.model.base.File downloadFile(String downloadUrl) {
        try {
            Response fileResponse = fetchFileResponse(downloadUrl);

            if (Objects.requireNonNull(fileResponse).body() == null || !fileResponse.isSuccessful()) {
                logger.error("File Download Failed: Unable to retrieve the file from the provided URL.\n\n" +
                        "HTTP Status: {}\n" +
                        "What to do:\n" +
                        "1. Verify the download URL is correct and accessible\n" +
                        "2. Check if the file exists at the specified location\n" +
                        "3. Ensure you have proper permissions to access the file\n" +
                        "4. Try accessing the URL directly in a web browser\n" +
                        "5. Contact the service provider if the URL should be valid",
                        fileResponse.code());
                return null;
            }
            String fileName = extractFileName(fileResponse);
            if (fileName.isEmpty()) {
                logger.error("File Name Detection Failed: Cannot determine the file name from the response.\n\n" +
                        "What to do:\n" +
                        "1. Verify the download URL is correct\n" +
                        "2. Check if the server is providing proper file information\n" +
                        "3. Ensure the Content-Disposition or Content-Type headers are present\n" +
                        "4. Contact the service provider if this issue persists\n\n" +
                        "The file will be saved with a default name if you proceed.");
                return null;
            }
            try (InputStream inputStream = fileResponse.body().byteStream()) {
                java.io.File localFile = saveFileToLocal(inputStream, fileName);
                return kristaMediaClient.toKristaFile(localFile);}
        } catch (IOException cause) {
            logger.debug(cause.getMessage());
            return null;
        }
    }

    public Response executeRequest(Request request) throws IOException {
        OkHttpClient client = new OkHttpClient();
        Response fileResponse = client.newCall(request).execute();
        if (!fileResponse.isSuccessful()) {
            logger.error("File Download Failed: The server returned an error response.\n\n" +
                    "HTTP Status Code: {}\n" +
                    "What to do:\n" +
                    "• 400-499: Client error - Check your request parameters and permissions\n" +
                    "• 500-599: Server error - The service is experiencing issues\n\n" +
                    "Immediate actions:\n" +
                    "1. Verify the download URL is correct\n" +
                    "2. Check if you have permission to access the file\n" +
                    "3. Ensure the file exists at the specified location\n" +
                    "4. Try again in a few moments if it's a server error\n" +
                    "5. Contact the service provider if the issue persists",
                    fileResponse.code());
        }
        return fileResponse;
    }

    private Response fetchFileResponse(String downloadUrl) throws IOException {
        try {
            Request request = buildRequest(downloadUrl);
            return executeRequest(request);
        } catch (IllegalArgumentException cause) {
            String errorMessage = String.format("Invalid Download URL: The provided URL is not valid.\n\n" +
                    "URL: %s\n\n" +
                    "What to do:\n" +
                    "1. Verify the URL format is correct (should start with http:// or https://)\n" +
                    "2. Check for typos or missing parts in the URL\n" +
                    "3. Ensure the URL is properly encoded\n" +
                    "4. Remove any extra spaces or special characters\n" +
                    "5. Test the URL in a web browser to verify it works\n\n" +
                    "Technical details: %s", downloadUrl, cause.getMessage());
            throw new IllegalArgumentException(errorMessage, cause);
        } catch (Exception cause) {
            String errorMessage = String.format("File Fetch Error: Unable to retrieve the file from the specified URL.\n\n" +
                    "URL: %s\n\n" +
                    "What to do:\n" +
                    "1. Verify the download URL is correct and accessible\n" +
                    "2. Check your network connection\n" +
                    "3. Ensure the file exists at the specified location\n" +
                    "4. Verify you have permission to access the file\n" +
                    "5. Try accessing the URL directly in a web browser\n" +
                    "6. Check if the service requires authentication\n\n" +
                    "If the problem persists:\n" +
                    "• Contact the service provider\n" +
                    "• Verify the service is operational\n" +
                    "• Check firewall or proxy settings\n\n" +
                    "Technical details: %s", downloadUrl, cause.getMessage());
            throw new IOException(errorMessage, cause);
        }
    }

    private String extractFileName(Response fileResponse) {
        String fileNameFromContentDisposition = getFileNameFromContentDisposition(fileResponse);
        if (!fileNameFromContentDisposition.isEmpty()) {
            return fileNameFromContentDisposition;
        }

        String fileNameFromContentType = getFileNameFromContentType(fileResponse);
        if (!fileNameFromContentType.isEmpty()) {
            return fileNameFromContentType;
        }

        return "unknown_file";
    }

    public java.io.File saveFileToLocal(InputStream inputStream, String fileName) throws IOException {
        return saveToLocalTempDir(inputStream, fileName);
    }

    private String getFileNameFromContentDisposition(Response fileResponse) {
        String contentDisposition = fileResponse.header("Content-Disposition");
        if (contentDisposition != null) {
            Pattern pattern = Pattern.compile("filename=\"(.*)\"");
            Matcher matcher = pattern.matcher(contentDisposition);
            if (matcher.find()) {
                return matcher.group(1);
            }
        }
        return "";
    }

    private String getFileNameFromContentType(Response fileResponse) {
        String contentType = fileResponse.header("Content-Type");
        if (contentType != null) {
            String baseContentType = contentType.split(";")[0];
            switch (baseContentType) {
                case "text/plain":
                    return "file.txt";
                case "audio/mpeg":
                    return "file.mp3";
                case "video/mp4":
                    return "file.mp4";
                case "application/octet-stream":
                    return "file.bin";
                default:
                    String fileType = baseContentType.substring(baseContentType.indexOf('/') + 1);
                    return "file." + fileType;
            }
        }
        return "";
    }

    private java.io.File saveToLocalTempDir(InputStream inputStream, String filePath) throws IOException {
        java.io.File localFile = new java.io.File(filePath);
        Files.copy(inputStream, localFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
        return localFile;
    }


    private Request buildRequest(String downloadUrl) {
        return new Request.Builder()
                .url(downloadUrl)
                .build();
    }
}
