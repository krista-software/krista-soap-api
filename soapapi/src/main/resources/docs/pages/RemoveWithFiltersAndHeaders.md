# Remove With Filters And Headers

## Overview

This request deletes data from the SOAP server using DELETE operations with query parameters for filtering and custom HTTP headers for authentication or additional metadata.

## Request Details

- **Area**: Delete
- **Type**: CHANGE_SYSTEM
- **Retry Support**: ✅ Yes (Automatic retry on transient failures)

## Input Parameters

| Parameter Name | Type | Required | Description | Example |
|----------------|------|----------|-------------|---------|
| URL | Text | Yes | The SOAP endpoint URL to delete data from | "https://api.example.com/soap/customers" |
| QueryParameters | List Of Key-Value | No | Query parameters to filter which resources to delete | [{"key": "status", "value": "inactive"}] |
| Headers | List Of FreeForm | No | Custom HTTP headers to include in the request | [{"key": "Authorization", "value": "Bearer token123"}] |

### Parameter Details

#### URL
- **Validation**: Must be a valid HTTP/HTTPS URL
- **Format**: Complete endpoint URL including protocol
- **Security**: HTTPS recommended for production use
- **Resource Targeting**: URL should point to the resource collection or specific resource
- **Examples**:
  - `https://api.crm.com/soap/customers` (collection-level deletion)
  - `https://webservices.example.com/soap/orders` (filtered deletion)
  - `https://api.inventory.com/soap/products` (bulk deletion with filters)

#### QueryParameters
- **Structure**: Array of objects with "key" and "value" properties
- **Encoding**: Parameters are URL-encoded automatically
- **Purpose**: Specify criteria for which resources should be deleted
- **Safety**: Filters help prevent accidental bulk deletions
- **Supported Operators**: Depends on service implementation
- **Common Uses**: Status-based deletion, date-range deletion, category-based cleanup
- **Examples**:
  ```json
  [
    {"key": "status", "value": "inactive"},
    {"key": "lastAccessed", "value": "before:2024-01-01"},
    {"key": "category", "value": "temporary"},
    {"key": "expired", "value": "true"},
    {"key": "tenant", "value": "test-tenant"}
  ]
  ```

#### Headers
- **Structure**: Array of header objects
- **Header Object Properties**:
  - `key`: Header name
  - `value`: Header value
- **Common Headers**:
  - `Authorization`: Authentication token (Bearer, Basic, API Key)
  - `X-API-Key`: API key for authentication
  - `X-Request-ID`: Unique request identifier for tracking
  - `X-User-ID`: User identification for audit trails
  - `X-Tenant-ID`: Tenant identification for multi-tenant systems
  - `X-Confirm-Delete`: Confirmation header for safety (some services require this)
  - `If-Match`: ETag for optimistic locking before deletion
  - `X-Cascade-Delete`: Control cascade deletion behavior
  - `X-Audit-Reason`: Reason for deletion for audit purposes
- **Examples**:
  ```json
  [
    {"key": "Authorization", "value": "Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."},
    {"key": "X-API-Key", "value": "delete-api-key-123"},
    {"key": "X-Request-ID", "value": "req-delete-12345"},
    {"key": "X-User-ID", "value": "admin-456"},
    {"key": "X-Tenant-ID", "value": "tenant-001"},
    {"key": "X-Confirm-Delete", "value": "true"},
    {"key": "X-Audit-Reason", "value": "Data cleanup - expired records"}
  ]
  ```

## Output Parameters

| Parameter Name | Type | Description |
|----------------|------|-------------|
| Response Info | FreeForm | Contains status information and metadata about the response |
| Response | List Of FreeForm | Information about the deletion operation results |

### Response Structure

#### Response Info
Contains metadata about the request execution:
- **Status**: Success/failure indicator
- **Message**: Descriptive message about the operation
- **Execution Time**: Time taken to complete the request
- **HTTP Status Code**: HTTP response code from the service (200, 204, etc.)
- **Headers Sent**: List of headers included in the request
- **Parameters Applied**: Summary of query parameters used for filtering
- **Records Deleted**: Number of records successfully deleted
- **Records Skipped**: Number of records that didn't match filters
- **Deletion Mode**: Type of deletion performed (soft delete, hard delete, etc.)
- **Request ID**: Unique identifier for the request (if provided)
- **Audit Information**: Audit trail details from headers

#### Response
Contains information about the deletion results:
- **Deleted Resources**: List of resources that were deleted
- **Deletion Summary**: Summary of the deletion operation
- **Affected Collections**: Collections or tables affected by the deletion
- **Cascade Effects**: Information about related resources affected
- **Timestamps**: When the deletion occurred
- **User Information**: User details from headers for audit trail
- **Tenant Context**: Tenant information if multi-tenant operation

## Validation Rules

| Validation | Error Message | Resolution |
|------------|---------------|------------|
| URL is empty | "URL parameter is required" | Provide a valid URL |
| Invalid URL format | "Invalid URL format provided" | Ensure URL includes protocol (http/https) |
| Invalid parameter format | "Invalid query parameter format" | Ensure each parameter has both key and value |
| Invalid header format | "Invalid header format" | Ensure each header has both key and value |
| No filters provided | "Deletion filters are required for safety" | Provide appropriate filter parameters |
| Dangerous filter combination | "Filter combination may result in excessive deletions" | Review and refine filter criteria |
| Resource not found | "No resources match the specified filters" | Verify filter criteria and resource existence |
| Authentication required | "Authentication headers are required for deletion operations" | Provide proper authentication headers |

## Error Handling

### Input Errors (INPUT_ERROR)
**Common Messages**:
- "URL is required. Please provide a valid URL for the SOAP service endpoint."
- "Invalid URL format. Please ensure the URL starts with 'http://' or 'https://' and is properly formatted."
- "Invalid query parameter format. Each parameter must have both 'key' and 'value' properties."
- "Invalid header format. Each header must have both 'key' and 'value' properties."
- "Deletion filters are required for safety. Please provide appropriate filter criteria."
- "Authentication headers are required for deletion operations."

**Cause**: Invalid URL, malformed parameters, invalid headers, or missing safety filters
**Resolution**:
1. Verify URL format includes protocol (http:// or https://)
2. Ensure URL points to correct resource collection
3. Validate query parameter structure
4. Ensure header structure is correct
5. Include appropriate filter parameters for safety
6. Provide required authentication headers
7. Check parameter names match service expectations
8. Ensure parameter and header values are properly formatted

### Logic Errors (LOGIC_ERROR)
**Common Messages**:
- "No resources match the specified filter criteria."
- "Deletion operation failed due to business rule violations."
- "Cannot delete resources due to referential integrity constraints."
- "Filter combination would result in excessive deletions - operation blocked for safety."
- "Authentication failed - invalid or expired credentials in headers."
- "Insufficient permissions for deletion with specified filters and headers."

**Cause**: No matching resources, business rule violations, authentication failures, or safety constraints
**Resolution**:
1. Verify filter criteria match existing resources
2. Check business rules and constraints for deletion operations
3. Resolve referential integrity issues before deletion
4. Refine filter criteria to avoid excessive deletions
5. Verify authentication credentials in headers
6. Ensure user has appropriate permissions for filtered deletions
7. Handle dependent resources appropriately
8. Check tenant access permissions if using multi-tenant headers

### System Errors (SYSTEM_ERROR)
**Common Messages**:
- "Unable to connect to the SOAP service"
- "The request took too long to complete"
- "Database deletion operation failed"
- "Service temporarily unavailable for deletion operations"

**Cause**: Network connectivity issues, service unavailable, database errors, or timeout
**Resolution**:
1. **Connection Error**: Verify URL is correct and service is running
2. **Timeout Error**: Large deletions may take time - consider smaller batches
3. **Database Error**: Check service status and data integrity
4. **Service Error**: Verify service supports deletion operations

### Authorization Errors
**Common Messages**:
- "Authentication configuration not found. Please configure authentication in the Extension Configuration tab."
- "Invalid authentication credentials provided in headers."
- "Insufficient permissions for delete operations with specified parameters and headers."
- "Resource deletion not allowed for current user."
- "Multi-tenant deletion requires elevated permissions."

**Cause**: Authentication failure, invalid headers, insufficient permissions, or access restrictions
**Resolution**:
1. Configure authentication in Extension Configuration tab
2. Verify credentials in headers have delete permissions
3. Ensure proper access rights for deletion operations
4. Check if user has permissions for filtered deletions with headers
5. Verify service supports deletion operations for authenticated user
6. Validate authentication headers are correctly formatted
7. Ensure API keys or tokens have not expired
8. Check multi-tenant permissions if using tenant headers

## Usage Examples

### Example 1: Authenticated Deletion of Inactive Customers

**Input**:
```json
{
  "URL": "https://api.crm.com/soap/customers",
  "QueryParameters": [
    {"key": "status", "value": "inactive"},
    {"key": "lastLogin", "value": "before:2024-01-01"},
    {"key": "accountType", "value": "trial"}
  ],
  "Headers": [
    {"key": "Authorization", "value": "Bearer abc123xyz"},
    {"key": "X-API-Key", "value": "crm-delete-key-123"},
    {"key": "X-Request-ID", "value": "req-delete-customers-001"},
    {"key": "X-User-ID", "value": "admin-456"},
    {"key": "X-Confirm-Delete", "value": "true"},
    {"key": "X-Audit-Reason", "value": "Cleanup inactive trial accounts"}
  ]
}
```

**Output**:
```json
{
  "Response Info": {
    "Status": "Success",
    "Message": "Deleted 25 inactive trial customers with authentication",
    "Execution Time": "1.4s",
    "HTTP Status Code": 200,
    "Headers Sent": 6,
    "Parameters Applied": 3,
    "Records Deleted": 25,
    "Records Skipped": 0,
    "Deletion Mode": "Soft Delete",
    "Request ID": "req-delete-customers-001",
    "Audit Information": "Deletion by admin-456: Cleanup inactive trial accounts"
  },
  "Response": [
    {
      "Operation": "Authenticated Customer Deletion",
      "Criteria": "Inactive trial accounts not accessed since 2024-01-01",
      "DeletedCount": 25,
      "AffectedTables": ["customers", "customer_preferences", "login_history"],
      "CascadeDeleted": {
        "customer_preferences": 25,
        "login_history": 147
      },
      "DeletionTimestamp": "2025-11-28T14:30:00Z",
      "DeletedBy": "admin-456",
      "AuditTrail": "Deletion logged with ID: DEL-2025-001",
      "ConfirmationReceived": true
    }
  ]
}
```

### Example 2: Multi-Tenant Order Cleanup with Tracking

**Input**:
```json
{
  "URL": "https://api.orders.com/soap/orders",
  "QueryParameters": [
    {"key": "status", "value": "expired"},
    {"key": "expirationDate", "value": "before:2025-11-01"},
    {"key": "paymentStatus", "value": "unpaid"}
  ],
  "Headers": [
    {"key": "Authorization", "value": "Bearer xyz789abc"},
    {"key": "X-Tenant-ID", "value": "tenant-retail"},
    {"key": "X-User-ID", "value": "system-cleanup"},
    {"key": "X-Request-ID", "value": "req-cleanup-orders-002"},
    {"key": "X-Cascade-Delete", "value": "related"},
    {"key": "X-Audit-Reason", "value": "Automated cleanup of expired unpaid orders"}
  ]
}
```

**Output**:
```json
{
  "Response Info": {
    "Status": "Success",
    "Message": "Removed 12 expired unpaid orders for tenant-retail",
    "Execution Time": "678ms",
    "HTTP Status Code": 200,
    "Headers Sent": 6,
    "Parameters Applied": 3,
    "Records Deleted": 12,
    "Records Skipped": 3,
    "Deletion Mode": "Hard Delete",
    "Request ID": "req-cleanup-orders-002"
  },
  "Response": [
    {
      "Operation": "Multi-Tenant Order Cleanup",
      "Criteria": "Expired unpaid orders before 2025-11-01",
      "DeletedCount": 12,
      "SkippedCount": 3,
      "SkipReason": "Orders with partial payments retained",
      "TenantID": "tenant-retail",
      "AffectedTables": ["orders", "order_items", "order_history"],
      "CascadeDeleted": {
        "order_items": 48,
        "order_history": 24
      },
      "DeletionTimestamp": "2025-11-28T14:30:00Z",
      "DeletedBy": "system-cleanup",
      "AuditReason": "Automated cleanup of expired unpaid orders"
    }
  ]
}
```

### Example 3: Conditional File Cleanup with Confirmation

**Input**:
```json
{
  "URL": "https://api.files.com/soap/documents",
  "QueryParameters": [
    {"key": "category", "value": "temporary"},
    {"key": "createdDate", "value": "before:2025-11-21"},
    {"key": "size", "value": "greaterThan:0"},
    {"key": "owner", "value": "system"}
  ],
  "Headers": [
    {"key": "Authorization", "value": "Basic dXNlcm5hbWU6cGFzc3dvcmQ="},
    {"key": "X-API-Key", "value": "files-cleanup-key"},
    {"key": "X-User-ID", "value": "file-manager-789"},
    {"key": "X-Confirm-Delete", "value": "confirmed"},
    {"key": "X-Request-ID", "value": "req-file-cleanup-003"},
    {"key": "X-Audit-Reason", "value": "Weekly cleanup of temporary system files"}
  ]
}
```

**Output**:
```json
{
  "Response Info": {
    "Status": "Success",
    "Message": "Cleaned up 156 temporary system files",
    "Execution Time": "2.3s",
    "HTTP Status Code": 200,
    "Headers Sent": 6,
    "Parameters Applied": 4,
    "Records Deleted": 156,
    "Records Skipped": 0,
    "Deletion Mode": "Hard Delete",
    "Request ID": "req-file-cleanup-003"
  },
  "Response": [
    {
      "Operation": "Temporary File Cleanup",
      "Criteria": "Temporary system files created before 2025-11-21",
      "DeletedCount": 156,
      "TotalSizeFreed": "2.3 GB",
      "AffectedTables": ["documents", "file_metadata", "storage_index"],
      "StorageReclaimed": "2.3 GB",
      "DeletionTimestamp": "2025-11-28T14:30:00Z",
      "DeletedBy": "file-manager-789",
      "ConfirmationReceived": true,
      "AuditReason": "Weekly cleanup of temporary system files"
    }
  ]
}
```

## Business Rules

1. **Safety Filters**: Query parameters are required to prevent accidental bulk deletions
2. **Authentication Required**: Headers must include valid authentication for deletion operations
3. **Filter Validation**: Service validates filter criteria before executing deletions
4. **Header Priority**: Custom headers override default headers and extension configuration
5. **Referential Integrity**: Deletions must respect database constraints and relationships
6. **Cascade Behavior**: Related resources may be deleted automatically based on service configuration and headers
7. **Soft vs Hard Delete**: Service determines deletion type based on resource, configuration, and headers
8. **Audit Trail**: All deletions are logged with user information from headers and parameters
9. **Multi-Tenancy**: Tenant-specific headers ensure proper data isolation
10. **Confirmation Headers**: Some services require explicit confirmation headers for safety

## Limitations

1. **URL Length**: Combined URL and parameters cannot exceed 2048 characters
2. **Parameter Count**: Maximum of 50 query parameters per request
3. **Header Count**: Maximum of 100 custom headers per request
4. **Batch Size**: Service may limit deletions to prevent performance impact
5. **Timeout**: Maximum request timeout is 30 seconds for deletion operations
6. **Referential Constraints**: Cannot delete resources with active dependencies
7. **Permission Requirements**: Delete operations require appropriate permissions in headers
8. **Recovery**: Hard deletions may not be recoverable

## Best Practices

### 1. **Secure Header Management**
- Never log or expose authentication headers
- Use environment variables for sensitive header values
- Implement token refresh logic for expired tokens
- Validate header values before sending

### 2. **Use Specific Filters and Headers**
- Always provide specific filter criteria to avoid accidental bulk deletions
- Include confirmation headers when required by the service
- Use audit headers for proper tracking and compliance

### 3. **Test Operations Safely**
- Test filter criteria with read operations before using for deletions
- Use staging environments for testing deletion operations
- Implement confirmation workflows for bulk deletions

### 4. **Handle Dependencies and Permissions**
- Check for and handle dependent resources before deletion
- Ensure authentication headers have appropriate delete permissions
- Verify multi-tenant access permissions when using tenant headers

### 5. **Monitor and Audit**
- Track deletion success rates and performance for optimization
- Use request ID headers for correlation and troubleshooting
- Maintain audit trails with user identification headers

### 6. **Optimize Performance**
- Monitor execution times for optimization
- Use appropriate batch sizes for bulk deletions
- Minimize parameter and header count when possible
- Cache authentication tokens when possible

## Common Use Cases

### 1. **Authenticated Data Cleanup**
```
Scenario: Remove outdated data with proper authentication and audit trail
Action: Use date-based filters with authentication and audit headers
Result: System cleaned with full authentication and audit compliance
```

### 2. **Multi-Tenant Resource Removal**
```
Scenario: Delete tenant-specific resources with proper isolation
Action: Use tenant headers with appropriate filters for data isolation
Result: Resources removed within correct tenant context with audit trail
```

### 3. **Confirmed Bulk Deletions**
```
Scenario: Perform bulk deletions with safety confirmations
Action: Use confirmation headers with specific filters for safety
Result: Bulk deletions executed safely with explicit confirmation
```

### 4. **Tracked Administrative Cleanup**
```
Scenario: Administrative cleanup with full tracking and audit
Action: Use admin headers with tracking and audit information
Result: Administrative cleanup completed with comprehensive audit trail
```

## Related Catalog Requests

- [Remove With Filters](/pages/RemoveWithFilters.md) - Delete with filters only
- [Modify Using Filters And Headers](/pages/ModifyUsingFiltersAndHeaders.md) - Update with filters and headers
- [Post With Filter And Header](/pages/PostWithFilterAndHeader.md) - Create with filters and headers
- [Get With Filters And Headers](/pages/GetWithFiltersAndHeaders.md) - Read with filters and headers

## Technical Implementation

### Helper Class
- **Class**: DeleteAction
- **Package**: app.krista.extensions.development.api.soap.actions
- **Validation**: URL, parameter, and header format validation with safety checks
- **Service**: Delegates to ActionableImpl for HTTP DELETE execution with filter and header processing
- **Safety**: Implements safety checks to prevent accidental bulk deletions
- **Authentication**: Processes authentication headers for secure operations

### Telemetry Metrics
- **SOAP_DELETE_FILTERED_HEADERS_REQUEST**: Tracks delete requests with both filters and headers
- **SOAP_DELETE_SUCCESS**: Counts successful deletions
- **SOAP_DELETE_FAILURE**: Counts failed deletions
- **SOAP_FILTER_COUNT**: Counts number of filter parameters
- **SOAP_HEADER_COUNT**: Counts number of custom headers
- **SOAP_DELETE_DURATION**: Measures request execution time
- **SOAP_RECORDS_DELETED**: Tracks number of records deleted

## Troubleshooting

### "Authentication and Filter Conflict" Error
**Symptoms**: Service returns error about conflicting authentication and filter parameters
**Possible Causes**:
1. Authentication headers conflict with filter parameters
2. User permissions don't allow filtered deletions
3. Multi-tenant headers conflict with filter scope
4. Authentication method doesn't support bulk operations

**Solution Steps**:
1. Review authentication headers and filter parameters for conflicts
2. Verify user has permissions for filtered deletion operations
3. Ensure tenant headers align with filter scope
4. Check if authentication method supports bulk deletions
5. Test with simpler filter and header combinations

### "Excessive Deletion with Headers" Error
**Symptoms**: Service blocks deletion due to safety limits even with proper headers
**Possible Causes**:
1. Filter criteria combined with headers would delete too many records
2. Header-based permissions allow broader deletions than intended
3. Multi-tenant headers expand deletion scope unexpectedly
4. Confirmation headers not properly formatted

**Solution Steps**:
1. Refine filter criteria to be more specific
2. Review header-based permissions and scope
3. Verify multi-tenant header restrictions
4. Ensure confirmation headers are properly formatted
5. Split large deletions into smaller, more targeted batches

### "Multi-Tenant Header Validation" Error
**Symptoms**: Errors related to tenant validation when using tenant headers with filters
**Possible Causes**:
1. Tenant headers don't match filter scope
2. User doesn't have access to specified tenant
3. Filter parameters reference cross-tenant resources
4. Tenant-specific deletion restrictions

**Solution Steps**:
1. Ensure tenant headers align with filter parameters
2. Verify user has access to the specified tenant
3. Check that filters don't reference cross-tenant resources
4. Review tenant-specific deletion policies
5. Test with tenant-appropriate filters and headers

## See Also

- [Extension Configuration](/pages/ExtensionConfiguration.md) - Setup and configuration
- [Authentication](/pages/Authentication.md) - Authentication methods
- [Remove With Filters](/pages/RemoveWithFilters.md) - Delete with filters only
- [Error Reference Guide](/pages/ErrorReference.md) - Complete error reference
```
