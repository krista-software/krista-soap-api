# Get

## Overview

This request reads data from the specified SOAP endpoint using a simple GET operation.

## Request Details

- **Area**: Read
- **Type**: QUERY_SYSTEM
- **Retry Support**: ✅ Yes (Automatic retry on transient failures)

## Input Parameters

| Parameter Name | Type | Required | Description | Example |
|----------------|------|----------|-------------|---------|
| URL | Text | Yes | The SOAP endpoint URL to retrieve data from | "https://api.example.com/soap/service" |

### Parameter Details

#### URL
- **Validation**: Must be a valid HTTP/HTTPS URL
- **Format**: Complete endpoint URL including protocol
- **Security**: HTTPS recommended for production use
- **Examples**: 
  - `https://webservices.example.com/soap/v1/data`
  - `http://localhost:8080/soap/service`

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

#### Response
Contains the parsed SOAP response data:
- **XML Data**: Structured data from SOAP response
- **Headers**: Response headers from the service
- **Raw Content**: Original response content if needed

## Validation Rules

| Validation | Error Message | Resolution |
|------------|---------------|------------|
| URL is empty | "URL parameter is required" | Provide a valid URL |
| Invalid URL format | "Invalid URL format provided" | Ensure URL includes protocol (http/https) |
| Unreachable endpoint | "Unable to connect to the specified URL" | Verify URL is accessible and service is running |

## Error Handling

### Input Errors (INPUT_ERROR)
**Common Messages**:
- "URL is required. Please provide a valid URL for the SOAP service endpoint."
- "Invalid URL format. Please ensure the URL starts with 'http://' or 'https://' and is properly formatted."

**Cause**: Invalid or missing URL parameter
**Resolution**:
1. Ensure URL is provided and not empty
2. Verify URL format: `https://api.example.com/soap/service`
3. Check that URL includes protocol (http:// or https://)

### Logic Errors (LOGIC_ERROR)
**Common Messages**:
- "The service returned an empty response. This may be normal for some operations or indicate the requested data was not found."

**Cause**: Service business logic rejects the request or no data found
**Resolution**:
1. Verify the service endpoint is correct
2. Check if the requested data exists
3. Review service documentation for expected behavior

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

**Cause**: Authentication failure or missing configuration
**Resolution**:
1. Configure authentication in Extension Configuration tab
2. Verify credentials are correct
3. Ensure proper access permissions for the service

## Usage Examples

### Example 1: Basic SOAP Service Call

**Input**:
```
URL: "https://webservices.example.com/soap/countryinfo"
```

**Output**:
```json
{
  "Response Info": {
    "Status": "Success",
    "Message": "Request completed successfully",
    "HTTP Status Code": 200
  },
  "Response": [
    {
      "CountryName": "United States",
      "CountryCode": "US",
      "Capital": "Washington, D.C."
    }
  ]
}
```

### Example 2: Weather Service Query

**Input**:
```
URL: "https://api.weather.com/soap/current"
```

**Output**:
```json
{
  "Response Info": {
    "Status": "Success", 
    "Message": "Weather data retrieved",
    "HTTP Status Code": 200
  },
  "Response": [
    {
      "Temperature": "72°F",
      "Humidity": "65%",
      "Conditions": "Partly Cloudy"
    }
  ]
}
```

## Business Rules

1. **URL Accessibility**: The specified URL must be accessible from the Krista environment
2. **Response Format**: Service must return valid XML/SOAP response format
3. **Timeout Handling**: Requests timeout after 30 seconds by default
4. **Authentication**: Uses configured extension authentication or no authentication

## Limitations

1. **Response Size**: Large responses (>10MB) may cause performance issues
2. **Timeout**: Maximum request timeout is 30 seconds
3. **Protocol Support**: Only HTTP and HTTPS protocols are supported
4. **Authentication**: Limited to Basic Auth and Token-Based Auth methods

## Best Practices

### 1. **Use HTTPS When Possible**
Always prefer HTTPS endpoints for secure communication and data protection.

### 2. **Handle Timeouts Gracefully**
Implement proper error handling for timeout scenarios in your workflows.

### 3. **Monitor Response Sizes**
Be aware of response sizes to avoid performance issues with large datasets.

### 4. **Validate Endpoints**
Test endpoints manually before using them in production workflows.

## Common Use Cases

### 1. **Data Retrieval**
```
Scenario: Retrieve customer information from CRM system
Action: Call GET with customer service endpoint
Result: Customer data returned in structured format
```

### 2. **Status Checking**
```
Scenario: Check service health or system status
Action: Call GET with health check endpoint  
Result: Service status and availability information
```

### 3. **Configuration Retrieval**
```
Scenario: Get system configuration or settings
Action: Call GET with configuration endpoint
Result: Current system settings and parameters
```

## Related Catalog Requests

- [Get With Filters](/pages/GetWithFilters.md) - GET with query parameters
- [Get With Headers](/pages/GetWithHeaders.md) - GET with custom headers
- [Get With Filters And Headers](/pages/GetWithFiltersAndHeaders.md) - GET with both filters and headers

## Technical Implementation

### Helper Class
- **Class**: ReadAction
- **Package**: app.krista.extensions.development.api.soap.actions
- **Validation**: URL format validation and accessibility check
- **Service**: Delegates to ActionableImpl for HTTP request execution

### Telemetry Metrics
- **SOAP_GET_REQUEST**: Tracks GET request executions
- **SOAP_REQUEST_DURATION**: Measures request execution time
- **SOAP_REQUEST_SUCCESS**: Counts successful requests
- **SOAP_REQUEST_FAILURE**: Counts failed requests

## Troubleshooting

### "Unable to connect to the SOAP service"
**Symptoms**: Connection error when making requests
**Possible Causes**:
1. Service is not running
2. Incorrect URL
3. Network connectivity issues
4. Firewall blocking the connection

**Solution Steps**:
1. Verify the service URL is correct and accessible
2. Test the URL in a web browser or curl command
3. Check if the service is running and responding
4. Verify network connectivity and firewall settings
5. Ensure the service port is open and accessible

### "The request took too long to complete"
**Symptoms**: Timeout error after waiting for response
**Possible Causes**:
1. Service is overloaded or slow
2. Network latency issues
3. Large response data
4. Service processing delays

**Solution Steps**:
1. Wait a few moments and try again
2. Check service status and performance
3. Verify network connection stability
4. Contact service administrator if timeouts persist
5. Consider if the request is appropriate for the service

### "Authentication configuration not found"
**Symptoms**: Authentication error when making requests
**Possible Causes**:
1. No authentication configured in Extension Configuration
2. Authentication settings were cleared
3. Extension configuration not saved properly

**Solution Steps**:
1. Go to Extension Configuration tab
2. Configure appropriate authentication method (Basic Auth or Token)
3. Test the connection to verify authentication works
4. Save the configuration before making requests

### "Invalid URL format"
**Symptoms**: Error when entering service URL
**Possible Causes**:
1. Missing protocol (http:// or https://)
2. Malformed URL structure
3. Special characters not properly encoded

**Solution Steps**:
1. Ensure URL starts with `http://` or `https://`
2. Verify URL structure: `https://domain.com/path/to/service`
3. Remove any extra spaces or invalid characters
4. Test URL accessibility outside of the extension

### "The service returned an empty response"
**Symptoms**: No data returned from successful request
**Possible Causes**:
1. No data available for the request
2. Service returned empty result set
3. Normal behavior for some operations

**Solution Steps**:
1. Verify this is expected behavior for the operation
2. Check if data exists for the requested parameters
3. Review service documentation for expected responses
4. Try with different parameters if appropriate

## See Also

- [Extension Configuration](/pages/ExtensionConfiguration.md) - Setup authentication
- [Authentication](/pages/Authentication.md) - Authentication methods
- [Get With Filters](/pages/GetWithFilters.md) - Adding query parameters
