# Get With Filters

## Overview

This request reads data from the specified SOAP endpoint using GET operation with query parameters for filtering results.

## Request Details

- **Area**: Read
- **Type**: QUERY_SYSTEM
- **Retry Support**: ✅ Yes (Automatic retry on transient failures)

## Input Parameters

| Parameter Name | Type | Required | Description | Example |
|----------------|------|----------|-------------|---------|
| URL | Text | Yes | The SOAP endpoint URL to retrieve data from | "https://api.example.com/soap/service" |
| QueryParameters | List Of Key-Value | Yes | Query parameters to filter the request | [{"key": "country", "value": "US"}] |

### Parameter Details

#### URL
- **Validation**: Must be a valid HTTP/HTTPS URL
- **Format**: Complete endpoint URL including protocol
- **Security**: HTTPS recommended for production use

#### QueryParameters
- **Structure**: Array of objects with "key" and "value" properties
- **Encoding**: Parameters are URL-encoded automatically
- **Validation**: Both key and value must be non-empty strings
- **Examples**:
  ```json
  [
    {"key": "filter", "value": "active"},
    {"key": "limit", "value": "100"},
    {"key": "sort", "value": "name"}
  ]
  ```

## Output Parameters

| Parameter Name | Type | Description |
|----------------|------|-------------|
| Response Info | FreeForm | Contains status information and metadata about the response |
| Response | List Of FreeForm | The actual filtered response data from the SOAP service |

## Validation Rules

| Validation | Error Message | Resolution |
|------------|---------------|------------|
| URL is empty | "URL parameter is required" | Provide a valid URL |
| Invalid URL format | "Invalid URL format provided" | Ensure URL includes protocol (http/https) |
| Empty query parameters | "QueryParameters cannot be empty" | Provide at least one key-value pair |
| Invalid parameter format | "Invalid query parameter format" | Ensure each parameter has both key and value |

## Error Handling

### Input Errors (INPUT_ERROR)
**Cause**: Invalid URL or malformed query parameters  
**Resolution**: Verify URL format and ensure query parameters follow the correct structure

### Logic Errors (LOGIC_ERROR)
**Cause**: Service rejects query parameters or filter criteria  
**Resolution**: Check service documentation for supported parameters and valid values

### System Errors (SYSTEM_ERROR)
**Cause**: Network connectivity issues or service unavailable  
**Resolution**: Check network connectivity and verify service status

### Authorization Errors
**Cause**: Authentication failure or insufficient permissions for filtered data  
**Resolution**: Verify authentication configuration and ensure proper access rights

## Usage Examples

### Example 1: Country Information with Filter

**Input**:
```
URL: "https://webservices.example.com/soap/countries"
QueryParameters: [
  {"key": "region", "value": "North America"},
  {"key": "limit", "value": "10"}
]
```

**Output**:
```json
{
  "Response Info": {
    "Status": "Success",
    "Message": "Filtered results retrieved successfully",
    "HTTP Status Code": 200
  },
  "Response": [
    {
      "CountryName": "United States",
      "Region": "North America",
      "Population": "331000000"
    },
    {
      "CountryName": "Canada", 
      "Region": "North America",
      "Population": "38000000"
    }
  ]
}
```

### Example 2: Product Search with Multiple Filters

**Input**:
```
URL: "https://api.store.com/soap/products"
QueryParameters: [
  {"key": "category", "value": "electronics"},
  {"key": "price_min", "value": "100"},
  {"key": "price_max", "value": "500"},
  {"key": "in_stock", "value": "true"}
]
```

**Output**:
```json
{
  "Response Info": {
    "Status": "Success",
    "Message": "Product search completed",
    "HTTP Status Code": 200
  },
  "Response": [
    {
      "ProductID": "12345",
      "Name": "Wireless Headphones",
      "Category": "Electronics",
      "Price": "$299.99",
      "InStock": true
    }
  ]
}
```

## Business Rules

1. **Parameter Encoding**: All query parameters are automatically URL-encoded
2. **Filter Logic**: Service determines how filters are applied (AND/OR logic)
3. **Case Sensitivity**: Parameter names and values may be case-sensitive depending on service
4. **Parameter Limits**: Some services may limit the number of query parameters

## Limitations

1. **URL Length**: Combined URL and parameters cannot exceed 2048 characters
2. **Parameter Count**: Maximum of 50 query parameters per request
3. **Value Size**: Individual parameter values limited to 1000 characters
4. **Special Characters**: Some special characters may require proper encoding

## Best Practices

### 1. **Use Descriptive Parameter Names**
Choose clear, meaningful parameter names that match service documentation.

### 2. **Validate Parameter Values**
Ensure parameter values match expected formats and constraints.

### 3. **Handle Empty Results**
Implement proper handling for cases where filters return no results.

### 4. **Document Filter Logic**
Keep track of how different parameters affect the results.

## Common Use Cases

### 1. **Data Filtering**
```
Scenario: Filter customer records by status and date range
Action: Use status and date parameters to narrow results
Result: Only matching customer records returned
```

### 2. **Pagination**
```
Scenario: Retrieve large datasets in manageable chunks
Action: Use limit and offset parameters for pagination
Result: Controlled data retrieval with better performance
```

### 3. **Search Operations**
```
Scenario: Search for specific items using multiple criteria
Action: Combine search terms with category and attribute filters
Result: Precise search results matching all criteria
```

## Related Catalog Requests

- [Get](/pages/Get.md) - Basic GET without filters
- [Get With Headers](/pages/GetWithHeaders.md) - GET with custom headers
- [Get With Filters And Headers](/pages/GetWithFiltersAndHeaders.md) - GET with both filters and headers

## Technical Implementation

### Helper Class
- **Class**: ReadAction
- **Package**: app.krista.extensions.development.api.soap.actions
- **Validation**: URL and parameter format validation
- **Service**: Delegates to ActionableImpl with query parameter processing

### Telemetry Metrics
- **SOAP_GET_FILTERED_REQUEST**: Tracks filtered GET request executions
- **SOAP_FILTER_COUNT**: Counts number of filters applied
- **SOAP_REQUEST_DURATION**: Measures request execution time

## Troubleshooting

### Invalid Parameter Error
**Cause**: Service doesn't recognize parameter names or values  
**Solution**: Check service documentation for supported parameters

### URL Too Long Error
**Cause**: Combined URL and parameters exceed length limits  
**Solution**: Reduce number of parameters or use shorter values

### No Results Returned
**Cause**: Filters are too restrictive or no matching data exists  
**Solution**: Broaden filter criteria or verify data availability

## See Also

- [Extension Configuration](/pages/ExtensionConfiguration.md) - Setup and configuration
- [Authentication](/pages/Authentication.md) - Authentication methods
- [Get](/pages/Get.md) - Basic GET operations
