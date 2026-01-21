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


import app.krista.ksdk.files.FileHandle;
import app.krista.ksdk.files.FileRepository;
import org.jvnet.hk2.annotations.Service;

import javax.inject.Inject;
import java.io.*;
import java.util.Arrays;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/**
 * Client for managing file operations between Java File objects and Krista's media server.
 * <p>
 * This utility class handles the conversion and transfer of files between the local file system
 * and Krista's media server. It provides automatic handling of potentially unsafe file formats
 * by compressing them into ZIP archives before upload.
 * </p>
 * <p>
 * <b>Key Features:</b>
 * <ul>
 *   <li>Upload Java File objects to Krista's media server</li>
 *   <li>Download Krista File objects to Java File objects</li>
 *   <li>Automatic ZIP compression for unsafe file formats</li>
 *   <li>Secure file handling with format validation</li>
 *   <li>Efficient streaming for large files</li>
 * </ul>
 * </p>
 * <p>
 * <b>Security:</b> For security reasons, certain file formats are automatically compressed
 * into ZIP archives before upload. This prevents execution of potentially malicious files
 * and ensures safe storage on the media server.
 * </p>
 * <p>
 * <b>Unsupported Formats:</b> The following file extensions are automatically zipped:
 * html, php5, pht, phtml, shtml, asa, cer, asax, swf, xap, jsp, exe, js
 * </p>
 *
 * @see FileRepository for the underlying Krista file storage
 * @since 2.0.2
 */
@Service
public class KristaMediaClient {

    /**
     * Temporary directory for creating ZIP files.
     * Files with unsupported formats are compressed here before upload.
     */
    public static final String ZIP_DIR = "/tmp/";

    @Inject
    private FileRepository fileRepository;

    /**
     * List of file extensions that are considered unsafe and must be zipped before upload.
     * These formats are blocked to prevent execution of potentially malicious code.
     */
    private final List<String> unSupportedFileFormats = Arrays.asList("html", "php5", "pht", "phtml", "shtml", "asa", "cer", "asax", "swf", "xap", "jsp", "exe", "js");

    /**
     * Uploads a Java File to Krista's media server.
     * <p>
     * This method converts a standard Java File object into a Krista File object stored
     * on the media server. If the file has an unsafe format (e.g., .exe, .js, .html),
     * it is automatically compressed into a ZIP archive before upload for security.
     * </p>
     * <p>
     * <b>Automatic ZIP Compression:</b> Files with potentially dangerous extensions are
     * automatically zipped to prevent execution. The ZIP file is created in the temporary
     * directory and uploaded instead of the original file.
     * </p>
     * <p>
     * <b>Usage Example:</b>
     * <pre>
     * File localFile = new File("/path/to/document.pdf");
     * app.krista.model.base.File kristaFile = kristaMediaClient.toKristaFile(localFile);
     * // kristaFile can now be used in Krista workflows
     * </pre>
     * </p>
     *
     * @param file the Java File object to upload (must exist and be readable)
     * @return a Krista File object representing the uploaded file on the media server
     * @throws IOException if the file cannot be read, compressed, or uploaded
     * @throws IllegalArgumentException if the file name is invalid or missing an extension
     */
    public app.krista.model.base.File toKristaFile(File file) throws IOException {
        if (isUnsupportedFileFormat(file.getName())) {
            String zipFilePath = ZIP_DIR + file.getName().substring(0, file.getName().lastIndexOf(".")) + ".zip";
            compressFile(zipFilePath, file.getAbsolutePath());
            file = new File(zipFilePath);
        }
        try (final FileHandle fileHandle = fileRepository.createNewFileByName(file.getName())) {
            fileHandle.setContent(new FileInputStream(file));
            return fileHandle.getFile();
        }
    }

    /**
     * Downloads a Krista File from the media server to a Java File object.
     * <p>
     * This method retrieves a file stored on Krista's media server and converts it
     * into a standard Java File object that can be used for local processing, reading,
     * or further operations.
     * </p>
     * <p>
     * <b>File Location:</b> The downloaded file is created in the current working directory
     * with the same name as the original file on the media server.
     * </p>
     * <p>
     * <b>Usage Example:</b>
     * <pre>
     * app.krista.model.base.File kristaFile = // ... obtained from workflow
     * File localFile = kristaMediaClient.toJavaFile(kristaFile);
     * // localFile can now be read, processed, or moved
     * </pre>
     * </p>
     *
     * @param file the Krista File object to download from the media server
     * @return a Java File object containing the downloaded file content
     * @throws IOException if the file cannot be retrieved from the media server or written to disk
     */
    public File toJavaFile(app.krista.model.base.File file) throws IOException {
        try (FileHandle fileHandle = fileRepository.getFile(file)) {
            InputStream content = fileHandle.getContent();
            final File input = new File(file.getFileName());
            return convertInputStreamToFile(content, input);
        }
    }

    /**
     * Checks if a file format is considered unsafe and requires ZIP compression.
     * <p>
     * This method extracts the file extension and checks it against the list of
     * unsupported formats. Files with unsafe extensions must be zipped before upload
     * to prevent potential security issues.
     * </p>
     *
     * @param fileName the name of the file to check (must include an extension)
     * @return true if the file format is unsafe and requires zipping, false otherwise
     */
    private boolean isUnsupportedFileFormat(String fileName) {
        String fileExtension = getFileExtension(fileName);
        return unSupportedFileFormats.contains(fileExtension);
    }

    /**
     * Converts an InputStream to a File by writing the stream content to disk.
     * <p>
     * This method efficiently streams data from the input stream to the output file
     * using a 4KB buffer. This approach minimizes memory usage and works well with
     * large files.
     * </p>
     * <p>
     * <b>Performance:</b> The 4KB buffer size provides a good balance between memory
     * usage and I/O performance for most file sizes.
     * </p>
     *
     * @param inputStream the input stream containing the file data
     * @param input the target file where the stream content will be written
     * @return the file with the written content (same as the input parameter)
     * @throws IOException if reading from the stream or writing to the file fails
     */
    private File convertInputStreamToFile(InputStream inputStream, File input) throws IOException {
        try (OutputStream outputStream = new BufferedOutputStream(new FileOutputStream(input))) {
            byte[] buffer = new byte[4096]; // Increasing buffer size for better performance with larger files
            int bytesRead;
            while ((bytesRead = inputStream.read(buffer)) != -1) {
                outputStream.write(buffer, 0, bytesRead);
            }
        }
        return input;
    }


    /**
     * Extracts the file extension from a file name.
     * <p>
     * This method returns the portion of the file name after the last dot (.).
     * The extension is used to determine if the file format is safe for upload.
     * </p>
     * <p>
     * <b>Validation:</b> If the file name does not contain a dot, an exception is thrown
     * with detailed guidance on how to fix the issue.
     * </p>
     *
     * @param fileName the name of the file (e.g., "document.pdf")
     * @return the file extension without the dot (e.g., "pdf")
     * @throws IllegalArgumentException if the file name does not contain an extension,
     *         with a detailed error message explaining how to resolve the issue
     */
    private String getFileExtension(String fileName) {
        if (fileName.contains(".")) {
            return fileName.substring((fileName.lastIndexOf(".") + 1));
        }
        throw new IllegalArgumentException("Invalid File Name: Cannot determine file type - no file extension found.\n\n" +
                "File name: " + fileName + "\n\n" +
                "What to do:\n" +
                "1. Ensure the file name includes a file extension (e.g., .txt, .xml, .pdf)\n" +
                "2. Check if the file name is complete and properly formatted\n" +
                "3. Verify the file was downloaded correctly\n" +
                "4. Contact the service provider if files consistently lack extensions\n\n" +
                "Valid examples:\n" +
                "• document.pdf\n" +
                "• data.xml\n" +
                "• report.txt");
    }

    /**
     * Compresses a file into a ZIP archive.
     * <p>
     * This method creates a ZIP file containing a single file. It is used to compress
     * files with unsafe formats before uploading them to Krista's media server.
     * </p>
     * <p>
     * <b>Usage:</b> This method is called automatically by {@link #toKristaFile(File)}
     * when a file with an unsafe extension is detected. The ZIP file is created in the
     * temporary directory specified by {@link #ZIP_DIR}.
     * </p>
     * <p>
     * <b>Note:</b> Despite the parameter name "dirPathToZip", this method compresses
     * a single file, not a directory.
     * </p>
     *
     * @param zipFilePath the path where the ZIP file will be created (e.g., "/tmp/document.zip")
     * @param dirPathToZip the path of the file to be compressed (not a directory despite the name)
     * @throws IOException if the file cannot be read or the ZIP file cannot be created
     */
    public static void compressFile(String zipFilePath, String dirPathToZip) throws IOException {
        try (ZipOutputStream zipOut = new ZipOutputStream(new FileOutputStream(zipFilePath))) {
            File fileToZip = new File(dirPathToZip);
            FileInputStream fis = new FileInputStream(fileToZip);
            ZipEntry zipEntry = new ZipEntry(fileToZip.getName());
            zipOut.putNextEntry(zipEntry);

            byte[] bytes = new byte[1024];
            int length;
            while ((length = fis.read(bytes)) >= 0) {
                zipOut.write(bytes, 0, length);
            }
            zipOut.closeEntry();
        }
    }

}
