# Get Response As File

## Overview

This request retrieves data from a SOAP endpoint and saves the response as a downloadable file, useful for large datasets, reports, or binary content.

## Request Details

- **Area**: Read
- **Type**: QUERY_SYSTEM
- **Retry Support**: ✅ Yes (Automatic retry on transient failures)

## Input Parameters

| Parameter Name | Type | Required | Description | Example |
|----------------|------|----------|-------------|---------|
| URL | Text | Yes | The SOAP endpoint URL to retrieve data from | "https://api.example.com/soap/report" |
| File Name | Text | No | Desired name for the downloaded file | "report.xml" |
| File Format | PickOne | No | Format for the output file | "XML", "JSON", "CSV", "PDF" |

### Parameter Details

#### URL
- **Validation**: Must be a valid HTTP/HTTPS URL
- **Format**: Complete endpoint URL including protocol
- **Security**: HTTPS recommended for production use
- **Examples**: 
  - `https://webservices.example.com/soap/v1/export`
  - `https://api.example.com/soap/reports/monthly`

#### File Name
- **Default**: Auto-generated based on timestamp if not provided
- **Format**: Include file extension matching the format
- **Validation**: Must be a valid filename (no special characters)
- **Examples**:
  - `monthly_report_2025_11.xml`
  - `customer_data.json`
  - `export_20251128.csv`

#### File Format
- **Options**:
  - `XML` (default) - XML format
  - `JSON` - JSON format
  - `CSV` - Comma-separated values
  - `PDF` - PDF document
  - `TXT` - Plain text
  - `BINARY` - Binary data (images, archives, etc.)
- **Auto-Detection**: Format can be auto-detected from response Content-Type header
- **Conversion**: Some formats may require server-side conversion

## Output Parameters

| Parameter Name | Type | Description |
|----------------|------|-------------|
| Response Info | FreeForm | Contains status information and metadata about the response |
| File | File | The downloaded file object |
| File Metadata | FreeForm | Information about the downloaded file |

### Response Structure

#### Response Info
Contains metadata about the request execution:
- **Status**: Success/failure indicator
- **Message**: Descriptive message about the operation
- **Execution Time**: Time taken to complete the request
- **HTTP Status Code**: HTTP response code from the service
- **Download Status**: File download completion status

#### File
The actual file object that can be:
- Downloaded to local storage
- Passed to other operations
- Stored in Krista file repository
- Sent via email or other channels

#### File Metadata
Contains information about the file:
- **File Name**: Name of the downloaded file
- **File Size**: Size in bytes
- **Content Type**: MIME type of the file
- **Created Date**: Timestamp when file was created
- **Checksum**: MD5 or SHA hash for verification

## Usage Examples

### Example 1: Download XML Report

**Input**:
```json
{
  "URL": "https://api.example.com/soap/reports/sales",
  "File Name": "sales_report_november.xml",
  "File Format": "XML"
}
```

**Response**:
```json
{
  "Response Info": {
    "Status": "Success",
    "Message": "File downloaded successfully",
    "Execution Time": "1.2s",
    "HTTP Status Code": 200,
    "Download Status": "Complete"
  },
  "File": {
    "id": "file_12345",
    "name": "sales_report_november.xml",
    "path": "/files/downloads/sales_report_november.xml"
  },
  "File Metadata": {
    "File Name": "sales_report_november.xml",
    "File Size": 2457600,
    "Content Type": "application/xml",
    "Created Date": "2025-11-28T14:30:00Z",
    "Checksum": "a3d5e7f9b2c4d6e8f0a1b3c5d7e9f1a3"
  }
}
```

### Example 2: Export Data as CSV

**Input**:
```json
{
  "URL": "https://api.example.com/soap/export/customers",
  "File Name": "customers_export.csv",
  "File Format": "CSV"
}
```

**Response**:
```json
{
  "Response Info": {
    "Status": "Success",
    "Message": "Exported 1,250 customer records",
    "Execution Time": "3.5s",
    "HTTP Status Code": 200
  },
  "File": {
    "id": "file_67890",
    "name": "customers_export.csv"
  },
  "File Metadata": {
    "File Name": "customers_export.csv",
    "File Size": 524288,
    "Content Type": "text/csv",
    "Records": 1250
  }
}
```

### Example 3: Download PDF Report

**Input**:
```json
{
  "URL": "https://api.example.com/soap/reports/invoice/12345",
  "File Name": "invoice_12345.pdf",
  "File Format": "PDF"
}
```

## Error Handling

### Common Errors

| Error Code | Description | Resolution |
|------------|-------------|------------|
| 400 | Invalid file format | Check supported formats |
| 404 | Resource not found | Verify URL is correct |
| 413 | File too large | Implement chunked download or pagination |
| 500 | Server error | Contact service provider |
| 503 | Service unavailable | Retry after delay |
| TIMEOUT | Download timeout | Increase timeout or use streaming |

### Error Response Example

```json
{
  "Response Info": {
    "Status": "Error",
    "Message": "File size exceeds maximum allowed (50MB)",
    "HTTP Status Code": 413,
    "Error Code": "FILE_TOO_LARGE"
  }
}
```

## Best Practices

### File Management
1. **Naming Convention**: Use descriptive, timestamped filenames
2. **Size Limits**: Be aware of file size limitations
3. **Storage**: Clean up old files regularly
4. **Validation**: Verify file integrity using checksums

### Performance
1. **Streaming**: Use streaming for large files
2. **Compression**: Request compressed formats when available
3. **Timeout**: Set appropriate timeout values for large downloads
4. **Retry Logic**: Implement retry for failed downloads

### Security
1. **HTTPS Only**: Always use HTTPS for file downloads
2. **Validation**: Validate file content before processing
3. **Virus Scanning**: Scan downloaded files for malware
4. **Access Control**: Restrict file access to authorized users

## File Format Details

### XML Format
- **Use Case**: Structured data, SOAP responses
- **Advantages**: Human-readable, widely supported
- **Size**: Larger than binary formats
- **Processing**: Easy to parse and transform

### JSON Format
- **Use Case**: API responses, data exchange
- **Advantages**: Lightweight, JavaScript-friendly
- **Size**: Smaller than XML
- **Processing**: Fast parsing, widely supported

### CSV Format
- **Use Case**: Tabular data, spreadsheet import
- **Advantages**: Simple, Excel-compatible
- **Size**: Compact for tabular data
- **Processing**: Easy to import into databases

### PDF Format
- **Use Case**: Reports, invoices, documents
- **Advantages**: Formatted, print-ready
- **Size**: Varies based on content
- **Processing**: Requires PDF library for parsing

### Binary Format
- **Use Case**: Images, archives, executables
- **Advantages**: Compact, preserves original format
- **Size**: Smallest for binary data
- **Processing**: Requires format-specific handlers

## Advanced Features

### Chunked Download
For very large files, the system supports chunked downloading:
- Automatic chunking for files > 10MB
- Resume capability for interrupted downloads
- Progress tracking

### Compression
Request compressed files to reduce download time:
- GZIP compression supported
- Automatic decompression
- Bandwidth savings

### Streaming
For real-time data or continuous feeds:
- Stream data as it arrives
- Process data incrementally
- Reduced memory footprint

## Related Operations

- [Get](/pages/Get.md) - Simple GET operation
- [Get With Filters](/pages/GetWithFilters.md) - GET with filtering
- [Get Post Request Response As File](/pages/GetPostRequestResponseAsFile.md) - POST with file response

## Troubleshooting

### Download Fails
**Symptom**: File download incomplete or fails  
**Causes**:
- Network interruption
- Server timeout
- File too large
- Insufficient storage

**Solutions**:
- Enable retry logic
- Increase timeout settings
- Use chunked download
- Free up storage space

### Invalid File Format
**Symptom**: Downloaded file cannot be opened  
**Causes**:
- Wrong file format specified
- Server returned error as file
- Corrupted download
- Encoding issues

**Solutions**:
- Verify file format matches content
- Check Response Info for errors
- Validate checksum
- Specify correct encoding

### Performance Issues
**Symptom**: Download takes too long  
**Causes**:
- Large file size
- Slow network
- Server processing time
- No compression

**Solutions**:
- Request compressed format
- Use streaming for large files
- Optimize query to reduce data
- Implement pagination

## See Also

- [Extension Configuration](/pages/ExtensionConfiguration.md)
- [Error Reference Guide](/pages/ErrorReference.md)
- [Post](/pages/Post.md)

