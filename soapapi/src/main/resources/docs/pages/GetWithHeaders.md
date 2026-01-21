# Get With Headers

## Overview

This request reads data from the specified SOAP endpoint using GET operation with custom headers for authentication or service-specific requirements.

## Request Details

- **Area**: Read
- **Type**: QUERY_SYSTEM
- **Retry Support**: ✅ Yes (Automatic retry on transient failures)

## Input Parameters

| Parameter Name | Type | Required | Description | Example |
|----------------|------|----------|-------------|---------|
| URL | Text | Yes | The SOAP endpoint URL to retrieve data from | "https://api.example.com/soap/service" |
| Headers | List Of Key-Value | Yes | Custom headers to include with the request | [{"key": "Authorization", "value": "Bearer token123"}] |

### Parameter Details

#### URL
- **Validation**: Must be a valid HTTP/HTTPS URL
- **Format**: Complete endpoint URL including protocol
- **Security**: HTTPS recommended for production use

#### Headers
- **Structure**: Array of objects with "key" and "value" properties
- **Common Headers**: Authorization, Content-Type, SOAPAction, X-API-Key
- **Validation**: Both key and value must be non-empty strings
- **Examples**:
  ```json
  [
    {"key": "Authorization", "value": "Bearer eyJhbGciOiJIUzI1NiIs..."},
    {"key": "SOAPAction", "value": "http://example.com/GetData"},
    {"key": "X-API-Key", "value": "your-api-key-here"}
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
| Empty headers | "Headers cannot be empty" | Provide at least one header key-value pair |
| Invalid header format | "Invalid header format" | Ensure each header has both key and value |

## Error Handling

### Input Errors (INPUT_ERROR)
**Cause**: Invalid URL or malformed header structure  
**Resolution**: Verify URL format and ensure headers follow the correct structure

### Logic Errors (LOGIC_ERROR)
**Cause**: Service rejects custom headers or authentication fails  
**Resolution**: Check service documentation for required headers and valid authentication

### System Errors (SYSTEM_ERROR)
**Cause**: Network connectivity issues or service unavailable  
**Resolution**: Check network connectivity and verify service status

### Authorization Errors
**Cause**: Invalid authentication headers or insufficient permissions  
**Resolution**: Verify authentication credentials and ensure proper header format

## Usage Examples

### Example 1: API Key Authentication

**Input**:
```
URL: "https://api.weather.com/soap/current"
Headers: [
  {"key": "X-API-Key", "value": "your-weather-api-key"},
  {"key": "Content-Type", "value": "text/xml; charset=utf-8"}
]
```

**Output**:
```json
{
  "Response Info": {
    "Status": "Success",
    "Message": "Weather data retrieved with API key",
    "HTTP Status Code": 200
  },
  "Response": [
    {
      "Temperature": "72°F",
      "Humidity": "65%",
      "Location": "New York, NY"
    }
  ]
}
```

### Example 2: Bearer Token Authentication

**Input**:
```
URL: "https://api.crm.com/soap/customers"
Headers: [
  {"key": "Authorization", "value": "Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."},
  {"key": "SOAPAction", "value": "http://crm.com/GetCustomers"},
  {"key": "Accept", "value": "text/xml"}
]
```

**Output**:
```json
{
  "Response Info": {
    "Status": "Success",
    "Message": "Customer data retrieved successfully",
    "HTTP Status Code": 200
  },
  "Response": [
    {
      "CustomerID": "12345",
      "Name": "John Doe",
      "Email": "john@example.com"
    }
  ]
}
```

### Example 3: Custom Service Headers

**Input**:
```
URL: "https://enterprise.example.com/soap/data"
Headers: [
  {"key": "X-Client-ID", "value": "client-12345"},
  {"key": "X-Request-ID", "value": "req-67890"},
  {"key": "User-Agent", "value": "Krista-SOAP-Extension/2.0.2"}
]
```

**Output**:
```json
{
  "Response Info": {
    "Status": "Success",
    "Message": "Enterprise data retrieved",
    "HTTP Status Code": 200
  },
  "Response": [
    {
      "DataSet": "ProductCatalog",
      "Records": 150,
      "LastUpdated": "2024-11-27T10:30:00Z"
    }
  ]
}
```

## Business Rules

1. **Header Priority**: Custom headers override extension-level authentication
2. **Case Sensitivity**: Header names are case-insensitive per HTTP standards
3. **Authentication Precedence**: Headers take priority over extension configuration
4. **Content-Type**: Automatically set to text/xml if not specified

## Limitations

1. **Header Count**: Maximum of 50 custom headers per request
2. **Header Size**: Individual header values limited to 8KB
3. **Reserved Headers**: Some headers may be overridden by the system
4. **Authentication Conflict**: Cannot mix extension auth with Authorization headers

## Best Practices

### 1. **Use Standard Header Names**
Follow HTTP standards for common headers like Authorization, Content-Type, Accept.

### 2. **Secure Sensitive Headers**
Never log or expose authentication tokens in error messages or logs.

### 3. **Document Required Headers**
Keep track of which headers are required for each service endpoint.

### 4. **Handle Authentication Expiry**
Implement proper handling for token expiration and renewal.

## Common Use Cases

### 1. **Service-Specific Authentication**
```
Scenario: Service requires custom authentication headers
Action: Add X-API-Key or custom auth headers
Result: Authenticated access to protected resources
```

### 2. **Request Tracking**
```
Scenario: Need to track requests across systems
Action: Add X-Request-ID or correlation headers
Result: Improved debugging and request tracing
```

### 3. **Content Negotiation**
```
Scenario: Service supports multiple response formats
Action: Add Accept headers to specify desired format
Result: Receive responses in preferred format
```

## Related Catalog Requests

- [Get](/pages/Get.md) - Basic GET without headers
- [Get With Filters](/pages/GetWithFilters.md) - GET with query parameters
- [Get With Filters And Headers](/pages/GetWithFiltersAndHeaders.md) - GET with both filters and headers

## Technical Implementation

### Helper Class
- **Class**: ReadAction
- **Package**: app.krista.extensions.development.api.soap.actions
- **Validation**: URL and header format validation
- **Service**: Delegates to ActionableImpl with custom header processing

### Telemetry Metrics
- **SOAP_GET_HEADERS_REQUEST**: Tracks GET requests with custom headers
- **SOAP_HEADER_COUNT**: Counts number of custom headers
- **SOAP_REQUEST_DURATION**: Measures request execution time

## Troubleshooting

### Authentication Header Error
**Cause**: Invalid or malformed Authorization header  
**Solution**: Verify token format and ensure proper Bearer/API-Key prefix

### Header Rejected Error
**Cause**: Service doesn't accept custom headers  
**Solution**: Check service documentation for supported headers

### Conflicting Authentication Error
**Cause**: Both extension auth and Authorization header provided  
**Solution**: Use either extension configuration OR custom headers, not both

## See Also

- [Extension Configuration](/pages/ExtensionConfiguration.md) - Setup and configuration
- [Authentication](/pages/Authentication.md) - Authentication methods
- [Get](/pages/Get.md) - Basic GET operations
