# Post With Filter And Header

## Overview

This request sends data to the SOAP server using POST operation with query parameters for filtering and custom HTTP headers for authentication or additional metadata.

## Request Details

- **Area**: Write
- **Type**: CHANGE_SYSTEM
- **Retry Support**: ✅ Yes (Automatic retry on transient failures)

## Input Parameters

| Parameter Name | Type | Required | Description | Example |
|----------------|------|----------|-------------|---------|
| URL | Text | Yes | The SOAP endpoint URL to send data to | "https://api.example.com/soap/service" |
| Payload | Key-Value-File | No | The data payload to send with the request | {"key": "xml", "value": "<?xml version='1.0'?>..."} |
| QueryParameters | List Of Key-Value | No | Query parameters to include with the request | [{"key": "version", "value": "1.0"}] |
| Headers | List Of FreeForm | No | Custom HTTP headers to include in the request | [{"key": "Authorization", "value": "Bearer token123"}] |

### Parameter Details

#### URL
- **Validation**: Must be a valid HTTP/HTTPS URL
- **Format**: Complete endpoint URL including protocol
- **Security**: HTTPS recommended for production use
- **Examples**:
  - `https://webservices.example.com/soap/v1/create`
  - `https://api.example.com/soap/orders`

#### Payload
- **Structure**: Object with key, value, and optional file properties
- **Key Options**: 
  - "xml" (default) - XML content type
  - "json" - JSON content type
  - "text" - Plain text content type
  - "soap" - SOAP envelope
- **Value**: The actual payload content (XML, JSON, or text)
- **File**: Optional file upload (alternative to value)
- **Examples**:
  ```json
  {
    "key": "xml",
    "value": "<?xml version='1.0' encoding='utf-8'?><soap:Envelope xmlns:soap='http://schemas.xmlsoap.org/soap/envelope/'><soap:Body><CreateOrder><customerId>12345</customerId><amount>99.99</amount></CreateOrder></soap:Body></soap:Envelope>",
    "file": null
  }
  ```

#### QueryParameters
- **Structure**: Array of objects with "key" and "value" properties
- **Encoding**: Parameters are URL-encoded automatically
- **Common Uses**: API versioning, operation modes, format specifications, filtering criteria
- **Examples**:
  ```json
  [
    {"key": "version", "value": "2.0"},
    {"key": "format", "value": "xml"},
    {"key": "validate", "value": "true"},
    {"key": "category", "value": "orders"}
  ]
  ```

#### Headers
- **Structure**: Array of header objects
- **Header Object Properties**:
  - `key`: Header name
  - `value`: Header value
- **Common Headers**:
  - `Authorization`: Authentication token (Bearer, Basic, API Key)
  - `Content-Type`: Request content type (application/xml, application/json)
  - `Accept`: Expected response format
  - `X-API-Key`: API key for authentication
  - `SOAPAction`: SOAP action header (required for some SOAP services)
  - `User-Agent`: Client identification
  - `X-Request-ID`: Unique request identifier for tracking
- **Examples**:
  ```json
  [
    {"key": "Authorization", "value": "Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."},
    {"key": "Content-Type", "value": "application/xml; charset=utf-8"},
    {"key": "SOAPAction", "value": "http://example.com/CreateOrder"},
    {"key": "X-Tenant-ID", "value": "tenant-001"}
  ]
  ```

## Output Parameters

| Parameter Name | Type | Description |
|----------------|------|-------------|
| Response Info | FreeForm | Contains status information and metadata about the response |
| Response | List Of FreeForm | The actual response data from the SOAP service |

### Response Structure

#### Response Info
Contains metadata about the request execution:
- **Status**: Success/failure indicator
- **Message**: Descriptive message about the operation
- **Execution Time**: Time taken to complete the request
- **HTTP Status Code**: HTTP response code from the service
- **Headers Sent**: List of headers included in the request
- **Parameters Applied**: Summary of query parameters used
- **Request ID**: Unique identifier for the request (if provided)
- **Bytes Sent**: Size of the payload sent

#### Response
Contains the parsed SOAP response data:
- **XML Data**: Structured data from SOAP response
- **Response Headers**: Headers returned by the service
- **Created Resource**: Information about the created resource (if applicable)
- **Processing Metadata**: Additional information about how the request was processed

## Validation Rules

| Validation | Error Message | Resolution |
|------------|---------------|------------|
| URL is empty | "URL parameter is required" | Provide a valid URL |
| Invalid URL format | "Invalid URL format provided" | Ensure URL includes protocol (http/https) |
| Invalid payload format | "Payload must contain valid key-value structure" | Ensure payload follows correct format |
| Invalid parameter format | "Invalid query parameter format" | Ensure each parameter has both key and value |
| Invalid header format | "Invalid header format" | Ensure each header has both key and value |
| File and value both provided | "Cannot specify both file and value in payload" | Use either file OR value, not both |

## Error Handling

### Input Errors (INPUT_ERROR)
**Common Messages**:
- "URL is required. Please provide a valid URL for the SOAP service endpoint."
- "Invalid payload format. Expected a text string containing XML data, but received [type]."
- "Invalid URL format. Please ensure the URL starts with 'http://' or 'https://' and is properly formatted."
- "Invalid query parameter format. Each parameter must have both 'key' and 'value' properties."
- "Invalid header format. Each header must have both 'key' and 'value' properties."

**Cause**: Invalid URL, malformed payload, incorrect query parameters, or invalid headers
**Resolution**:
1. Verify URL format includes protocol (http:// or https://)
2. Ensure payload contains valid XML as a string value
3. Check payload structure matches expected format
4. Validate query parameter structure
5. Ensure header structure is correct
6. Validate XML syntax before sending

### Logic Errors (LOGIC_ERROR)
**Common Messages**:
- "The service returned an empty response. This may be normal for some operations or indicate the requested data was not found."
- "Service rejected the request due to invalid query parameters."
- "Authentication failed with provided headers."

**Cause**: Service rejects payload content, query parameters, or header values due to business logic validation
**Resolution**:
1. Check service documentation for required payload format
2. Validate XML against service schema requirements
3. Ensure all required elements are present
4. Verify query parameters are supported by the service
5. Check authentication headers are valid
6. Ensure business rules are met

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
- "Invalid authentication credentials provided in headers."
- "Insufficient permissions for write operations with specified parameters."

**Cause**: Authentication failure, invalid headers, or insufficient permissions for write operations
**Resolution**:
1. Configure authentication in Extension Configuration tab
2. Verify credentials have write permissions
3. Ensure proper access rights for POST operations with filters
4. Check if service requires special permissions for data modification
5. Validate authentication headers are correctly formatted
6. Ensure API keys or tokens have not expired

## Usage Examples

### Example 1: Create Customer with Version and Authentication

**Input**:
```json
{
  "URL": "https://api.crm.com/soap/customers",
  "QueryParameters": [
    {"key": "version", "value": "2.0"},
    {"key": "validate", "value": "true"},
    {"key": "notify", "value": "email"}
  ],
  "Headers": [
    {"key": "Authorization", "value": "Bearer abc123xyz"},
    {"key": "Content-Type", "value": "application/xml"},
    {"key": "SOAPAction", "value": "http://crm.com/CreateCustomer"},
    {"key": "X-Tenant-ID", "value": "tenant-001"}
  ],
  "Payload": {
    "key": "xml",
    "value": "<?xml version='1.0'?><soap:Envelope xmlns:soap='http://schemas.xmlsoap.org/soap/envelope/'><soap:Body><CreateCustomer><Name>Jane Smith</Name><Email>jane@example.com</Email><Phone>555-0123</Phone></CreateCustomer></soap:Body></soap:Envelope>"
  }
}
```

**Output**:
```json
{
  "Response Info": {
    "Status": "Success",
    "Message": "Customer created with validation and email notification",
    "Execution Time": "456ms",
    "HTTP Status Code": 201,
    "Parameters Applied": 3,
    "Headers Sent": 4,
    "Request ID": "req-12345-67890"
  },
  "Response": [
    {
      "CustomerID": "CUST-67890",
      "Name": "Jane Smith",
      "Email": "jane@example.com",
      "Phone": "555-0123",
      "ValidationStatus": "Passed",
      "NotificationSent": "Email",
      "CreatedAt": "2025-11-28T14:30:00Z"
    }
  ]
}
```

### Example 2: Submit Order with Priority and Tracking

**Input**:
```json
{
  "URL": "https://api.orders.com/soap/submit",
  "QueryParameters": [
    {"key": "priority", "value": "high"},
    {"key": "async", "value": "false"},
    {"key": "category", "value": "express"}
  ],
  "Headers": [
    {"key": "Authorization", "value": "Bearer xyz789abc"},
    {"key": "X-API-Key", "value": "sk-1234567890abcdef"},
    {"key": "X-Request-ID", "value": "req-order-001"},
    {"key": "Content-Type", "value": "application/xml"}
  ],
  "Payload": {
    "key": "xml",
    "value": "<?xml version='1.0'?><soap:Envelope xmlns:soap='http://schemas.xmlsoap.org/soap/envelope/'><soap:Body><SubmitOrder><OrderID>ORD-12345</OrderID><Items><Item><ProductID>P001</ProductID><Quantity>2</Quantity><Price>99.99</Price></Item></Items><TotalAmount>199.98</TotalAmount></SubmitOrder></soap:Body></soap:Envelope>"
  }
}
```

**Output**:
```json
{
  "Response Info": {
    "Status": "Success",
    "Message": "High priority order submitted successfully",
    "Execution Time": "234ms",
    "HTTP Status Code": 200,
    "Parameters Applied": 3,
    "Headers Sent": 4
  },
  "Response": [
    {
      "OrderID": "ORD-12345",
      "Status": "Processing",
      "Priority": "High",
      "Category": "Express",
      "EstimatedCompletion": "2025-11-28T16:00:00Z",
      "TrackingNumber": "TRK-98765"
    }
  ]
}
```

### Example 3: Document Upload with Metadata and Authentication

**Input**:
```json
{
  "URL": "https://api.docs.com/soap/upload",
  "QueryParameters": [
    {"key": "category", "value": "contracts"},
    {"key": "auto_index", "value": "true"},
    {"key": "retention", "value": "7years"},
    {"key": "encrypt", "value": "true"}
  ],
  "Headers": [
    {"key": "Authorization", "value": "Basic dXNlcm5hbWU6cGFzc3dvcmQ="},
    {"key": "X-API-Key", "value": "doc-api-key-123"},
    {"key": "X-User-ID", "value": "user-456"},
    {"key": "Content-Type", "value": "application/xml"}
  ],
  "Payload": {
    "key": "xml",
    "file": [uploaded_document_file]
  }
}
```

**Output**:
```json
{
  "Response Info": {
    "Status": "Success",
    "Message": "Document uploaded, indexed, and encrypted",
    "Execution Time": "1.2s",
    "HTTP Status Code": 201,
    "Parameters Applied": 4,
    "Headers Sent": 4
  },
  "Response": [
    {
      "DocumentID": "DOC-98765",
      "Category": "Contracts",
      "IndexStatus": "Completed",
      "RetentionPolicy": "7 Years",
      "EncryptionStatus": "Encrypted",
      "UploadedBy": "user-456"
    }
  ]
}
```

## Business Rules

1. **Parameter Encoding**: Query parameters are automatically URL-encoded
2. **Header Priority**: Custom headers override default headers
3. **Payload Priority**: File takes precedence over value if both are provided
4. **Content Type**: Determined by payload key unless overridden by Content-Type header
5. **Parameter Limits**: Maximum 50 query parameters per request
6. **Header Limits**: Maximum 100 custom headers per request
7. **Authentication**: Headers take precedence over extension configuration authentication

## Limitations

1. **URL Length**: Combined URL and parameters cannot exceed 2048 characters
2. **Payload Size**: Maximum payload size is 10MB
3. **Parameter Count**: Maximum of 50 query parameters per request
4. **Header Count**: Maximum of 100 custom headers per request
5. **Timeout**: Maximum request timeout is 30 seconds
6. **File Upload**: Maximum file size is 10MB

## Best Practices

### 1. **Optimize Parameter Usage**
Use only necessary query parameters to reduce URL length and processing overhead.

### 2. **Secure Header Management**
- Never log or expose authentication headers
- Use environment variables for sensitive header values
- Implement token refresh logic for expired tokens
- Validate header values before sending

### 3. **Efficient Payload Handling**
- Validate XML/JSON syntax before sending
- Use compression for large payloads when supported
- Consider chunking for very large documents
- Monitor payload sizes for performance optimization

### 4. **Error Handling Strategy**
- Implement retry logic with exponential backoff
- Handle authentication failures gracefully
- Validate responses before processing
- Log errors appropriately (excluding sensitive data)

### 5. **Performance Monitoring**
- Track execution times for optimization
- Monitor success/failure rates
- Analyze parameter and header usage patterns
- Optimize based on service response times

## Common Use Cases

### 1. **Authenticated Data Creation with Metadata**
```
Scenario: Create records with specific processing options and authentication
Action: Send POST with authentication headers and processing parameters
Result: Record created with specified metadata and processing applied
```

### 2. **Multi-Tenant Operations**
```
Scenario: Perform operations in multi-tenant environment
Action: Use tenant-specific headers and parameters for data isolation
Result: Operation executed within correct tenant context
```

### 3. **Versioned API Integration**
```
Scenario: Integrate with versioned APIs requiring specific headers
Action: Specify API version in parameters and authentication in headers
Result: Request processed using correct API version and permissions
```

### 4. **Audit Trail Creation**
```
Scenario: Create records with full audit trail and tracking
Action: Include tracking headers and audit parameters
Result: Record created with complete audit information
```

## Related Catalog Requests

- [Post](/pages/Post.md) - Basic POST without filters or headers
- [Post With Filter](/pages/PostWithFilter.md) - POST with query parameters only
- [Post With Headers](/pages/PostWithHeaders.md) - POST with custom headers only
- [Get Post Request Response As File](/pages/GetPostRequestResponseAsFile.md) - POST with file response

## Technical Implementation

### Helper Class
- **Class**: WriteAction
- **Package**: app.krista.extensions.development.api.soap.actions
- **Validation**: URL, payload, parameter, and header format validation
- **Service**: Delegates to ActionableImpl with query parameter and header processing

### Telemetry Metrics
- **SOAP_POST_FILTERED_HEADERS_REQUEST**: Tracks POST requests with both filters and headers
- **SOAP_FILTER_COUNT**: Counts number of query parameters
- **SOAP_HEADER_COUNT**: Counts number of custom headers
- **SOAP_PAYLOAD_SIZE**: Measures payload size
- **SOAP_REQUEST_DURATION**: Measures request execution time

## Troubleshooting

### "Parameter Rejected" Error
**Symptoms**: Service returns error about unsupported query parameters
**Possible Causes**:
1. Service doesn't recognize parameter names
2. Invalid parameter values
3. Parameter format issues
4. Service version doesn't support parameters

**Solution Steps**:
1. Check service documentation for supported parameters
2. Verify parameter names match service expectations
3. Validate parameter values against service requirements
4. Ensure service version supports the parameters being used
5. Test with minimal parameters first, then add complexity

### "Authentication Failed" with Headers
**Symptoms**: 401 or 403 errors despite providing authentication headers
**Possible Causes**:
1. Invalid or expired authentication token
2. Incorrect header format
3. Missing required authentication headers
4. Insufficient permissions for the operation

**Solution Steps**:
1. Verify authentication token is valid and not expired
2. Check header format matches service requirements
3. Include all required authentication headers
4. Ensure credentials have write permissions
5. Test authentication with a simpler request first

### "URL Too Long" Error
**Symptoms**: Error about URL length exceeding limits
**Possible Causes**:
1. Too many query parameters
2. Long parameter values
3. Combined URL and parameters exceed 2048 characters
4. Server has stricter URL length limits

**Solution Steps**:
1. Reduce number of query parameters
2. Use shorter parameter values where possible
3. Move some parameters to request body if service supports it
4. Consider using POST body for complex filter criteria
5. Split request into multiple smaller requests if necessary

### "Header Limit Exceeded" Error
**Symptoms**: Error about too many headers or header size limits
**Possible Causes**:
1. Too many custom headers
2. Header values are too large
3. Service has header count or size limits
4. Duplicate headers causing issues

**Solution Steps**:
1. Reduce number of custom headers to essential ones only
2. Shorten header values where possible
3. Check service documentation for header limits
4. Remove duplicate or unnecessary headers
5. Combine related headers if service supports it

### "Payload Format Error" with Headers
**Symptoms**: Service rejects payload despite correct XML structure
**Possible Causes**:
1. Content-Type header doesn't match payload format
2. Character encoding issues
3. SOAP action header missing or incorrect
4. Payload size exceeds limits

**Solution Steps**:
1. Ensure Content-Type header matches payload format
2. Verify character encoding is correct (UTF-8 recommended)
3. Include SOAPAction header for SOAP 1.1 services
4. Check payload size against service limits
5. Validate XML structure and encoding before sending

## See Also

- [Extension Configuration](/pages/ExtensionConfiguration.md) - Setup and configuration
- [Authentication](/pages/Authentication.md) - Authentication methods
- [Post](/pages/Post.md) - Basic POST operations
- [Error Reference Guide](/pages/ErrorReference.md) - Complete error reference
