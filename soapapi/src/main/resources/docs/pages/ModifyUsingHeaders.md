# Modify Using Headers

## Overview

This request updates or modifies existing data on the SOAP server using PUT/PATCH operations with custom HTTP headers for authentication, content negotiation, or additional metadata.

## Request Details

- **Area**: Update
- **Type**: CHANGE_SYSTEM
- **Retry Support**: ✅ Yes (Automatic retry on transient failures)

## Input Parameters

| Parameter Name | Type | Required | Description | Example |
|----------------|------|----------|-------------|---------|
| URL | Text | Yes | The SOAP endpoint URL to modify data | "https://api.example.com/soap/customers/12345" |
| Payload | Key-Value-File | No | The data payload containing update information | {"key": "xml", "value": "<?xml version='1.0'?>..."} |
| Headers | List Of FreeForm | No | Custom HTTP headers to include in the request | [{"key": "Authorization", "value": "Bearer token123"}] |

### Parameter Details

#### URL
- **Validation**: Must be a valid HTTP/HTTPS URL
- **Format**: Complete endpoint URL including protocol and resource identifier
- **Security**: HTTPS recommended for production use
- **Resource Identification**: URL should include the specific resource to modify
- **Examples**:
  - `https://api.crm.com/soap/customers/12345`
  - `https://webservices.example.com/soap/orders/ORD-001`
  - `https://api.inventory.com/soap/products/P-12345`

#### Payload
- **Structure**: Object with key, value, and optional file properties
- **Key Options**: 
  - "xml" (default) - XML content type
  - "json" - JSON content type
  - "text" - Plain text content type
  - "soap" - SOAP envelope
- **Value**: The actual payload content containing update data
- **File**: Optional file upload for bulk updates or document replacement
- **Update Types**: 
  - Full replacement (PUT) - Complete resource update
  - Partial update (PATCH) - Specific field modifications
- **Examples**:
  ```json
  {
    "key": "xml",
    "value": "<?xml version='1.0' encoding='utf-8'?><soap:Envelope xmlns:soap='http://schemas.xmlsoap.org/soap/envelope/'><soap:Body><UpdateCustomer><CustomerID>12345</CustomerID><Name>John Smith</Name><Email>john.smith@example.com</Email><Phone>555-0199</Phone><Status>active</Status></UpdateCustomer></soap:Body></soap:Envelope>",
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
  - `If-Match`: ETag for optimistic locking
  - `If-Unmodified-Since`: Conditional update based on modification time
  - `X-Request-ID`: Unique request identifier for tracking
  - `X-User-ID`: User identification for audit trails
- **Examples**:
  ```json
  [
    {"key": "Authorization", "value": "Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."},
    {"key": "Content-Type", "value": "application/xml; charset=utf-8"},
    {"key": "SOAPAction", "value": "http://example.com/UpdateCustomer"},
    {"key": "If-Match", "value": "\"abc123def456\""},
    {"key": "X-Request-ID", "value": "req-modify-12345"}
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
- **HTTP Status Code**: HTTP response code from the service (200, 204, etc.)
- **Headers Sent**: List of headers included in the request
- **Operation Type**: Type of modification performed (PUT/PATCH)
- **Records Modified**: Number of records updated
- **Request ID**: Unique identifier for the request (if provided)
- **ETag**: Resource version after update (if supported)

#### Response
Contains the updated resource information:
- **Updated Data**: The modified resource data
- **Previous Values**: Original values before modification (if provided)
- **Modification Summary**: Summary of changes made
- **Timestamps**: When the modification occurred
- **Version Information**: Resource version after update
- **Response Headers**: Headers returned by the service

## Validation Rules

| Validation | Error Message | Resolution |
|------------|---------------|------------|
| URL is empty | "URL parameter is required" | Provide a valid URL |
| Invalid URL format | "Invalid URL format provided" | Ensure URL includes protocol (http/https) |
| Invalid payload format | "Payload must contain valid key-value structure" | Ensure payload follows correct format |
| Invalid header format | "Invalid header format" | Ensure each header has both key and value |
| Resource not found | "The specified resource does not exist" | Verify resource ID in URL |
| ETag mismatch | "Resource was modified by another process" | Handle optimistic locking conflicts |
| Invalid update data | "Update data contains invalid or missing fields" | Validate payload data structure |

## Error Handling

### Input Errors (INPUT_ERROR)
**Common Messages**:
- "URL is required. Please provide a valid URL for the SOAP service endpoint."
- "Invalid payload format. Expected a text string containing XML data, but received [type]."
- "Invalid URL format. Please ensure the URL starts with 'http://' or 'https://' and is properly formatted."
- "Invalid header format. Each header must have both 'key' and 'value' properties."
- "Resource identifier is missing from the URL."

**Cause**: Invalid URL, malformed payload, incorrect headers, or missing resource identification
**Resolution**:
1. Verify URL format includes protocol (http:// or https://)
2. Ensure URL includes resource identifier (ID, key, etc.)
3. Ensure payload contains valid XML as a string value
4. Check payload structure matches expected format
5. Validate header structure is correct
6. Validate XML syntax before sending
7. Include all required fields for the update operation

### Logic Errors (LOGIC_ERROR)
**Common Messages**:
- "The specified resource does not exist and cannot be modified."
- "Update operation failed due to business rule violations."
- "Concurrent modification detected - resource was changed by another process."
- "Invalid field values provided for update operation."
- "ETag mismatch - resource version conflict."

**Cause**: Resource not found, business rule violations, concurrency conflicts, or data validation failures
**Resolution**:
1. Verify the resource exists before attempting to modify
2. Check business rules and constraints for the update operation
3. Validate all field values against service requirements
4. Handle concurrent modification conflicts appropriately
5. Use proper ETag values for optimistic locking
6. Ensure required fields are provided
7. Check data types and formats match service expectations

### System Errors (SYSTEM_ERROR)
**Common Messages**:
- "Unable to connect to the SOAP service"
- "The request took too long to complete"
- "Database update operation failed"
- "Service temporarily unavailable for modifications"

**Cause**: Network connectivity issues, service unavailable, database errors, or timeout
**Resolution**:
1. **Connection Error**: Verify URL is correct and service is running
2. **Timeout Error**: Service may be slow - try again in a few moments
3. **Database Error**: Check service status and data integrity
4. **Service Error**: Verify service supports modification operations

### Authorization Errors
**Common Messages**:
- "Authentication configuration not found. Please configure authentication in the Extension Configuration tab."
- "Invalid authentication credentials provided in headers."
- "Insufficient permissions for modify operations."
- "Resource modification not allowed for current user."

**Cause**: Authentication failure, invalid headers, insufficient permissions, or access restrictions
**Resolution**:
1. Configure authentication in Extension Configuration tab
2. Verify credentials have modify/update permissions
3. Ensure proper access rights for the specific resource
4. Check if user has permissions to modify the resource type
5. Validate authentication headers are correctly formatted
6. Ensure API keys or tokens have not expired
7. Verify service supports modification operations for authenticated user

## Usage Examples

### Example 1: Update Customer with Authentication and Tracking

**Input**:
```json
{
  "URL": "https://api.crm.com/soap/customers/12345",
  "Headers": [
    {"key": "Authorization", "value": "Bearer abc123xyz"},
    {"key": "Content-Type", "value": "application/xml"},
    {"key": "SOAPAction", "value": "http://crm.com/UpdateCustomer"},
    {"key": "X-Request-ID", "value": "req-update-12345"},
    {"key": "X-User-ID", "value": "user-456"}
  ],
  "Payload": {
    "key": "xml",
    "value": "<?xml version='1.0'?><soap:Envelope xmlns:soap='http://schemas.xmlsoap.org/soap/envelope/'><soap:Body><UpdateCustomer><CustomerID>12345</CustomerID><Name>John Smith</Name><Email>john.smith@newemail.com</Email><Phone>555-0199</Phone><Address><Street>123 New Street</Street><City>New York</City><State>NY</State><ZipCode>10001</ZipCode></Address><Status>active</Status></UpdateCustomer></soap:Body></soap:Envelope>"
  }
}
```

**Output**:
```json
{
  "Response Info": {
    "Status": "Success",
    "Message": "Customer information updated successfully",
    "Execution Time": "234ms",
    "HTTP Status Code": 200,
    "Headers Sent": 5,
    "Operation Type": "PUT",
    "Records Modified": 1,
    "Request ID": "req-update-12345"
  },
  "Response": [
    {
      "CustomerID": "12345",
      "Name": "John Smith",
      "Email": "john.smith@newemail.com",
      "Phone": "555-0199",
      "Address": {
        "Street": "123 New Street",
        "City": "New York",
        "State": "NY",
        "ZipCode": "10001"
      },
      "Status": "active",
      "LastModified": "2025-11-28T14:30:00Z",
      "ModifiedBy": "user-456",
      "Version": "v2.1"
    }
  ]
}
```

### Example 2: Update Order with Optimistic Locking

**Input**:
```json
{
  "URL": "https://api.orders.com/soap/orders/ORD-2025-001",
  "Headers": [
    {"key": "Authorization", "value": "Bearer xyz789abc"},
    {"key": "Content-Type", "value": "application/xml"},
    {"key": "If-Match", "value": "\"version-123\""},
    {"key": "X-API-Version", "value": "2.0"},
    {"key": "X-Tenant-ID", "value": "tenant-001"}
  ],
  "Payload": {
    "key": "xml",
    "value": "<?xml version='1.0'?><soap:Envelope xmlns:soap='http://schemas.xmlsoap.org/soap/envelope/'><soap:Body><UpdateOrder><OrderID>ORD-2025-001</OrderID><Status>shipped</Status><TrackingNumber>TRK-98765</TrackingNumber><ShippedDate>2025-11-28</ShippedDate><Carrier>UPS</Carrier><Notes>Express shipping requested</Notes></UpdateOrder></soap:Body></soap:Envelope>"
  }
}
```

**Output**:
```json
{
  "Response Info": {
    "Status": "Success",
    "Message": "Order status updated to shipped with tracking",
    "Execution Time": "156ms",
    "HTTP Status Code": 200,
    "Headers Sent": 5,
    "Operation Type": "PATCH",
    "ETag": "\"version-124\""
  },
  "Response": [
    {
      "OrderID": "ORD-2025-001",
      "Status": "shipped",
      "TrackingNumber": "TRK-98765",
      "ShippedDate": "2025-11-28T00:00:00Z",
      "Carrier": "UPS",
      "Notes": "Express shipping requested",
      "PreviousStatus": "processing",
      "StatusChangedAt": "2025-11-28T14:30:00Z",
      "Version": "version-124"
    }
  ]
}
```

### Example 3: Update Product with Multi-Tenant Headers

**Input**:
```json
{
  "URL": "https://api.inventory.com/soap/products/P-12345",
  "Headers": [
    {"key": "Authorization", "value": "Basic dXNlcm5hbWU6cGFzc3dvcmQ="},
    {"key": "X-API-Key", "value": "inv-api-key-123"},
    {"key": "X-Tenant-ID", "value": "tenant-retail"},
    {"key": "X-Warehouse-ID", "value": "WH-001"},
    {"key": "Content-Type", "value": "application/xml"}
  ],
  "Payload": {
    "key": "xml",
    "value": "<?xml version='1.0'?><soap:Envelope xmlns:soap='http://schemas.xmlsoap.org/soap/envelope/'><soap:Body><UpdateProduct><ProductID>P-12345</ProductID><StockQuantity>150</StockQuantity><Price>29.99</Price><LastRestocked>2025-11-28</LastRestocked><Location>Warehouse-A</Location><ReorderLevel>25</ReorderLevel></UpdateProduct></soap:Body></soap:Envelope>"
  }
}
```

**Output**:
```json
{
  "Response Info": {
    "Status": "Success",
    "Message": "Product inventory updated for tenant retail",
    "Execution Time": "189ms",
    "HTTP Status Code": 200,
    "Headers Sent": 5,
    "Operation Type": "PUT"
  },
  "Response": [
    {
      "ProductID": "P-12345",
      "StockQuantity": 150,
      "Price": 29.99,
      "LastRestocked": "2025-11-28T00:00:00Z",
      "Location": "Warehouse-A",
      "ReorderLevel": 25,
      "TenantID": "tenant-retail",
      "WarehouseID": "WH-001",
      "PreviousQuantity": 75,
      "QuantityChange": 75,
      "UpdatedAt": "2025-11-28T14:30:00Z"
    }
  ]
}
```

## Business Rules

1. **Resource Identification**: URL must include specific resource identifier for modification
2. **Header Priority**: Custom headers override default headers
3. **Authentication**: Headers take precedence over extension configuration authentication
4. **Idempotency**: PUT operations should be idempotent (same result when repeated)
5. **Partial Updates**: PATCH operations allow partial resource updates
6. **Optimistic Locking**: If-Match headers enable version-based conflict detection
7. **Audit Trail**: Modifications are typically logged with user information from headers
8. **Multi-Tenancy**: Tenant-specific headers ensure proper data isolation

## Limitations

1. **Resource Existence**: Resource must exist before it can be modified
2. **Payload Size**: Maximum payload size is 10MB
3. **Header Count**: Maximum of 100 custom headers per request
4. **Field Restrictions**: Some fields may be read-only or require special permissions
5. **Timeout**: Maximum request timeout is 30 seconds
6. **Concurrent Access**: Multiple simultaneous updates may cause conflicts
7. **Data Types**: Field data types must match service expectations

## Best Practices

### 1. **Secure Header Management**
- Never log or expose authentication headers
- Use environment variables for sensitive header values
- Implement token refresh logic for expired tokens
- Validate header values before sending

### 2. **Optimistic Locking**
- Use If-Match headers with ETags for conflict detection
- Handle 412 Precondition Failed responses appropriately
- Implement retry logic with updated resource versions

### 3. **Request Tracking**
- Include X-Request-ID headers for request tracing
- Use meaningful request IDs for debugging
- Correlate requests across service boundaries

### 4. **Multi-Tenant Operations**
- Always include tenant identification headers
- Validate tenant access permissions
- Ensure data isolation between tenants

### 5. **Error Handling Strategy**
- Implement retry logic with exponential backoff
- Handle authentication failures gracefully
- Validate responses before processing
- Log errors appropriately (excluding sensitive data)

### 6. **Performance Optimization**
- Monitor execution times for optimization
- Use appropriate HTTP methods (PUT vs PATCH)
- Minimize header count and size
- Cache authentication tokens when possible

## Common Use Cases

### 1. **Authenticated Resource Updates**
```
Scenario: Update resources with proper authentication and authorization
Action: Send PUT/PATCH with authentication headers and update data
Result: Resource updated with proper security and audit trail
```

### 2. **Multi-Tenant Data Modification**
```
Scenario: Update data in multi-tenant environment with isolation
Action: Use tenant-specific headers and authentication
Result: Data updated within correct tenant context
```

### 3. **Optimistic Locking Updates**
```
Scenario: Prevent concurrent modification conflicts
Action: Use If-Match headers with resource versions
Result: Safe updates with conflict detection and resolution
```

### 4. **Tracked Modifications**
```
Scenario: Update resources with full audit trail and tracking
Action: Include tracking headers and user identification
Result: Resource updated with complete audit information
```

## Related Catalog Requests

- [Modify](/pages/Modify.md) - Basic modify without headers
- [Modify Using Filters And Headers](/pages/ModifyUsingFiltersAndHeaders.md) - Modify with filters and headers
- [Post With Headers](/pages/PostWithHeaders.md) - Create with custom headers
- [Remove With Filters And Headers](/pages/RemoveWithFiltersAndHeaders.md) - Delete with headers

## Technical Implementation

### Helper Class
- **Class**: ModifyAction
- **Package**: app.krista.extensions.development.api.soap.actions
- **Validation**: URL, payload, and header format validation with resource existence check
- **Service**: Delegates to ActionableImpl for HTTP PUT/PATCH execution with header processing
- **Concurrency**: Handles optimistic locking and conflict resolution with ETag support

### Telemetry Metrics
- **SOAP_MODIFY_HEADERS_REQUEST**: Tracks modify requests with custom headers
- **SOAP_MODIFY_SUCCESS**: Counts successful modifications
- **SOAP_MODIFY_FAILURE**: Counts failed modifications
- **SOAP_HEADER_COUNT**: Counts number of custom headers
- **SOAP_MODIFY_DURATION**: Measures request execution time

## Troubleshooting

### "Authentication Failed" with Headers
**Symptoms**: 401 or 403 errors despite providing authentication headers
**Possible Causes**:
1. Invalid or expired authentication token
2. Incorrect header format or name
3. Missing required authentication headers
4. Insufficient permissions for modification operations

**Solution Steps**:
1. Verify authentication token is valid and not expired
2. Check header format matches service requirements (Bearer, Basic, etc.)
3. Include all required authentication headers
4. Ensure credentials have modify permissions for the resource
5. Test authentication with a simpler request first

### "ETag Mismatch" or Optimistic Locking Errors
**Symptoms**: 412 Precondition Failed errors when using If-Match headers
**Possible Causes**:
1. Resource was modified by another process
2. Incorrect ETag value in If-Match header
3. Resource version has changed since last retrieval
4. ETag format doesn't match service expectations

**Solution Steps**:
1. Retrieve the latest version of the resource to get current ETag
2. Verify ETag format matches service requirements (quoted strings, etc.)
3. Implement proper conflict resolution logic
4. Retry the operation with updated ETag value
5. Consider using If-Unmodified-Since as alternative

### "Header Validation" Errors
**Symptoms**: Service rejects request due to invalid headers
**Possible Causes**:
1. Header names or values don't match service expectations
2. Required headers are missing
3. Header values exceed size limits
4. Conflicting headers provided

**Solution Steps**:
1. Check service documentation for required and supported headers
2. Validate header names and values against service specifications
3. Ensure all required headers are included
4. Remove conflicting or unnecessary headers
5. Test with minimal header set first

### "Multi-Tenant" Access Errors
**Symptoms**: Errors related to tenant access or data isolation
**Possible Causes**:
1. Missing or incorrect tenant identification headers
2. User doesn't have access to specified tenant
3. Resource doesn't exist in the specified tenant
4. Tenant-specific authentication issues

**Solution Steps**:
1. Include proper tenant identification headers (X-Tenant-ID, etc.)
2. Verify user has access to the specified tenant
3. Confirm resource exists within the tenant context
4. Check tenant-specific authentication requirements
5. Test with known accessible tenant first

### "Resource Version Conflict" Errors
**Symptoms**: Errors indicating resource version conflicts or concurrent modifications
**Possible Causes**:
1. Resource was modified between retrieval and update
2. Optimistic locking conflict
3. Version information is outdated
4. Concurrent access by multiple processes

**Solution Steps**:
1. Retrieve the latest version of the resource
2. Merge changes if possible and appropriate
3. Implement proper conflict resolution strategy
4. Use appropriate locking mechanisms (optimistic vs pessimistic)
5. Consider queuing updates for high-contention resources

## See Also

- [Extension Configuration](/pages/ExtensionConfiguration.md) - Setup and configuration
- [Authentication](/pages/Authentication.md) - Authentication methods
- [Modify](/pages/Modify.md) - Basic modify operations
- [Error Reference Guide](/pages/ErrorReference.md) - Complete error reference
