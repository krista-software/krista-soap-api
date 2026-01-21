# Remove With Filters

## Overview

This request deletes data from the SOAP server using DELETE operations with query parameters for filtering to specify which resources should be removed.

## Request Details

- **Area**: Delete
- **Type**: CHANGE_SYSTEM
- **Retry Support**: ✅ Yes (Automatic retry on transient failures)

## Input Parameters

| Parameter Name | Type | Required | Description | Example |
|----------------|------|----------|-------------|---------|
| URL | Text | Yes | The SOAP endpoint URL to delete data from | "https://api.example.com/soap/customers" |
| QueryParameters | List Of Key-Value | No | Query parameters to filter which resources to delete | [{"key": "status", "value": "inactive"}] |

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
    {"key": "expired", "value": "true"}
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
- **Parameters Applied**: Summary of query parameters used for filtering
- **Records Deleted**: Number of records successfully deleted
- **Records Skipped**: Number of records that didn't match filters
- **Deletion Mode**: Type of deletion performed (soft delete, hard delete, etc.)

#### Response
Contains information about the deletion results:
- **Deleted Resources**: List of resources that were deleted
- **Deletion Summary**: Summary of the deletion operation
- **Affected Collections**: Collections or tables affected by the deletion
- **Cascade Effects**: Information about related resources affected
- **Timestamps**: When the deletion occurred
- **Audit Information**: Deletion audit trail details

## Validation Rules

| Validation | Error Message | Resolution |
|------------|---------------|------------|
| URL is empty | "URL parameter is required" | Provide a valid URL |
| Invalid URL format | "Invalid URL format provided" | Ensure URL includes protocol (http/https) |
| Invalid parameter format | "Invalid query parameter format" | Ensure each parameter has both key and value |
| No filters provided | "Deletion filters are required for safety" | Provide appropriate filter parameters |
| Dangerous filter combination | "Filter combination may result in excessive deletions" | Review and refine filter criteria |
| Resource not found | "No resources match the specified filters" | Verify filter criteria and resource existence |

## Error Handling

### Input Errors (INPUT_ERROR)
**Common Messages**:
- "URL is required. Please provide a valid URL for the SOAP service endpoint."
- "Invalid URL format. Please ensure the URL starts with 'http://' or 'https://' and is properly formatted."
- "Invalid query parameter format. Each parameter must have both 'key' and 'value' properties."
- "Deletion filters are required for safety. Please provide appropriate filter criteria."

**Cause**: Invalid URL, malformed parameters, or missing safety filters
**Resolution**:
1. Verify URL format includes protocol (http:// or https://)
2. Ensure URL points to correct resource collection
3. Validate query parameter structure
4. Include appropriate filter parameters for safety
5. Check parameter names match service expectations
6. Ensure parameter values are properly formatted

### Logic Errors (LOGIC_ERROR)
**Common Messages**:
- "No resources match the specified filter criteria."
- "Deletion operation failed due to business rule violations."
- "Cannot delete resources due to referential integrity constraints."
- "Filter combination would result in excessive deletions - operation blocked for safety."

**Cause**: No matching resources, business rule violations, or safety constraints
**Resolution**:
1. Verify filter criteria match existing resources
2. Check business rules and constraints for deletion operations
3. Resolve referential integrity issues before deletion
4. Refine filter criteria to avoid excessive deletions
5. Handle dependent resources appropriately
6. Ensure deletion is allowed by business logic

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
- "Insufficient permissions for delete operations."
- "Resource deletion not allowed for current user."
- "Filter-based deletion requires elevated permissions."

**Cause**: Authentication failure, insufficient permissions, or access restrictions
**Resolution**:
1. Configure authentication in Extension Configuration tab
2. Verify credentials have delete permissions
3. Ensure proper access rights for deletion operations
4. Check if user has permissions for filtered deletions
5. Verify service supports deletion operations for authenticated user
6. Contact administrator for permission adjustments if needed

## Usage Examples

### Example 1: Delete Inactive Customers

**Input**:
```json
{
  "URL": "https://api.crm.com/soap/customers",
  "QueryParameters": [
    {"key": "status", "value": "inactive"},
    {"key": "lastLogin", "value": "before:2024-01-01"},
    {"key": "accountType", "value": "trial"}
  ]
}
```

**Output**:
```json
{
  "Response Info": {
    "Status": "Success",
    "Message": "Deleted 25 inactive trial customers",
    "Execution Time": "1.2s",
    "HTTP Status Code": 200,
    "Parameters Applied": 3,
    "Records Deleted": 25,
    "Records Skipped": 0,
    "Deletion Mode": "Soft Delete"
  },
  "Response": [
    {
      "Operation": "Bulk Customer Deletion",
      "Criteria": "Inactive trial accounts not accessed since 2024-01-01",
      "DeletedCount": 25,
      "AffectedTables": ["customers", "customer_preferences", "login_history"],
      "CascadeDeleted": {
        "customer_preferences": 25,
        "login_history": 147
      },
      "DeletionTimestamp": "2025-11-28T14:30:00Z",
      "AuditTrail": "Deletion logged with ID: DEL-2025-001"
    }
  ]
}
```

### Example 2: Remove Expired Orders

**Input**:
```json
{
  "URL": "https://api.orders.com/soap/orders",
  "QueryParameters": [
    {"key": "status", "value": "expired"},
    {"key": "expirationDate", "value": "before:2025-11-01"},
    {"key": "paymentStatus", "value": "unpaid"}
  ]
}
```

**Output**:
```json
{
  "Response Info": {
    "Status": "Success",
    "Message": "Removed 12 expired unpaid orders",
    "Execution Time": "456ms",
    "HTTP Status Code": 200,
    "Parameters Applied": 3,
    "Records Deleted": 12,
    "Records Skipped": 3,
    "Deletion Mode": "Hard Delete"
  },
  "Response": [
    {
      "Operation": "Expired Order Cleanup",
      "Criteria": "Expired unpaid orders before 2025-11-01",
      "DeletedCount": 12,
      "SkippedCount": 3,
      "SkipReason": "Orders with partial payments retained",
      "AffectedTables": ["orders", "order_items", "order_history"],
      "DeletionTimestamp": "2025-11-28T14:30:00Z"
    }
  ]
}
```

### Example 3: Clean Up Temporary Files

**Input**:
```json
{
  "URL": "https://api.files.com/soap/documents",
  "QueryParameters": [
    {"key": "category", "value": "temporary"},
    {"key": "createdDate", "value": "before:2025-11-21"},
    {"key": "size", "value": "greaterThan:0"}
  ]
}
```

**Output**:
```json
{
  "Response Info": {
    "Status": "Success",
    "Message": "Cleaned up 156 temporary files",
    "Execution Time": "2.1s",
    "HTTP Status Code": 200,
    "Parameters Applied": 3,
    "Records Deleted": 156,
    "Records Skipped": 0,
    "Deletion Mode": "Hard Delete"
  },
  "Response": [
    {
      "Operation": "Temporary File Cleanup",
      "Criteria": "Temporary files created before 2025-11-21",
      "DeletedCount": 156,
      "TotalSizeFreed": "2.3 GB",
      "AffectedTables": ["documents", "file_metadata", "storage_index"],
      "StorageReclaimed": "2.3 GB",
      "DeletionTimestamp": "2025-11-28T14:30:00Z"
    }
  ]
}
```

## Business Rules

1. **Safety Filters**: Query parameters are required to prevent accidental bulk deletions
2. **Filter Validation**: Service validates filter criteria before executing deletions
3. **Referential Integrity**: Deletions must respect database constraints and relationships
4. **Cascade Behavior**: Related resources may be deleted automatically based on service configuration
5. **Soft vs Hard Delete**: Service determines deletion type based on resource and configuration
6. **Audit Trail**: All deletions are logged for compliance and audit purposes
7. **Batch Limits**: Service may limit the number of resources deleted in a single operation

## Limitations

1. **URL Length**: Combined URL and parameters cannot exceed 2048 characters
2. **Parameter Count**: Maximum of 50 query parameters per request
3. **Batch Size**: Service may limit deletions to prevent performance impact
4. **Timeout**: Maximum request timeout is 30 seconds for deletion operations
5. **Referential Constraints**: Cannot delete resources with active dependencies
6. **Permission Requirements**: Delete operations require appropriate permissions
7. **Recovery**: Hard deletions may not be recoverable

## Best Practices

### 1. **Use Specific Filters**
Always provide specific filter criteria to avoid accidental bulk deletions.

### 2. **Test Filters First**
Test filter criteria with read operations before using for deletions.

### 3. **Implement Confirmation**
Require user confirmation for deletion operations, especially bulk deletions.

### 4. **Handle Dependencies**
Check for and handle dependent resources before deletion.

### 5. **Monitor Deletion Operations**
Track deletion success rates and performance for optimization.

### 6. **Backup Critical Data**
Ensure critical data is backed up before performing deletions.

### 7. **Use Soft Deletes When Possible**
Prefer soft deletes for data that might need to be recovered.

## Common Use Cases

### 1. **Data Cleanup**
```
Scenario: Remove outdated or expired data from the system
Action: Use date-based filters to identify and delete old records
Result: System cleaned of obsolete data, storage space reclaimed
```

### 2. **Status-Based Removal**
```
Scenario: Delete resources based on their current status
Action: Filter by status fields to remove inactive or cancelled items
Result: Active data maintained, inactive data removed
```

### 3. **Batch Maintenance**
```
Scenario: Perform regular maintenance deletions
Action: Use category or type filters for systematic cleanup
Result: System maintained with regular data housekeeping
```

### 4. **Conditional Cleanup**
```
Scenario: Remove data based on multiple criteria
Action: Combine multiple filters for precise targeting
Result: Only data matching all criteria is removed
```

## Related Catalog Requests

- [Remove With Filters And Headers](/pages/RemoveWithFiltersAndHeaders.md) - Delete with filters and headers
- [Modify Using Filters And Headers](/pages/ModifyUsingFiltersAndHeaders.md) - Update with filters
- [Get With Filters](/pages/GetWithFilters.md) - Read with filters
- [Post With Filter](/pages/PostWithFilter.md) - Create with filters

## Technical Implementation

### Helper Class
- **Class**: DeleteAction
- **Package**: app.krista.extensions.development.api.soap.actions
- **Validation**: URL and parameter format validation with safety checks
- **Service**: Delegates to ActionableImpl for HTTP DELETE execution with filter processing
- **Safety**: Implements safety checks to prevent accidental bulk deletions

### Telemetry Metrics
- **SOAP_DELETE_FILTERED_REQUEST**: Tracks delete requests with filters
- **SOAP_DELETE_SUCCESS**: Counts successful deletions
- **SOAP_DELETE_FAILURE**: Counts failed deletions
- **SOAP_FILTER_COUNT**: Counts number of filter parameters
- **SOAP_DELETE_DURATION**: Measures request execution time
- **SOAP_RECORDS_DELETED**: Tracks number of records deleted

## Troubleshooting

### "No Resources Match Filters" Error
**Symptoms**: Service returns message that no resources match the filter criteria
**Possible Causes**:
1. Filter criteria are too restrictive
2. No resources exist with the specified attributes
3. Filter parameter names or values are incorrect
4. Data has already been deleted

**Solution Steps**:
1. Verify filter criteria match existing data
2. Test filters with read operations first
3. Check filter parameter names and values
4. Confirm resources exist before attempting deletion
5. Broaden filter criteria if appropriate

### "Referential Integrity Violation" Error
**Symptoms**: Deletion fails due to dependent resources or constraints
**Possible Causes**:
1. Resources have dependent child records
2. Foreign key constraints prevent deletion
3. Business rules require dependent data cleanup first
4. Cascade deletion is not configured

**Solution Steps**:
1. Identify and handle dependent resources first
2. Delete child records before parent records
3. Use cascade deletion if supported and appropriate
4. Check business rules for deletion order requirements
5. Consider soft deletion instead of hard deletion

### "Excessive Deletion" Safety Error
**Symptoms**: Service blocks deletion due to safety limits
**Possible Causes**:
1. Filter criteria would delete too many records
2. Safety limits prevent bulk deletions
3. Filter combination is too broad
4. Missing required safety parameters

**Solution Steps**:
1. Refine filter criteria to be more specific
2. Split large deletions into smaller batches
3. Add additional filter parameters for safety
4. Check service documentation for deletion limits
5. Contact administrator if large deletions are necessary

### "Permission Denied" for Deletion
**Symptoms**: 403 error indicating insufficient permissions for deletion
**Possible Causes**:
1. User doesn't have delete permissions
2. Resource-specific deletion restrictions
3. Filter-based deletion requires elevated permissions
4. Service requires special permissions for bulk deletions

**Solution Steps**:
1. Verify user has delete permissions for the resource type
2. Check if specific resources have deletion restrictions
3. Ensure user has permissions for filtered deletions
4. Contact administrator for permission adjustments
5. Test with resources the user definitely can delete

### "Deletion Timeout" Error
**Symptoms**: Request times out during deletion operation
**Possible Causes**:
1. Large number of resources being deleted
2. Complex cascade deletion operations
3. Database performance issues
4. Network timeout settings too low

**Solution Steps**:
1. Reduce the scope of deletion with more specific filters
2. Split large deletions into smaller batches
3. Check database and service performance
4. Increase timeout settings if possible
5. Consider asynchronous deletion for large operations

## See Also

- [Extension Configuration](/pages/ExtensionConfiguration.md) - Setup and configuration
- [Authentication](/pages/Authentication.md) - Authentication methods
- [Remove With Filters And Headers](/pages/RemoveWithFiltersAndHeaders.md) - Delete with filters and headers
- [Error Reference Guide](/pages/ErrorReference.md) - Complete error reference
```
