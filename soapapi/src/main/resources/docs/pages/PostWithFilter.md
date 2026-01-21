# Post With Filter

## Overview

This request sends data to the SOAP server using POST operation with query parameters for filtering and XML payload support.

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

### Parameter Details

#### URL
- **Validation**: Must be a valid HTTP/HTTPS URL
- **Format**: Complete endpoint URL including protocol
- **Security**: HTTPS recommended for production use

#### Payload
- **Structure**: Object with key, value, and optional file properties
- **Key Options**: "xml" (default), "json", "text"
- **Value**: The actual payload content (XML, JSON, or text)
- **File**: Optional file upload (alternative to value)

#### QueryParameters
- **Structure**: Array of objects with "key" and "value" properties
- **Encoding**: Parameters are URL-encoded automatically
- **Common Uses**: API versioning, operation modes, format specifications
- **Examples**:
  ```json
  [
    {"key": "version", "value": "2.0"},
    {"key": "format", "value": "xml"},
    {"key": "validate", "value": "true"}
  ]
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
| Invalid parameter format | "Invalid query parameter format" | Ensure each parameter has both key and value |

## Error Handling

### Input Errors (INPUT_ERROR)
**Cause**: Invalid URL, malformed payload, or incorrect query parameters  
**Resolution**: Verify all input parameters follow the correct format and structure

### Logic Errors (LOGIC_ERROR)
**Cause**: Service rejects payload content or query parameters  
**Resolution**: Check service documentation for supported parameters and payload formats

### System Errors (SYSTEM_ERROR)
**Cause**: Network connectivity issues, service unavailable, or timeout  
**Resolution**: Check network connectivity and verify service status

### Authorization Errors
**Cause**: Authentication failure or insufficient permissions for write operations  
**Resolution**: Verify authentication configuration and ensure proper write access

## Usage Examples

### Example 1: Create Customer with Version Parameter

**Input**:
```
URL: "https://api.crm.com/soap/customers"
QueryParameters: [
  {"key": "version", "value": "2.0"},
  {"key": "validate", "value": "true"}
]
Payload: {
  "key": "xml",
  "value": "<?xml version='1.0'?><soap:Envelope><soap:Body><CreateCustomer><Name>Jane Smith</Name><Email>jane@example.com</Email></CreateCustomer></soap:Body></soap:Envelope>"
}
```

**Output**:
```json
{
  "Response Info": {
    "Status": "Success",
    "Message": "Customer created with validation",
    "HTTP Status Code": 201
  },
  "Response": [
    {
      "CustomerID": "67890",
      "Name": "Jane Smith",
      "Email": "jane@example.com",
      "ValidationStatus": "Passed"
    }
  ]
}
```

### Example 2: Submit Order with Processing Options

**Input**:
```
URL: "https://api.orders.com/soap/submit"
QueryParameters: [
  {"key": "priority", "value": "high"},
  {"key": "notify", "value": "email"},
  {"key": "async", "value": "false"}
]
Payload: {
  "key": "xml",
  "value": "<?xml version='1.0'?><soap:Envelope><soap:Body><SubmitOrder><OrderID>ORD-12345</OrderID><Items>...</Items></SubmitOrder></soap:Body></soap:Envelope>"
}
```

**Output**:
```json
{
  "Response Info": {
    "Status": "Success",
    "Message": "Order submitted with high priority",
    "HTTP Status Code": 200
  },
  "Response": [
    {
      "OrderID": "ORD-12345",
      "Status": "Processing",
      "Priority": "High",
      "EstimatedCompletion": "2024-11-27T15:30:00Z"
    }
  ]
}
```

### Example 3: Document Upload with Metadata

**Input**:
```
URL: "https://api.docs.com/soap/upload"
QueryParameters: [
  {"key": "category", "value": "contracts"},
  {"key": "auto_index", "value": "true"},
  {"key": "retention", "value": "7years"}
]
Payload: {
  "key": "xml",
  "file": [uploaded_document_file]
}
```

**Output**:
```json
{
  "Response Info": {
    "Status": "Success",
    "Message": "Document uploaded and indexed",
    "HTTP Status Code": 201
  },
  "Response": [
    {
      "DocumentID": "DOC-98765",
      "Category": "Contracts",
      "IndexStatus": "Completed",
      "RetentionPolicy": "7 Years"
    }
  ]
}
```

## Business Rules

1. **Parameter Encoding**: Query parameters are automatically URL-encoded
2. **Payload Priority**: File takes precedence over value if both are provided
3. **Content Type**: Determined by payload key (xml = text/xml, json = application/json)
4. **Parameter Limits**: Maximum 50 query parameters per request

## Limitations

1. **URL Length**: Combined URL and parameters cannot exceed 2048 characters
2. **Payload Size**: Maximum payload size is 10MB
3. **Parameter Count**: Maximum of 50 query parameters per request
4. **Timeout**: Maximum request timeout is 30 seconds

## Best Practices

### 1. **Use Meaningful Parameter Names**
Choose descriptive parameter names that clearly indicate their purpose.

### 2. **Validate Parameters Before Sending**
Ensure parameter values match service expectations and constraints.

### 3. **Handle Large Payloads Efficiently**
Consider compression or chunking for large XML documents.

### 4. **Monitor Response Times**
Track performance impact of additional query parameters.

## Common Use Cases

### 1. **API Versioning**
```
Scenario: Service supports multiple API versions
Action: Add version parameter to specify API version
Result: Request processed using correct API version
```

### 2. **Processing Options**
```
Scenario: Control how service processes the request
Action: Add parameters for validation, priority, async processing
Result: Request handled according to specified options
```

### 3. **Metadata Specification**
```
Scenario: Provide additional context for data processing
Action: Add parameters for categorization, indexing, retention
Result: Data processed with appropriate metadata handling
```

## Related Catalog Requests

- [Post](/pages/Post.md) - Basic POST without filters
- [Post With Headers](/pages/PostWithHeaders.md) - POST with custom headers
- [Post With Filter And Header](/pages/PostWithFilterAndHeader.md) - POST with both filters and headers

## Technical Implementation

### Helper Class
- **Class**: WriteAction
- **Package**: app.krista.extensions.development.api.soap.actions
- **Validation**: URL, payload, and parameter format validation
- **Service**: Delegates to ActionableImpl with query parameter processing

### Telemetry Metrics
- **SOAP_POST_FILTERED_REQUEST**: Tracks POST requests with query parameters
- **SOAP_FILTER_COUNT**: Counts number of query parameters
- **SOAP_PAYLOAD_SIZE**: Measures payload size

## Troubleshooting

### Parameter Rejected Error
**Cause**: Service doesn't recognize query parameter names  
**Solution**: Check service documentation for supported parameters

### URL Too Long Error
**Cause**: Combined URL and parameters exceed length limits  
**Solution**: Reduce number of parameters or use shorter values

### Payload Format Error
**Cause**: Invalid XML structure or encoding issues  
**Solution**: Validate XML syntax and ensure proper encoding

## See Also

- [Extension Configuration](/pages/ExtensionConfiguration.md) - Setup and configuration
- [Authentication](/pages/Authentication.md) - Authentication methods
- [Post](/pages/Post.md) - Basic POST operations
