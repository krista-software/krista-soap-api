# Post

## Overview

This request sends data to the SOAP server using a POST operation with XML payload support.

## Request Details

- **Area**: Write
- **Type**: CHANGE_SYSTEM
- **Retry Support**: ✅ Yes (Automatic retry on transient failures)

## Input Parameters

| Parameter Name | Type | Required | Description | Example |
|----------------|------|----------|-------------|---------|
| URL | Text | Yes | The SOAP endpoint URL to send data to | "https://api.example.com/soap/service" |
| Payload | Key-Value-File | No | The data payload to send with the request | {"key": "xml", "value": "<?xml version='1.0'?>..."} |

### Parameter Details

#### URL
- **Validation**: Must be a valid HTTP/HTTPS URL
- **Format**: Complete endpoint URL including protocol
- **Security**: HTTPS recommended for production use

#### Payload
- **Structure**: Object with key, value, and optional file properties
- **Key Options**: 
  - "xml" (default) - XML content type
  - "json" - JSON content type
  - "text" - Plain text content type
- **Value**: The actual payload content (XML, JSON, or text)
- **File**: Optional file upload (alternative to value)
- **Examples**:
  ```json
  {
    "key": "xml",
    "value": "<?xml version='1.0' encoding='utf-8'?><soap:Envelope>...</soap:Envelope>",
    "file": null
  }
  ```

## Output Parameters

| Parameter Name | Type | Description |
|----------------|------|-------------|
| Response Info | FreeForm | Contains status information and metadata about the response |
| Response | List Of FreeForm | The actual response data from the SOAP service |

## Validation Rules

| Validation | Error Message | Resolution |
|------------|---------------|------------|
| URL is empty | "URL parameter is required" | Provide a valid URL |
| Invalid URL format | "Invalid URL format provided" | Ensure URL includes protocol (http/https) |
| Invalid payload format | "Payload must contain valid key-value structure" | Ensure payload follows correct format |
| File and value both provided | "Cannot specify both file and value in payload" | Use either file OR value, not both |

## Error Handling

### Input Errors (INPUT_ERROR)
**Common Messages**:
- "URL is required. Please provide a valid URL for the SOAP service endpoint."
- "Invalid payload format. Expected a text string containing XML data, but received [type]."
- "Invalid URL format. Please ensure the URL starts with 'http://' or 'https://' and is properly formatted."

**Cause**: Invalid URL or malformed payload structure
**Resolution**:
1. Verify URL format includes protocol (http:// or https://)
2. Ensure payload contains valid XML as a string value
3. Check payload structure matches expected format
4. Validate XML syntax before sending

### Logic Errors (LOGIC_ERROR)
**Common Messages**:
- "The service returned an empty response. This may be normal for some operations or indicate the requested data was not found."

**Cause**: Service rejects payload content or business logic validation fails
**Resolution**:
1. Check service documentation for required payload format
2. Validate XML against service schema requirements
3. Ensure all required elements are present
4. Verify business rules are met

### System Errors (SYSTEM_ERROR)
**Common Messages**:
- "Unable to connect to the SOAP service"
- "The request took too long to complete"
- "Network communication failed"

**Cause**: Network connectivity issues, service unavailable, or timeout
**Resolution**:
1. **Connection Error**: Verify URL is correct and service is running
2. **Timeout Error**: Service may be slow - try again in a few moments
3. **Network Error**: Check network connection and firewall settings

### Authorization Errors
**Common Messages**:
- "Authentication configuration not found. Please configure authentication in the Extension Configuration tab."

**Cause**: Authentication failure or insufficient permissions for write operations
**Resolution**:
1. Configure authentication in Extension Configuration tab
2. Verify credentials have write permissions
3. Ensure proper access rights for POST operations
4. Check if service requires special permissions for data modification

## Usage Examples

### Example 1: SOAP Envelope Request

**Input**:
```
URL: "https://webservices.example.com/soap/countries"
Payload: {
  "key": "xml",
  "value": "<?xml version='1.0' encoding='utf-8'?><soap12:Envelope xmlns:soap12='http://www.w3.org/2003/05/soap-envelope'><soap12:Body><ListOfCountryNamesByName xmlns='http://www.oorsprong.org/websamples.countryinfo'></ListOfCountryNamesByName></soap12:Body></soap12:Envelope>"
}
```

**Output**:
```json
{
  "Response Info": {
    "Status": "Success",
    "Message": "SOAP request processed successfully",
    "HTTP Status Code": 200
  },
  "Response": [
    {
      "CountryNames": [
        {"Name": "Afghanistan", "Code": "AF"},
        {"Name": "Albania", "Code": "AL"}
      ]
    }
  ]
}
```

### Example 2: Customer Creation

**Input**:
```
URL: "https://api.crm.com/soap/customers"
Payload: {
  "key": "xml",
  "value": "<?xml version='1.0'?><soap:Envelope><soap:Body><CreateCustomer><Name>John Doe</Name><Email>john@example.com</Email></CreateCustomer></soap:Body></soap:Envelope>"
}
```

**Output**:
```json
{
  "Response Info": {
    "Status": "Success",
    "Message": "Customer created successfully",
    "HTTP Status Code": 201
  },
  "Response": [
    {
      "CustomerID": "12345",
      "Name": "John Doe",
      "Email": "john@example.com",
      "Status": "Active"
    }
  ]
}
```

### Example 3: File Upload

**Input**:
```
URL: "https://api.documents.com/soap/upload"
Payload: {
  "key": "xml",
  "file": [uploaded_file_object]
}
```

**Output**:
```json
{
  "Response Info": {
    "Status": "Success",
    "Message": "File uploaded successfully",
    "HTTP Status Code": 200
  },
  "Response": [
    {
      "FileID": "doc_67890",
      "FileName": "document.xml",
      "Size": "2048 bytes"
    }
  ]
}
```

## Business Rules

1. **Content Type**: Payload key determines Content-Type header (xml = text/xml, json = application/json)
2. **File Priority**: If both file and value are provided, file takes precedence
3. **Encoding**: XML payloads should specify encoding in the XML declaration
4. **SOAP Format**: XML payloads should follow proper SOAP envelope structure

## Limitations

1. **Payload Size**: Maximum payload size is 10MB
2. **File Types**: Supported file types depend on service requirements
3. **Timeout**: Maximum request timeout is 30 seconds
4. **Encoding**: UTF-8 encoding is recommended for XML content

## Best Practices

### 1. **Use Proper XML Structure**
Ensure XML payloads follow valid SOAP envelope format with proper namespaces.

### 2. **Validate XML Before Sending**
Test XML payload structure before using in production workflows.

### 3. **Handle Large Payloads**
Consider chunking or compression for large data transfers.

### 4. **Monitor Response Times**
Track response times for performance optimization.

## Common Use Cases

### 1. **Data Creation**
```
Scenario: Create new records in external system
Action: Send POST with XML payload containing new record data
Result: New record created and ID returned
```

### 2. **Document Submission**
```
Scenario: Submit XML documents for processing
Action: Send POST with XML document payload
Result: Document processed and status returned
```

### 3. **File Upload**
```
Scenario: Upload files to document management system
Action: Send POST with file payload
Result: File stored and reference ID returned
```

## Related Catalog Requests

- [Post With Filter](/pages/PostWithFilter.md) - POST with query parameters
- [Post With Headers](/pages/PostWithHeaders.md) - POST with custom headers
- [Post With Filter And Header](/pages/PostWithFilterAndHeader.md) - POST with both filters and headers

## Technical Implementation

### Helper Class
- **Class**: WriteAction
- **Package**: app.krista.extensions.development.api.soap.actions
- **Validation**: URL and payload format validation
- **Service**: Delegates to ActionableImpl for HTTP POST execution

### Telemetry Metrics
- **SOAP_POST_REQUEST**: Tracks POST request executions
- **SOAP_PAYLOAD_SIZE**: Measures payload size
- **SOAP_REQUEST_DURATION**: Measures request execution time

## Troubleshooting

### "Invalid payload format. Expected a text string containing XML data"
**Symptoms**: Error when sending POST request with payload
**Possible Causes**:
1. Payload is not a string value
2. Payload contains non-text data
3. Incorrect payload structure

**Solution Steps**:
1. Ensure payload value is a text string
2. Convert any objects to XML string format
3. Verify payload structure: `{"key": "xml", "value": "<?xml version='1.0'?>..."}`
4. Check that XML is properly formatted as a string

### "Unable to connect to the SOAP service"
**Symptoms**: Connection error when sending POST request
**Possible Causes**:
1. Service endpoint is incorrect
2. Service is not running
3. Network connectivity issues
4. Firewall blocking POST requests

**Solution Steps**:
1. Verify the service URL accepts POST requests
2. Test the endpoint with a simple tool like curl or Postman
3. Check if the service is running and accessible
4. Verify firewall allows outbound POST requests
5. Ensure the service supports the content type being sent

### "Request Too Large" or Payload Size Errors
**Symptoms**: Error about payload being too large
**Possible Causes**:
1. XML payload exceeds service limits
2. File upload is too large
3. Service has size restrictions

**Solution Steps**:
1. Check service documentation for size limits
2. Reduce XML payload size by removing unnecessary elements
3. Use file upload for large content instead of inline XML
4. Split large requests into smaller chunks if possible
5. Compress data if service supports it

### "Service Rejection" or HTTP 400/422 Errors
**Symptoms**: Service returns error codes indicating rejection
**Possible Causes**:
1. Invalid XML structure
2. Missing required elements
3. Business rule violations
4. Schema validation failures

**Solution Steps**:
1. Validate XML against service schema
2. Check service documentation for required elements
3. Ensure all mandatory fields are included
4. Verify data types and formats match requirements
5. Test with minimal valid XML first, then add complexity

### "Authentication configuration not found"
**Symptoms**: Authentication error when making POST requests
**Possible Causes**:
1. No authentication configured
2. Insufficient permissions for write operations
3. Authentication expired or invalid

**Solution Steps**:
1. Configure authentication in Extension Configuration tab
2. Verify credentials have write/POST permissions
3. Check if service requires special permissions for data modification
4. Test authentication with a GET request first
5. Ensure token or credentials haven't expired

## See Also

- [Extension Configuration](/pages/ExtensionConfiguration.md) - Setup and configuration
- [Authentication](/pages/Authentication.md) - Authentication methods
- [Get](/pages/Get.md) - Reading data from services
