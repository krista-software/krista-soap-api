# Get Post Request Response As File

## Overview

This request sends data to the SOAP server using POST operation and returns the response as a downloadable file, useful for generating reports, documents, or binary content.

## Request Details

- **Area**: Write
- **Type**: CHANGE_SYSTEM
- **Retry Support**: ✅ Yes (Automatic retry on transient failures)

## Input Parameters

| Parameter Name | Type | Required | Description | Example |
|----------------|------|----------|-------------|---------|
| URL | Text | Yes | The SOAP endpoint URL to send data to | "https://api.example.com/soap/reports" |
| Payload | Key-Value-File | No | The data payload to send with the request | {"key": "xml", "value": "<?xml version='1.0'?>..."} |

### Parameter Details

#### URL
- **Validation**: Must be a valid HTTP/HTTPS URL
- **Format**: Complete endpoint URL including protocol
- **Security**: HTTPS recommended for production use
- **File Generation**: Endpoint should return file content or binary data
- **Examples**:
  - `https://api.reports.com/soap/generate`
  - `https://webservices.example.com/soap/export`
  - `https://api.documents.com/soap/create-pdf`

#### Payload
- **Structure**: Object with key, value, and optional file properties
- **Key Options**: 
  - "xml" (default) - XML content type
  - "json" - JSON content type
  - "text" - Plain text content type
  - "soap" - SOAP envelope
- **Value**: The actual payload content specifying file generation parameters
- **File**: Optional file upload for template or input data
- **File Generation Parameters**: Payload should include specifications for the file to be generated
- **Examples**:
  ```json
  {
    "key": "xml",
    "value": "<?xml version='1.0' encoding='utf-8'?><soap:Envelope xmlns:soap='http://schemas.xmlsoap.org/soap/envelope/'><soap:Body><GenerateReport><ReportType>sales</ReportType><DateRange><StartDate>2025-01-01</StartDate><EndDate>2025-01-31</EndDate></DateRange><Format>pdf</Format></GenerateReport></soap:Body></soap:Envelope>",
    "file": null
  }
  ```

## Output Parameters

| Parameter Name | Type | Description |
|----------------|------|-------------|
| Response Info | FreeForm | Contains status information and metadata about the response |
| Response | List Of FreeForm | Contains file information and download details |
| File | File | The generated file available for download |

### Response Structure

#### Response Info
Contains metadata about the request execution:
- **Status**: Success/failure indicator
- **Message**: Descriptive message about the operation
- **Execution Time**: Time taken to complete the request and generate file
- **HTTP Status Code**: HTTP response code from the service
- **File Generated**: Indicates if file was successfully created
- **File Size**: Size of the generated file in bytes
- **Content Type**: MIME type of the generated file

#### Response
Contains information about the generated file:
- **File Name**: Name of the generated file
- **File Type**: Type/format of the file (PDF, Excel, CSV, etc.)
- **File Size**: Size in bytes
- **Generation Time**: Time taken to generate the file
- **Download URL**: Temporary URL for file download (if applicable)
- **Expiration**: When the file download link expires

#### File
The actual file object that can be downloaded:
- **Binary Content**: The file data
- **MIME Type**: Content type of the file
- **File Extension**: Appropriate file extension
- **Encoding**: File encoding information

## Validation Rules

| Validation | Error Message | Resolution |
|------------|---------------|------------|
| URL is empty | "URL parameter is required" | Provide a valid URL |
| Invalid URL format | "Invalid URL format provided" | Ensure URL includes protocol (http/https) |
| Invalid payload format | "Payload must contain valid key-value structure" | Ensure payload follows correct format |
| File generation failed | "Service failed to generate requested file" | Check payload parameters and service status |
| Unsupported file format | "Requested file format is not supported" | Use supported file formats (PDF, Excel, CSV, etc.) |

## Error Handling

### Input Errors (INPUT_ERROR)
**Common Messages**:
- "URL is required. Please provide a valid URL for the SOAP service endpoint."
- "Invalid payload format. Expected a text string containing XML data, but received [type]."
- "Invalid URL format. Please ensure the URL starts with 'http://' or 'https://' and is properly formatted."
- "File generation parameters are missing or invalid."

**Cause**: Invalid URL, malformed payload, or missing file generation parameters
**Resolution**:
1. Verify URL format includes protocol (http:// or https://)
2. Ensure payload contains valid XML as a string value
3. Check payload structure matches expected format
4. Include all required file generation parameters
5. Validate XML syntax before sending
6. Ensure file format is supported by the service

### Logic Errors (LOGIC_ERROR)
**Common Messages**:
- "The service was unable to generate the requested file due to invalid parameters."
- "File generation failed due to insufficient data or invalid date ranges."
- "Requested file format is not supported by the service."

**Cause**: Service cannot generate file due to business logic validation or parameter issues
**Resolution**:
1. Check service documentation for required file generation parameters
2. Validate date ranges and filter criteria
3. Ensure all required data is available for file generation
4. Verify file format is supported
5. Check data permissions and access rights
6. Ensure business rules are met for file generation

### System Errors (SYSTEM_ERROR)
**Common Messages**:
- "Unable to connect to the SOAP service"
- "The request took too long to complete"
- "File generation service is temporarily unavailable"
- "Insufficient storage space for file generation"

**Cause**: Network connectivity issues, service unavailable, timeout, or system resource constraints
**Resolution**:
1. **Connection Error**: Verify URL is correct and service is running
2. **Timeout Error**: File generation may take time - increase timeout or try again
3. **Storage Error**: Contact service administrator about storage capacity
4. **Service Error**: Check service status and availability

### Authorization Errors
**Common Messages**:
- "Authentication configuration not found. Please configure authentication in the Extension Configuration tab."
- "Insufficient permissions for file generation operations."
- "File generation quota exceeded for current user."

**Cause**: Authentication failure, insufficient permissions, or quota limitations
**Resolution**:
1. Configure authentication in Extension Configuration tab
2. Verify credentials have file generation permissions
3. Ensure proper access rights for file creation operations
4. Check if user has sufficient quota for file generation
5. Verify service supports file generation for the authenticated user

## Usage Examples

### Example 1: Generate Sales Report PDF

**Input**:
```json
{
  "URL": "https://api.reports.com/soap/generate",
  "Payload": {
    "key": "xml",
    "value": "<?xml version='1.0'?><soap:Envelope xmlns:soap='http://schemas.xmlsoap.org/soap/envelope/'><soap:Body><GenerateReport><ReportType>sales</ReportType><DateRange><StartDate>2025-01-01</StartDate><EndDate>2025-01-31</EndDate></DateRange><Format>pdf</Format><IncludeCharts>true</IncludeCharts></GenerateReport></soap:Body></soap:Envelope>"
  }
}
```

**Output**:
```json
{
  "Response Info": {
    "Status": "Success",
    "Message": "Sales report generated successfully",
    "Execution Time": "3.2s",
    "HTTP Status Code": 200,
    "File Generated": true,
    "File Size": 2048576,
    "Content Type": "application/pdf"
  },
  "Response": [
    {
      "File Name": "sales_report_2025_01.pdf",
      "File Type": "PDF",
      "File Size": "2.0 MB",
      "Generation Time": "3.2s",
      "Download URL": "https://api.reports.com/download/temp/abc123",
      "Expiration": "2025-11-28T18:00:00Z"
    }
  ],
  "File": {
    "name": "sales_report_2025_01.pdf",
    "mimeType": "application/pdf",
    "size": 2048576,
    "content": "[Binary PDF Content]"
  }
}
```

### Example 2: Export Customer Data to Excel

**Input**:
```json
{
  "URL": "https://api.crm.com/soap/export",
  "Payload": {
    "key": "xml",
    "value": "<?xml version='1.0'?><soap:Envelope xmlns:soap='http://schemas.xmlsoap.org/soap/envelope/'><soap:Body><ExportData><DataType>customers</DataType><Filters><Status>active</Status><Region>North America</Region></Filters><Format>xlsx</Format><IncludeHeaders>true</IncludeHeaders></ExportData></soap:Body></soap:Envelope>"
  }
}
```

**Output**:
```json
{
  "Response Info": {
    "Status": "Success",
    "Message": "Customer data exported to Excel",
    "Execution Time": "1.8s",
    "HTTP Status Code": 200,
    "File Generated": true,
    "File Size": 1536000,
    "Content Type": "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
  },
  "Response": [
    {
      "File Name": "customers_export_2025_11_28.xlsx",
      "File Type": "Excel",
      "File Size": "1.5 MB",
      "Generation Time": "1.8s",
      "Records Exported": 2500,
      "Columns": 15
    }
  ],
  "File": {
    "name": "customers_export_2025_11_28.xlsx",
    "mimeType": "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
    "size": 1536000,
    "content": "[Binary Excel Content]"
  }
}
```

### Example 3: Generate Invoice PDF with Template

**Input**:
```json
{
  "URL": "https://api.invoices.com/soap/generate",
  "Payload": {
    "key": "xml",
    "value": "<?xml version='1.0'?><soap:Envelope xmlns:soap='http://schemas.xmlsoap.org/soap/envelope/'><soap:Body><GenerateInvoice><InvoiceID>INV-2025-001</InvoiceID><CustomerID>CUST-12345</CustomerID><Template>standard</Template><Format>pdf</Format><IncludeLogo>true</IncludeLogo></GenerateInvoice></soap:Body></soap:Envelope>"
  }
}
```

**Output**:
```json
{
  "Response Info": {
    "Status": "Success",
    "Message": "Invoice PDF generated with standard template",
    "Execution Time": "2.1s",
    "HTTP Status Code": 201,
    "File Generated": true,
    "File Size": 524288,
    "Content Type": "application/pdf"
  },
  "Response": [
    {
      "File Name": "invoice_INV-2025-001.pdf",
      "File Type": "PDF",
      "File Size": "512 KB",
      "Generation Time": "2.1s",
      "Invoice ID": "INV-2025-001",
      "Template Used": "Standard",
      "Pages": 2
    }
  ],
  "File": {
    "name": "invoice_INV-2025-001.pdf",
    "mimeType": "application/pdf",
    "size": 524288,
    "content": "[Binary PDF Content]"
  }
}
```

## Business Rules

1. **File Format Support**: Service determines supported file formats (PDF, Excel, CSV, Word, etc.)
2. **File Size Limits**: Generated files are subject to service-defined size limits
3. **Temporary Storage**: Files may be stored temporarily with expiration times
4. **Content Type**: Response Content-Type header indicates the file format
5. **Download Links**: Temporary download URLs may be provided for large files
6. **File Naming**: Service typically generates meaningful file names based on content
7. **Encoding**: Files are returned as binary content with appropriate encoding

## Limitations

1. **File Size**: Maximum generated file size depends on service limits (typically 50MB)
2. **Generation Time**: Complex files may take longer to generate (up to 5 minutes)
3. **Storage Duration**: Temporary files may expire after a specified time period
4. **Concurrent Requests**: Service may limit concurrent file generation requests
5. **Format Support**: Not all services support all file formats
6. **Memory Usage**: Large file generation may impact system performance

## Best Practices

### 1. **Optimize File Generation Parameters**
- Specify only necessary data to reduce file size and generation time
- Use appropriate date ranges and filters
- Choose the most suitable file format for the use case

### 2. **Handle Large Files Efficiently**
- Monitor file generation time and implement appropriate timeouts
- Consider chunking or pagination for very large datasets
- Use streaming downloads for large files when possible

### 3. **File Management**
- Download files promptly before expiration
- Store files securely if needed for future use
- Clean up temporary files to manage storage

### 4. **Error Handling**
- Implement retry logic for file generation failures
- Handle timeout errors gracefully
- Validate file content after download
- Check file integrity and format

### 5. **Security Considerations**
- Ensure file content doesn't contain sensitive data unless authorized
- Use secure download methods (HTTPS)
- Validate file types before processing
- Implement proper access controls for file generation

## Common Use Cases

### 1. **Report Generation**
```
Scenario: Generate business reports in PDF or Excel format
Action: Send POST with report parameters and format specification
Result: Downloadable report file with requested data and formatting
```

### 2. **Data Export**
```
Scenario: Export large datasets for analysis or backup
Action: Send POST with export criteria and format preferences
Result: File containing exported data in specified format
```

### 3. **Document Creation**
```
Scenario: Generate invoices, contracts, or other documents
Action: Send POST with document data and template information
Result: Formatted document file ready for distribution
```

### 4. **Batch Processing Results**
```
Scenario: Process data and return results as downloadable file
Action: Send POST with processing instructions and output format
Result: File containing processed results and summary information
```

## Related Catalog Requests

- [Post](/pages/Post.md) - Basic POST without file response
- [Post With Filter](/pages/PostWithFilter.md) - POST with query parameters
- [Post With Headers](/pages/PostWithHeaders.md) - POST with custom headers
- [Post With Filter And Header](/pages/PostWithFilterAndHeader.md) - POST with both filters and headers
- [Get Response As File](/pages/GetResponseAsFile.md) - GET operation with file response

## Technical Implementation

### Helper Class
- **Class**: WriteAction
- **Package**: app.krista.extensions.development.api.soap.actions
- **Validation**: URL and payload format validation with file response handling
- **Service**: Delegates to ActionableImpl for HTTP POST execution with file processing
- **File Handling**: Manages binary content and file metadata extraction

### Telemetry Metrics
- **SOAP_POST_FILE_REQUEST**: Tracks POST requests expecting file responses
- **SOAP_FILE_GENERATION_TIME**: Measures file generation duration
- **SOAP_FILE_SIZE**: Records generated file sizes
- **SOAP_FILE_FORMAT**: Tracks file format distribution
- **SOAP_PAYLOAD_SIZE**: Measures request payload size

## Troubleshooting

### "File Generation Failed" Error
**Symptoms**: Service returns error indicating file could not be generated
**Possible Causes**:
1. Invalid file generation parameters
2. Insufficient data for file creation
3. Unsupported file format requested
4. Service resource constraints
5. Template or formatting issues

**Solution Steps**:
1. Verify all required parameters are provided
2. Check that data exists for the specified criteria
3. Ensure requested file format is supported
4. Validate date ranges and filter parameters
5. Test with simpler parameters first
6. Check service documentation for parameter requirements

### "File Too Large" Error
**Symptoms**: Error about generated file exceeding size limits
**Possible Causes**:
1. Dataset too large for single file
2. Service file size limits exceeded
3. Complex formatting increasing file size
4. Inefficient data selection criteria

**Solution Steps**:
1. Reduce data scope with more specific filters
2. Use pagination or chunking for large datasets
3. Choose more efficient file formats (CSV vs Excel)
4. Remove unnecessary columns or formatting
5. Split large requests into smaller files

### "File Generation Timeout" Error
**Symptoms**: Request times out during file generation
**Possible Causes**:
1. Large dataset taking too long to process
2. Complex calculations or formatting
3. Service performance issues
4. Network timeout settings too low

**Solution Steps**:
1. Increase request timeout settings
2. Reduce data complexity or scope
3. Use simpler file formats for faster generation
4. Check service status and performance
5. Consider asynchronous file generation if supported

### "Invalid File Format" Error
**Symptoms**: Service rejects the requested file format
**Possible Causes**:
1. Unsupported file format specified
2. Format parameter incorrect or missing
3. Service doesn't support requested format for data type
4. Format conflicts with other parameters

**Solution Steps**:
1. Check service documentation for supported formats
2. Verify format parameter spelling and case
3. Ensure format is compatible with data type
4. Test with commonly supported formats (PDF, CSV)
5. Remove conflicting parameters that may affect format

### "Download Link Expired" Error
**Symptoms**: Cannot download file due to expired link
**Possible Causes**:
1. File download link has expired
2. Temporary storage cleanup occurred
3. File was deleted due to storage limits
4. Session or authentication expired

**Solution Steps**:
1. Regenerate the file if link has expired
2. Download files promptly after generation
3. Store important files locally before expiration
4. Check service documentation for file retention policies
5. Implement automatic download after generation

## See Also

- [Extension Configuration](/pages/ExtensionConfiguration.md) - Setup and configuration
- [Authentication](/pages/Authentication.md) - Authentication methods
- [Post](/pages/Post.md) - Basic POST operations
- [Get Response As File](/pages/GetResponseAsFile.md) - GET with file response
- [Error Reference Guide](/pages/ErrorReference.md) - Complete error reference
