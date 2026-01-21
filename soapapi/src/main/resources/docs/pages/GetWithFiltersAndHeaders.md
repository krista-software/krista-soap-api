# Get With Filters And Headers

## Overview

This request reads data from the specified SOAP endpoint using filters to refine the query and custom headers for authentication or additional metadata.

## Request Details

- **Area**: Read
- **Type**: QUERY_SYSTEM
- **Retry Support**: ✅ Yes (Automatic retry on transient failures)

## Input Parameters

| Parameter Name | Type | Required | Description | Example |
|----------------|------|----------|-------------|---------|
| URL | Text | Yes | The SOAP endpoint URL to retrieve data from | "https://api.example.com/soap/service" |
| Filters | List Of FreeForm | No | Query filters to refine the data retrieval | [{"field": "status", "operator": "equals", "value": "active"}] |
| Headers | List Of FreeForm | No | Custom HTTP headers to include in the request | [{"key": "Authorization", "value": "Bearer token123"}] |

### Parameter Details

#### URL
- **Validation**: Must be a valid HTTP/HTTPS URL
- **Format**: Complete endpoint URL including protocol
- **Security**: HTTPS recommended for production use
- **Examples**: 
  - `https://webservices.example.com/soap/v1/data`
  - `http://localhost:8080/soap/service`

#### Filters
- **Structure**: Array of filter objects
- **Filter Object Properties**:
  - `field`: The field name to filter on
  - `operator`: Comparison operator (equals, contains, greaterThan, lessThan, etc.)
  - `value`: The value to compare against
- **Supported Operators**:
  - `equals` - Exact match
  - `notEquals` - Not equal to
  - `contains` - Contains substring
  - `startsWith` - Starts with value
  - `endsWith` - Ends with value
  - `greaterThan` - Greater than (numeric/date)
  - `lessThan` - Less than (numeric/date)
  - `in` - Value in list
- **Examples**:
  ```json
  [
    {"field": "status", "operator": "equals", "value": "active"},
    {"field": "createdDate", "operator": "greaterThan", "value": "2025-01-01"}
  ]
  ```

#### Headers
- **Structure**: Array of header objects
- **Header Object Properties**:
  - `key`: Header name
  - `value`: Header value
- **Common Headers**:
  - `Authorization`: Authentication token
  - `Content-Type`: Request content type
  - `Accept`: Expected response format
  - `X-API-Key`: API key for authentication
  - `User-Agent`: Client identification
- **Examples**:
  ```json
  [
    {"key": "Authorization", "value": "Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."},
    {"key": "X-API-Key", "value": "your-api-key-here"},
    {"key": "Accept", "value": "application/xml"}
  ]
  ```

## Output Parameters

| Parameter Name | Type | Description |
|----------------|------|-------------|
| Response Info | FreeForm | Contains status information and metadata about the response |
| Response | List Of FreeForm | The actual filtered response data from the SOAP service |

### Response Structure

#### Response Info
Contains metadata about the request execution:
- **Status**: Success/failure indicator
- **Message**: Descriptive message about the operation
- **Execution Time**: Time taken to complete the request
- **HTTP Status Code**: HTTP response code from the service
- **Filters Applied**: Summary of filters used
- **Headers Sent**: List of headers included in the request
- **Records Returned**: Number of records matching the filters

#### Response
Contains the parsed and filtered SOAP response data:
- **XML Data**: Structured data from SOAP response matching the filters
- **Headers**: Response headers from the service
- **Metadata**: Additional information about the filtered results

## Usage Examples

### Example 1: Get Active Users with Authentication

**Input**:
```json
{
  "URL": "https://api.example.com/soap/users",
  "Filters": [
    {"field": "status", "operator": "equals", "value": "active"},
    {"field": "role", "operator": "in", "value": ["admin", "user"]}
  ],
  "Headers": [
    {"key": "Authorization", "value": "Bearer token123"},
    {"key": "X-Tenant-ID", "value": "tenant-001"}
  ]
}
```

**Response**:
```json
{
  "Response Info": {
    "Status": "Success",
    "Message": "Retrieved 15 active users",
    "Execution Time": "245ms",
    "HTTP Status Code": 200,
    "Filters Applied": 2,
    "Records Returned": 15
  },
  "Response": [
    {
      "userId": "user001",
      "name": "John Doe",
      "status": "active",
      "role": "admin"
    },
    {
      "userId": "user002",
      "name": "Jane Smith",
      "status": "active",
      "role": "user"
    }
  ]
}
```

### Example 2: Get Recent Orders with Custom Headers

**Input**:
```json
{
  "URL": "https://api.example.com/soap/orders",
  "Filters": [
    {"field": "orderDate", "operator": "greaterThan", "value": "2025-11-01"},
    {"field": "status", "operator": "notEquals", "value": "cancelled"}
  ],
  "Headers": [
    {"key": "Authorization", "value": "Bearer xyz789"},
    {"key": "X-API-Version", "value": "2.0"}
  ]
}
```

## Error Handling

### Common Errors

| Error Code | Description | Resolution |
|------------|-------------|------------|
| 400 | Invalid filter syntax | Check filter structure and operators |
| 401 | Authentication failed | Verify Authorization header value |
| 403 | Insufficient permissions | Check user permissions for filtered data |
| 404 | Endpoint not found | Verify URL is correct |
| 422 | Invalid filter field | Ensure filter fields exist in the data model |
| 500 | Server error | Contact service provider |

### Error Response Example

```json
{
  "Response Info": {
    "Status": "Error",
    "Message": "Invalid filter operator 'invalidOp' for field 'status'",
    "HTTP Status Code": 422,
    "Error Code": "INVALID_FILTER_OPERATOR"
  }
}
```

## Best Practices

### Filter Optimization
1. **Use Specific Filters**: Apply filters that significantly reduce the result set
2. **Index-Friendly Fields**: Filter on indexed fields when possible
3. **Limit Results**: Combine with pagination for large datasets
4. **Avoid Wildcards**: Use exact matches when possible for better performance

### Header Management
1. **Secure Credentials**: Never log or expose authentication headers
2. **Token Refresh**: Implement token refresh logic for expired tokens
3. **Header Validation**: Validate header values before sending
4. **Standard Headers**: Use standard HTTP headers when available

### Performance Tips
1. **Minimize Filters**: Use only necessary filters to reduce processing overhead
2. **Cache Results**: Cache frequently accessed filtered data
3. **Batch Requests**: Combine multiple filter criteria in a single request
4. **Monitor Performance**: Track execution time and optimize slow queries

## Security Considerations

### Authentication
- Always use HTTPS for requests with authentication headers
- Rotate API keys and tokens regularly
- Use environment variables for sensitive header values
- Implement proper error handling to avoid exposing credentials

### Data Access
- Apply filters to limit data exposure
- Validate filter inputs to prevent injection attacks
- Use least-privilege access for API credentials
- Audit filter usage for compliance requirements

## Related Operations

- [Get](/pages/Get.md) - Simple GET without filters or headers
- [Get With Filters](/pages/GetWithFilters.md) - GET with filters only
- [Get With Headers](/pages/GetWithHeaders.md) - GET with headers only
- [Get Response As File](/pages/GetResponseAsFile.md) - GET with file download

## Troubleshooting

### Filters Not Working
**Symptom**: Results not filtered as expected  
**Causes**:
- Incorrect field names
- Wrong operator for data type
- Case sensitivity issues
- Invalid filter values

**Solutions**:
- Verify field names match the data model
- Use appropriate operators for data types
- Check case sensitivity requirements
- Validate filter values against expected format

### Header Issues
**Symptom**: Authentication or header-related errors  
**Causes**:
- Missing required headers
- Invalid header format
- Expired authentication tokens
- Incorrect header values

**Solutions**:
- Include all required headers
- Follow header format specifications
- Refresh expired tokens
- Validate header values before sending

## See Also

- [Extension Configuration](/pages/ExtensionConfiguration.md)
- [Authentication](/pages/Authentication.md)
- [Error Reference Guide](/pages/ErrorReference.md)

