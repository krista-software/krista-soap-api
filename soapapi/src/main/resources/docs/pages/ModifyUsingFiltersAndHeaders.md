# Modify Using Filters And Headers

## Overview

This request updates or modifies existing data on the SOAP server using PUT/PATCH operations with query parameters for filtering and custom HTTP headers for authentication or additional metadata.

## Request Details

- **Area**: Update
- **Type**: CHANGE_SYSTEM
- **Retry Support**: ✅ Yes (Automatic retry on transient failures)

## Input Parameters

| Parameter Name | Type | Required | Description | Example |
|----------------|------|----------|-------------|---------|
| URL | Text | Yes | The SOAP endpoint URL to modify data | "https://api.example.com/soap/customers/12345" |
| Payload | Key-Value-File | No | The data payload containing update information | {"key": "xml", "value": "<?xml version='1.0'?>..."} |
| QueryParameters | List Of Key-Value | No | Query parameters to include with the request | [{"key": "version", "value": "1.0"}] |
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

#### QueryParameters
- **Structure**: Array of objects with "key" and "value" properties
- **Encoding**: Parameters are URL-encoded automatically
- **Common Uses**: API versioning, operation modes, validation options, update behavior control
- **Examples**:
  ```json
  [
    {"key": "version", "value": "2.0"},
    {"key": "validate", "value": "true"},
    {"key": "notify", "value": "email"},
    {"key": "merge", "value": "true"},
    {"key": "audit", "value": "full"}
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
  - `If-Match`: ETag for optimistic locking
  - `If-Unmodified-Since`: Conditional update based on modification time
  - `X-Request-ID`: Unique request identifier for tracking
  - `X-User-ID`: User identification for audit trails
  - `X-Tenant-ID`: Tenant identification for multi-tenant systems
- **Examples**:
  ```json
  [
    {"key": "Authorization", "value": "Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."},
    {"key": "Content-Type", "value": "application/xml; charset=utf-8"},
    {"key": "SOAPAction", "value": "http://example.com/UpdateCustomer"},
    {"key": "If-Match", "value": "\"abc123def456\""},
    {"key": "X-Request-ID", "value": "req-modify-12345"},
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
- **HTTP Status Code**: HTTP response code from the service (200, 204, etc.)
- **Headers Sent**: List of headers included in the request
- **Parameters Applied**: Summary of query parameters used
- **Operation Type**: Type of modification performed (PUT/PATCH)
- **Records Modified**: Number of records updated
- **Request ID**: Unique identifier for the request (if provided)
- **ETag**: Resource version after update (if supported)
- **Validation Results**: Results of any validation performed

#### Response
Contains the updated resource information:
- **Updated Data**: The modified resource data
- **Previous Values**: Original values before modification (if provided)
- **Modification Summary**: Summary of changes made
- **Timestamps**: When the modification occurred
- **Version Information**: Resource version after update
- **Response Headers**: Headers returned by the service
- **Processing Metadata**: Additional information about how the request was processed

## Validation Rules

| Validation | Error Message | Resolution |
|------------|---------------|------------|
| URL is empty | "URL parameter is required" | Provide a valid URL |
| Invalid URL format | "Invalid URL format provided" | Ensure URL includes protocol (http/https) |
| Invalid payload format | "Payload must contain valid key-value structure" | Ensure payload follows correct format |
| Invalid parameter format | "Invalid query parameter format" | Ensure each parameter has both key and value |
| Invalid header format | "Invalid header format" | Ensure each header has both key and value |
| Resource not found | "The specified resource does not exist" | Verify resource ID in URL |
| ETag mismatch | "Resource was modified by another process" | Handle optimistic locking conflicts |
| Invalid update data | "Update data contains invalid or missing fields" | Validate payload data structure |
| Parameter conflict | "Query parameters conflict with payload data" | Resolve parameter and payload conflicts |

## Error Handling

### Input Errors (INPUT_ERROR)
**Common Messages**:
- "URL is required. Please provide a valid URL for the SOAP service endpoint."
- "Invalid payload format. Expected a text string containing XML data, but received [type]."
- "Invalid URL format. Please ensure the URL starts with 'http://' or 'https://' and is properly formatted."
- "Invalid query parameter format. Each parameter must have both 'key' and 'value' properties."
- "Invalid header format. Each header must have both 'key' and 'value' properties."
- "Resource identifier is missing from the URL."

**Cause**: Invalid URL, malformed payload, incorrect query parameters, invalid headers, or missing resource identification
**Resolution**:
1. Verify URL format includes protocol (http:// or https://)
2. Ensure URL includes resource identifier (ID, key, etc.)
3. Ensure payload contains valid XML as a string value
4. Check payload structure matches expected format
5. Validate query parameter structure
6. Ensure header structure is correct
7. Validate XML syntax before sending
8. Include all required fields for the update operation

### Logic Errors (LOGIC_ERROR)
**Common Messages**:
- "The specified resource does not exist and cannot be modified."
- "Update operation failed due to business rule violations."
- "Concurrent modification detected - resource was changed by another process."
- "Invalid field values provided for update operation."
- "Query parameters conflict with update data."
- "ETag mismatch - resource version conflict."

**Cause**: Resource not found, business rule violations, concurrency conflicts, parameter conflicts, or data validation failures
**Resolution**:
1. Verify the resource exists before attempting to modify
2. Check business rules and constraints for the update operation
3. Validate all field values against service requirements
4. Handle concurrent modification conflicts appropriately
5. Resolve conflicts between query parameters and payload data
6. Use proper ETag values for optimistic locking
7. Ensure required fields are provided
8. Check data types and formats match service expectations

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
- "Insufficient permissions for modify operations with specified parameters."
- "Resource modification not allowed for current user."

**Cause**: Authentication failure, invalid headers, insufficient permissions, or access restrictions
**Resolution**:
1. Configure authentication in Extension Configuration tab
2. Verify credentials have modify/update permissions
3. Ensure proper access rights for the specific resource
4. Check if user has permissions to modify the resource type with specified parameters
5. Validate authentication headers are correctly formatted
6. Ensure API keys or tokens have not expired
7. Verify service supports modification operations for authenticated user

## Usage Examples

### Example 1: Update Customer with Validation and Authentication

**Input**:
```json
{
  "URL": "https://api.crm.com/soap/customers/12345",
  "QueryParameters": [
    {"key": "version", "value": "2.0"},
    {"key": "validate", "value": "strict"},
    {"key": "notify", "value": "email"},
    {"key": "audit", "value": "full"}
  ],
  "Headers": [
    {"key": "Authorization", "value": "Bearer abc123xyz"},
    {"key": "Content-Type", "value": "application/xml"},
    {"key": "SOAPAction", "value": "http://crm.com/UpdateCustomer"},
    {"key": "X-Request-ID", "value": "req-update-12345"},
    {"key": "X-User-ID", "value": "user-456"},
    {"key": "If-Match", "value": "\"version-123\""}
  ],
  "Payload": {
    "key": "xml",
    "value": "<?xml version='1.0'?><soap:Envelope xmlns:soap='http://schemas.xmlsoap.org/soap/envelope/'><soap:Body><UpdateCustomer><CustomerID>12345</CustomerID><Name>John Smith</Name><Email>john.smith@newemail.com</Email><Phone>555-0199</Phone><Address><Street>123 New Street</Street><City>New York</City><State>NY</State><ZipCode>10001</ZipCode></Address><Status>active</Status><PreferredContact>email</PreferredContact></UpdateCustomer></soap:Body></soap:Envelope>"
  }
}
```

**Output**:
```json
{
  "Response Info": {
    "Status": "Success",
    "Message": "Customer updated with strict validation and email notification sent",
    "Execution Time": "456ms",
    "HTTP Status Code": 200,
    "Headers Sent": 6,
    "Parameters Applied": 4,
    "Operation Type": "PUT",
    "Records Modified": 1,
    "Request ID": "req-update-12345",
    "ETag": "\"version-124\"",
    "Validation Results": "All validations passed"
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
      "PreferredContact": "email",
      "LastModified": "2025-11-28T14:30:00Z",
      "ModifiedBy": "user-456",
      "Version": "version-124",
      "ValidationStatus": "Strict validation passed",
      "NotificationSent": "Email notification sent"
    }
  ]
}
```

### Example 2: Update Order with Processing Options and Multi-Tenant Headers

**Input**:
```json
{
  "URL": "https://api.orders.com/soap/orders/ORD-2025-001",
  "QueryParameters": [
    {"key": "async", "value": "false"},
    {"key": "priority", "value": "high"},
    {"key": "merge", "value": "true"},
    {"key": "cascade", "value": "inventory"}
  ],
  "Headers": [
    {"key": "Authorization", "value": "Bearer xyz789abc"},
    {"key": "X-API-Key", "value": "orders-api-key-123"},
    {"key": "X-Tenant-ID", "value": "tenant-retail"},
    {"key": "X-Warehouse-ID", "value": "WH-001"},
    {"key": "Content-Type", "value": "application/xml"},
    {"key": "If-Match", "value": "\"order-version-456\""}
  ],
  "Payload": {
    "key": "xml",
    "value": "<?xml version='1.0'?><soap:Envelope xmlns:soap='http://schemas.xmlsoap.org/soap/envelope/'><soap:Body><UpdateOrder><OrderID>ORD-2025-001</OrderID><Status>shipped</Status><TrackingNumber>TRK-98765</TrackingNumber><ShippedDate>2025-11-28</ShippedDate><Carrier>UPS</Carrier><ShippingMethod>Express</ShippingMethod><Notes>High priority order - express shipping</Notes></UpdateOrder></soap:Body></soap:Envelope>"
  }
}
```

**Output**:
```json
{
  "Response Info": {
    "Status": "Success",
    "Message": "High priority order updated with inventory cascade",
    "Execution Time": "678ms",
    "HTTP Status Code": 200,
    "Headers Sent": 6,
    "Parameters Applied": 4,
    "Operation Type": "PATCH",
    "ETag": "\"order-version-457\""
  },
  "Response": [
    {
      "OrderID": "ORD-2025-001",
      "Status": "shipped",
      "TrackingNumber": "TRK-98765",
      "ShippedDate": "2025-11-28T00:00:00Z",
      "Carrier": "UPS",
      "ShippingMethod": "Express",
      "Notes": "High priority order - express shipping",
      "TenantID": "tenant-retail",
      "WarehouseID": "WH-001",
      "Priority": "High",
      "PreviousStatus": "processing",
      "StatusChangedAt": "2025-11-28T14:30:00Z",
      "Version": "order-version-457",
      "InventoryUpdated": true,
      "ProcessingMode": "Synchronous"
    }
  ]
}
```

### Example 3: Update Product with Bulk Processing Parameters

**Input**:
```json
{
  "URL": "https://api.inventory.com/soap/products/P-12345",
  "QueryParameters": [
    {"key": "batch", "value": "true"},
    {"key": "validate_stock", "value": "true"},
    {"key": "update_related", "value": "variants"},
    {"key": "recalculate", "value": "pricing"}
  ],
  "Headers": [
    {"key": "Authorization", "value": "Basic dXNlcm5hbWU6cGFzc3dvcmQ="},
    {"key": "X-API-Key", "value": "inv-api-key-123"},
    {"key": "X-Tenant-ID", "value": "tenant-wholesale"},
    {"key": "X-User-ID", "value": "admin-789"},
    {"key": "Content-Type", "value": "application/xml"}
  ],
  "Payload": {
    "key": "xml",
    "value": "<?xml version='1.0'?><soap:Envelope xmlns:soap='http://schemas.xmlsoap.org/soap/envelope/'><soap:Body><UpdateProduct><ProductID>P-12345</ProductID><StockQuantity>200</StockQuantity><Price>34.99</Price><LastRestocked>2025-11-28</LastRestocked><Location>Warehouse-B</Location><ReorderLevel>30</ReorderLevel><Category>Electronics</Category></UpdateProduct></soap:Body></soap:Envelope>"
  }
}
```

**Output**:
```json
{
  "Response Info": {
    "Status": "Success",
    "Message": "Product updated with batch processing and variant updates",
    "Execution Time": "1.2s",
    "HTTP Status Code": 200,
    "Headers Sent": 5,
    "Parameters Applied": 4,
    "Operation Type": "PUT"
  },
  "Response": [
    {
      "ProductID": "P-12345",
      "StockQuantity": 200,
      "Price": 34.99,
      "LastRestocked": "2025-11-28T00:00:00Z",
      "Location": "Warehouse-B",
      "ReorderLevel": 30,
      "Category": "Electronics",
      "TenantID": "tenant-wholesale",
      "PreviousQuantity": 150,
      "QuantityChange": 50,
      "UpdatedAt": "2025-11-28T14:30:00Z",
      "BatchProcessed": true,
      "VariantsUpdated": 3,
      "PricingRecalculated": true
    }
  ]
}
```

## Business Rules

1. **Resource Identification**: URL must include specific resource identifier for modification
2. **Parameter Encoding**: Query parameters are automatically URL-encoded
3. **Header Priority**: Custom headers override default headers
4. **Authentication**: Headers take precedence over extension configuration authentication
5. **Parameter Processing**: Query parameters control update behavior and validation
6. **Idempotency**: PUT operations should be idempotent (same result when repeated)
7. **Partial Updates**: PATCH operations allow partial resource updates with parameter control
8. **Optimistic Locking**: If-Match headers enable version-based conflict detection
9. **Audit Trail**: Modifications are logged with user information from headers and parameters
10. **Multi-Tenancy**: Tenant-specific headers ensure proper data isolation

## Limitations

1. **Resource Existence**: Resource must exist before it can be modified
2. **URL Length**: Combined URL and parameters cannot exceed 2048 characters
3. **Payload Size**: Maximum payload size is 10MB
4. **Parameter Count**: Maximum of 50 query parameters per request
5. **Header Count**: Maximum of 100 custom headers per request
6. **Field Restrictions**: Some fields may be read-only or require special permissions
7. **Timeout**: Maximum request timeout is 30 seconds
8. **Concurrent Access**: Multiple simultaneous updates may cause conflicts

## Best Practices

### 1. **Optimize Parameter and Header Usage**
- Use only necessary query parameters and headers
- Combine related parameters for efficiency
- Remove redundant or conflicting parameters

### 2. **Secure Header Management**
- Never log or expose authentication headers
- Use environment variables for sensitive header values
- Implement token refresh logic for expired tokens
- Validate header values before sending

### 3. **Parameter Validation**
- Validate parameter values against service requirements
- Ensure parameters don't conflict with payload data
- Use meaningful parameter names and values

### 4. **Optimistic Locking and Concurrency**
- Use If-Match headers with ETags for conflict detection
- Handle 412 Precondition Failed responses appropriately
- Implement retry logic with updated resource versions

### 5. **Request Tracking and Auditing**
- Include X-Request-ID headers for request tracing
- Use X-User-ID headers for audit trails
- Correlate requests across service boundaries

### 6. **Multi-Tenant Operations**
- Always include tenant identification headers
- Validate tenant access permissions
- Ensure data isolation between tenants

### 7. **Performance Optimization**
- Monitor execution times for optimization
- Use appropriate HTTP methods (PUT vs PATCH)
- Minimize parameter and header count
- Cache authentication tokens when possible

## Common Use Cases

### 1. **Validated Resource Updates**
```
Scenario: Update resources with strict validation and notification
Action: Use validation parameters and authentication headers
Result: Resource updated with validation and notifications sent
```

### 2. **Multi-Tenant Batch Updates**
```
Scenario: Update resources in multi-tenant environment with batch processing
Action: Use tenant headers and batch processing parameters
Result: Resources updated efficiently within tenant context
```

### 3. **Conditional Updates with Tracking**
```
Scenario: Update resources conditionally with full audit trail
Action: Use If-Match headers and tracking parameters
Result: Safe updates with conflict detection and audit information
```

### 4. **Cascading Updates**
```
Scenario: Update resources with related data updates
Action: Use cascade parameters and appropriate headers
Result: Primary and related resources updated consistently
```

## Related Catalog Requests

- [Modify](/pages/Modify.md) - Basic modify without filters or headers
- [Modify Using Headers](/pages/ModifyUsingHeaders.md) - Modify with headers only
- [Post With Filter And Header](/pages/PostWithFilterAndHeader.md) - Create with filters and headers
- [Remove With Filters And Headers](/pages/RemoveWithFiltersAndHeaders.md) - Delete with filters and headers

## Technical Implementation

### Helper Class
- **Class**: ModifyAction
- **Package**: app.krista.extensions.development.api.soap.actions
- **Validation**: URL, payload, parameter, and header format validation with resource existence check
- **Service**: Delegates to ActionableImpl for HTTP PUT/PATCH execution with parameter and header processing
- **Concurrency**: Handles optimistic locking and conflict resolution with ETag support

### Telemetry Metrics
- **SOAP_MODIFY_FILTERED_HEADERS_REQUEST**: Tracks modify requests with both filters and headers
- **SOAP_MODIFY_SUCCESS**: Counts successful modifications
- **SOAP_MODIFY_FAILURE**: Counts failed modifications
- **SOAP_FILTER_COUNT**: Counts number of query parameters
- **SOAP_HEADER_COUNT**: Counts number of custom headers
- **SOAP_MODIFY_DURATION**: Measures request execution time

## Troubleshooting

### "Parameter and Header Conflict" Error
**Symptoms**: Service returns error about conflicting parameters and headers
**Possible Causes**:
1. Query parameters conflict with header values
2. Authentication specified in both parameters and headers
3. Duplicate information in parameters and payload
4. Conflicting processing instructions

**Solution Steps**:
1. Review parameters and headers for conflicts
2. Use either parameters OR headers for similar functionality
3. Remove duplicate or conflicting information
4. Check service documentation for parameter/header precedence
5. Test with minimal parameter and header sets

### "Complex Update Validation" Error
**Symptoms**: Service rejects update due to complex validation failures
**Possible Causes**:
1. Parameters specify validation rules that payload doesn't meet
2. Business rules conflict with update parameters
3. Multi-step validation failures
4. Related resource validation issues

**Solution Steps**:
1. Validate payload against all specified validation parameters
2. Check business rules for parameter combinations
3. Test with simpler validation parameters first
4. Ensure related resources are in valid state
5. Review service documentation for validation requirements

### "Multi-Tenant Access" Error with Parameters
**Symptoms**: Errors related to tenant access when using specific parameters
**Possible Causes**:
1. Parameters specify operations not allowed for tenant
2. Tenant-specific parameter restrictions
3. Cross-tenant parameter conflicts
4. Insufficient tenant permissions for parameter usage

**Solution Steps**:
1. Verify tenant has permissions for specified parameters
2. Check tenant-specific parameter restrictions
3. Ensure parameters don't reference cross-tenant resources
4. Test with tenant-appropriate parameters
5. Contact administrator for tenant permission adjustments

## See Also

- [Extension Configuration](/pages/ExtensionConfiguration.md) - Setup and configuration
- [Authentication](/pages/Authentication.md) - Authentication methods
- [Modify](/pages/Modify.md) - Basic modify operations
- [Error Reference Guide](/pages/ErrorReference.md) - Complete error reference
```
