# Post With Headers

## Overview

This request sends data to the SOAP server using a POST operation with custom HTTP headers for authentication, content negotiation, or additional metadata.

## Request Details

- **Area**: Write
- **Type**: CHANGE_SYSTEM
- **Retry Support**: ✅ Yes (Automatic retry on transient failures)

## Input Parameters

| Parameter Name | Type | Required | Description | Example |
|----------------|------|----------|-------------|---------|
| URL | Text | Yes | The SOAP endpoint URL to send data to | "https://api.example.com/soap/service" |
| Payload | Key-Value-File | No | The data payload to send with the request | {"key": "xml", "value": "<?xml version='1.0'?>..."} |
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
    {"key": "X-Request-ID", "value": "req-12345-67890"}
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
- **Request ID**: Unique identifier for the request (if provided)
- **Bytes Sent**: Size of the payload sent

#### Response
Contains the parsed SOAP response data:
- **XML Data**: Structured data from SOAP response
- **Response Headers**: Headers returned by the service
- **Created Resource**: Information about the created resource (if applicable)

## Usage Examples

### Example 1: Create Order with Authentication

**Input**:
```json
{
  "URL": "https://api.example.com/soap/orders",
  "Payload": {
    "key": "xml",
    "value": "<?xml version='1.0'?><soap:Envelope xmlns:soap='http://schemas.xmlsoap.org/soap/envelope/'><soap:Body><CreateOrder><customerId>12345</customerId><items><item><productId>P001</productId><quantity>2</quantity></item></items><totalAmount>199.98</totalAmount></CreateOrder></soap:Body></soap:Envelope>"
  },
  "Headers": [
    {"key": "Authorization", "value": "Bearer abc123xyz"},
    {"key": "Content-Type", "value": "application/xml"},
    {"key": "SOAPAction", "value": "http://example.com/CreateOrder"},
    {"key": "X-Tenant-ID", "value": "tenant-001"}
  ]
}
```

**Response**:
```json
{
  "Response Info": {
    "Status": "Success",
    "Message": "Order created successfully",
    "Execution Time": "342ms",
    "HTTP Status Code": 201,
    "Request ID": "req-12345-67890",
    "Bytes Sent": 512
  },
  "Response": [
    {
      "orderId": "ORD-2025-001",
      "status": "created",
      "customerId": "12345",
      "totalAmount": 199.98,
      "createdAt": "2025-11-28T14:30:00Z"
    }
  ]
}
```

### Example 2: Submit Data with API Key

**Input**:
```json
{
  "URL": "https://api.example.com/soap/submit",
  "Payload": {
    "key": "json",
    "value": "{\"action\": \"create\", \"data\": {\"name\": \"John Doe\", \"email\": \"john@example.com\"}}"
  },
  "Headers": [
    {"key": "X-API-Key", "value": "sk-1234567890abcdef"},
    {"key": "Content-Type", "value": "application/json"},
    {"key": "Accept", "value": "application/json"}
  ]
}
```

### Example 3: SOAP Request with Custom Headers

**Input**:
```json
{
  "URL": "https://webservices.example.com/soap/v2/service",
  "Payload": {
    "key": "soap",
    "value": "<?xml version='1.0'?><soapenv:Envelope xmlns:soapenv='http://schemas.xmlsoap.org/soap/envelope/' xmlns:web='http://webservices.example.com'><soapenv:Header/><soapenv:Body><web:ProcessRequest><web:requestId>REQ-001</web:requestId><web:data>Sample Data</web:data></web:ProcessRequest></soapenv:Body></soapenv:Envelope>"
  },
  "Headers": [
    {"key": "Authorization", "value": "Basic dXNlcm5hbWU6cGFzc3dvcmQ="},
    {"key": "SOAPAction", "value": "http://webservices.example.com/ProcessRequest"},
    {"key": "Content-Type", "value": "text/xml; charset=utf-8"}
  ]
}
```

## Error Handling

### Common Errors

| Error Code | Description | Resolution |
|------------|-------------|------------|
| 400 | Bad request - Invalid payload | Validate XML/JSON syntax |
| 401 | Unauthorized - Invalid credentials | Check Authorization header |
| 403 | Forbidden - Insufficient permissions | Verify API key or token permissions |
| 404 | Endpoint not found | Verify URL is correct |
| 415 | Unsupported media type | Check Content-Type header |
| 422 | Unprocessable entity | Validate payload structure |
| 500 | Internal server error | Contact service provider |

### Error Response Example

```json
{
  "Response Info": {
    "Status": "Error",
    "Message": "Authentication failed: Invalid bearer token",
    "HTTP Status Code": 401,
    "Error Code": "INVALID_TOKEN"
  }
}
```

## Best Practices

### Header Management
1. **Secure Credentials**: Never log or expose authentication headers
2. **Token Refresh**: Implement token refresh logic for expired tokens
3. **Header Validation**: Validate header values before sending
4. **Standard Headers**: Use standard HTTP headers when available
5. **SOAPAction**: Always include SOAPAction header for SOAP 1.1 services

### Payload Optimization
1. **Minimize Size**: Send only necessary data
2. **Compression**: Use gzip compression for large payloads
3. **Validation**: Validate payload before sending
4. **Encoding**: Use proper character encoding (UTF-8 recommended)

### Security
1. **HTTPS Only**: Always use HTTPS for requests with sensitive data
2. **Credential Storage**: Store credentials securely (environment variables, secrets manager)
3. **Request Signing**: Implement request signing for additional security
4. **Rate Limiting**: Respect API rate limits

### Error Handling
1. **Retry Logic**: Implement exponential backoff for transient failures
2. **Timeout**: Set appropriate timeout values
3. **Logging**: Log request/response for debugging (exclude sensitive data)
4. **Validation**: Validate responses before processing

## Header Reference

### Authentication Headers

#### Bearer Token
```json
{"key": "Authorization", "value": "Bearer <token>"}
```

#### Basic Authentication
```json
{"key": "Authorization", "value": "Basic <base64(username:password)>"}
```

#### API Key
```json
{"key": "X-API-Key", "value": "<api-key>"}
```

### Content Headers

#### XML Content
```json
{"key": "Content-Type", "value": "application/xml; charset=utf-8"}
```

#### JSON Content
```json
{"key": "Content-Type", "value": "application/json"}
```

#### SOAP Content
```json
{"key": "Content-Type", "value": "text/xml; charset=utf-8"}
```

### SOAP-Specific Headers

#### SOAPAction (SOAP 1.1)
```json
{"key": "SOAPAction", "value": "http://example.com/ActionName"}
```

#### SOAP 1.2 Content-Type
```json
{"key": "Content-Type", "value": "application/soap+xml; charset=utf-8; action=\"http://example.com/ActionName\""}
```

## Related Operations

- [Post](/pages/Post.md) - Simple POST without headers
- [Post With Filter](/pages/PostWithFilter.md) - POST with filters
- [Post With Filter And Header](/pages/PostWithFilterAndHeader.md) - POST with both filters and headers
- [Get Post Request Response As File](/pages/GetPostRequestResponseAsFile.md) - POST with file response

## Troubleshooting

### Authentication Failures
**Symptom**: 401 or 403 errors  
**Causes**:
- Invalid or expired token
- Missing Authorization header
- Incorrect authentication scheme
- Insufficient permissions

**Solutions**:
- Verify token is valid and not expired
- Include proper Authorization header
- Use correct authentication scheme (Bearer, Basic, etc.)
- Check API key or token permissions

### Content Type Errors
**Symptom**: 415 Unsupported Media Type  
**Causes**:
- Missing Content-Type header
- Incorrect Content-Type value
- Mismatch between Content-Type and payload

**Solutions**:
- Include Content-Type header
- Use correct MIME type for payload
- Ensure payload matches declared Content-Type

### SOAPAction Issues
**Symptom**: SOAP request fails or returns error  
**Causes**:
- Missing SOAPAction header
- Incorrect SOAPAction value
- Wrong SOAP version

**Solutions**:
- Include SOAPAction header for SOAP 1.1
- Verify SOAPAction matches service definition
- Use correct Content-Type for SOAP version

## See Also

- [Extension Configuration](/pages/ExtensionConfiguration.md)
- [Authentication](/pages/Authentication.md)
- [Error Reference Guide](/pages/ErrorReference.md)

