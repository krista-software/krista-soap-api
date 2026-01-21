# Modify

## Overview

This request updates or modifies existing data on the SOAP server using PUT/PATCH operations with XML payload support for data modification.

## Request Details

- **Area**: Update
- **Type**: CHANGE_SYSTEM
- **Retry Support**: ✅ Yes (Automatic retry on transient failures)

## Input Parameters

| Parameter Name | Type | Required | Description | Example |
|----------------|------|----------|-------------|---------|
| URL | Text | Yes | The SOAP endpoint URL to modify data | "https://api.example.com/soap/customers/12345" |
| Payload | Key-Value-File | No | The data payload containing update information | {"key": "xml", "value": "<?xml version='1.0'?>..."} |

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
- **Operation Type**: Type of modification performed (PUT/PATCH)
- **Records Modified**: Number of records updated
- **Validation Status**: Whether data validation passed

#### Response
Contains the updated resource information:
- **Updated Data**: The modified resource data
- **Previous Values**: Original values before modification (if provided)
- **Modification Summary**: Summary of changes made
- **Timestamps**: When the modification occurred
- **Version Information**: Resource version after update

## Validation Rules

| Validation | Error Message | Resolution |
|------------|---------------|------------|
| URL is empty | "URL parameter is required" | Provide a valid URL |
| Invalid URL format | "Invalid URL format provided" | Ensure URL includes protocol (http/https) |
| Invalid payload format | "Payload must contain valid key-value structure" | Ensure payload follows correct format |
| Resource not found | "The specified resource does not exist" | Verify resource ID in URL |
| Invalid update data | "Update data contains invalid or missing fields" | Validate payload data structure |
| Concurrent modification | "Resource was modified by another process" | Handle optimistic locking conflicts |

## Error Handling

### Input Errors (INPUT_ERROR)
**Common Messages**:
- "URL is required. Please provide a valid URL for the SOAP service endpoint."
- "Invalid payload format. Expected a text string containing XML data, but received [type]."
- "Invalid URL format. Please ensure the URL starts with 'http://' or 'https://' and is properly formatted."
- "Resource identifier is missing from the URL."

**Cause**: Invalid URL, malformed payload, or missing resource identification
**Resolution**:
1. Verify URL format includes protocol (http:// or https://)
2. Ensure URL includes resource identifier (ID, key, etc.)
3. Ensure payload contains valid XML as a string value
4. Check payload structure matches expected format
5. Validate XML syntax before sending
6. Include all required fields for the update operation

### Logic Errors (LOGIC_ERROR)
**Common Messages**:
- "The specified resource does not exist and cannot be modified."
- "Update operation failed due to business rule violations."
- "Concurrent modification detected - resource was changed by another process."
- "Invalid field values provided for update operation."

**Cause**: Resource not found, business rule violations, or data validation failures
**Resolution**:
1. Verify the resource exists before attempting to modify
2. Check business rules and constraints for the update operation
3. Validate all field values against service requirements
4. Handle concurrent modification conflicts appropriately
5. Ensure required fields are provided
6. Check data types and formats match service expectations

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
- "Insufficient permissions for modify operations."
- "Resource modification not allowed for current user."

**Cause**: Authentication failure, insufficient permissions, or access restrictions
**Resolution**:
1. Configure authentication in Extension Configuration tab
2. Verify credentials have modify/update permissions
3. Ensure proper access rights for the specific resource
4. Check if user has permissions to modify the resource type
5. Verify service supports modification operations for authenticated user

## Usage Examples

### Example 1: Update Customer Information

**Input**:
```json
{
  "URL": "https://api.crm.com/soap/customers/12345",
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
    "Operation Type": "PUT",
    "Records Modified": 1,
    "Validation Status": "Passed"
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
      "ModifiedBy": "user-456"
    }
  ]
}
```

### Example 2: Update Order Status

**Input**:
```json
{
  "URL": "https://api.orders.com/soap/orders/ORD-2025-001",
  "Payload": {
    "key": "xml",
    "value": "<?xml version='1.0'?><soap:Envelope xmlns:soap='http://schemas.xmlsoap.org/soap/envelope/'><soap:Body><UpdateOrder><OrderID>ORD-2025-001</OrderID><Status>shipped</Status><TrackingNumber>TRK-98765</TrackingNumber><ShippedDate>2025-11-28</ShippedDate><Carrier>UPS</Carrier></UpdateOrder></soap:Body></soap:Envelope>"
  }
}
```

**Output**:
```json
{
  "Response Info": {
    "Status": "Success",
    "Message": "Order status updated to shipped",
    "Execution Time": "156ms",
    "HTTP Status Code": 200,
    "Operation Type": "PATCH",
    "Records Modified": 1
  },
  "Response": [
    {
      "OrderID": "ORD-2025-001",
      "Status": "shipped",
      "TrackingNumber": "TRK-98765",
      "ShippedDate": "2025-11-28T00:00:00Z",
      "Carrier": "UPS",
      "PreviousStatus": "processing",
      "StatusChangedAt": "2025-11-28T14:30:00Z"
    }
  ]
}
```

### Example 3: Update Product Inventory

**Input**:
```json
{
  "URL": "https://api.inventory.com/soap/products/P-12345",
  "Payload": {
    "key": "xml",
    "value": "<?xml version='1.0'?><soap:Envelope xmlns:soap='http://schemas.xmlsoap.org/soap/envelope/'><soap:Body><UpdateProduct><ProductID>P-12345</ProductID><StockQuantity>150</StockQuantity><Price>29.99</Price><LastRestocked>2025-11-28</LastRestocked><Location>Warehouse-A</Location></UpdateProduct></soap:Body></soap:Envelope>"
  }
}
```

**Output**:
```json
{
  "Response Info": {
    "Status": "Success",
    "Message": "Product inventory updated successfully",
    "Execution Time": "189ms",
    "HTTP Status Code": 200,
    "Operation Type": "PUT",
    "Records Modified": 1
  },
  "Response": [
    {
      "ProductID": "P-12345",
      "StockQuantity": 150,
      "Price": 29.99,
      "LastRestocked": "2025-11-28T00:00:00Z",
      "Location": "Warehouse-A",
      "PreviousQuantity": 75,
      "QuantityChange": 75,
      "UpdatedAt": "2025-11-28T14:30:00Z"
    }
  ]
}
```

## Business Rules

1. **Resource Identification**: URL must include specific resource identifier for modification
2. **Idempotency**: PUT operations should be idempotent (same result when repeated)
3. **Partial Updates**: PATCH operations allow partial resource updates
4. **Validation**: All update data must pass business rule validation
5. **Concurrency**: Service may implement optimistic or pessimistic locking
6. **Audit Trail**: Modifications are typically logged for audit purposes
7. **Data Integrity**: Updates must maintain referential integrity

## Limitations

1. **Resource Existence**: Resource must exist before it can be modified
2. **Payload Size**: Maximum payload size is 10MB
3. **Field Restrictions**: Some fields may be read-only or require special permissions
4. **Timeout**: Maximum request timeout is 30 seconds
5. **Concurrent Access**: Multiple simultaneous updates may cause conflicts
6. **Data Types**: Field data types must match service expectations

## Best Practices

### 1. **Resource Identification**
Always include the specific resource identifier in the URL for precise targeting.

### 2. **Validate Before Update**
Validate all update data before sending to avoid unnecessary service calls.

### 3. **Handle Concurrency**
Implement proper handling for concurrent modification scenarios.

### 4. **Use Appropriate HTTP Methods**
- Use PUT for complete resource replacement
- Use PATCH for partial updates
- Choose based on service capabilities and requirements

### 5. **Monitor Update Operations**
Track update success rates and performance for optimization.

### 6. **Implement Retry Logic**
Handle transient failures with appropriate retry mechanisms.

### 7. **Maintain Data Consistency**
Ensure updates maintain data integrity and business rule compliance.

## Common Use Cases

### 1. **Customer Information Updates**
```
Scenario: Update customer contact information or preferences
Action: Send PUT/PATCH with updated customer data
Result: Customer record updated with new information
```

### 2. **Order Status Management**
```
Scenario: Update order status as it progresses through fulfillment
Action: Send PATCH with new status and related information
Result: Order status updated with tracking information
```

### 3. **Inventory Management**
```
Scenario: Update product quantities and pricing information
Action: Send PUT with current inventory levels and prices
Result: Product information updated in inventory system
```

### 4. **Account Settings Modification**
```
Scenario: Modify user account settings or preferences
Action: Send PATCH with specific setting changes
Result: Account updated with new preferences
```

## Related Catalog Requests

- [Modify Using Headers](/pages/ModifyUsingHeaders.md) - Modify with custom headers
- [Modify Using Filters And Headers](/pages/ModifyUsingFiltersAndHeaders.md) - Modify with filters and headers
- [Post](/pages/Post.md) - Create new resources
- [Remove With Filters](/pages/RemoveWithFilters.md) - Delete operations

## Technical Implementation

### Helper Class
- **Class**: ModifyAction
- **Package**: app.krista.extensions.development.api.soap.actions
- **Validation**: URL and payload format validation with resource existence check
- **Service**: Delegates to ActionableImpl for HTTP PUT/PATCH execution
- **Concurrency**: Handles optimistic locking and conflict resolution

### Telemetry Metrics
- **SOAP_MODIFY_REQUEST**: Tracks modify request executions
- **SOAP_MODIFY_SUCCESS**: Counts successful modifications
- **SOAP_MODIFY_FAILURE**: Counts failed modifications
- **SOAP_MODIFY_DURATION**: Measures request execution time
- **SOAP_MODIFY_PAYLOAD_SIZE**: Measures payload size

## Troubleshooting

### "Resource Not Found" Error
**Symptoms**: 404 error when attempting to modify resource
**Possible Causes**:
1. Incorrect resource ID in URL
2. Resource was deleted by another process
3. URL path is incorrect
4. Resource doesn't exist in the system

**Solution Steps**:
1. Verify the resource ID is correct and exists
2. Check the URL path structure matches service expectations
3. Confirm resource wasn't deleted or moved
4. Test with a known existing resource first
5. Check service documentation for correct URL format

### "Concurrent Modification" Error
**Symptoms**: Error indicating resource was modified by another process
**Possible Causes**:
1. Another user/process modified the resource simultaneously
2. Optimistic locking conflict
3. Resource version mismatch
4. Long-running transaction conflicts

**Solution Steps**:
1. Retrieve the latest version of the resource
2. Merge changes if possible
3. Retry the operation with updated data
4. Implement proper conflict resolution logic
5. Consider using pessimistic locking if supported

### "Validation Failed" Error
**Symptoms**: Service rejects update due to data validation issues
**Possible Causes**:
1. Invalid field values or formats
2. Business rule violations
3. Required fields missing
4. Data type mismatches
5. Constraint violations

**Solution Steps**:
1. Validate all field values against service requirements
2. Check business rules and constraints
3. Ensure all required fields are provided
4. Verify data types match service expectations
5. Test with minimal valid data first

### "Insufficient Permissions" Error
**Symptoms**: 403 error indicating lack of modification permissions
**Possible Causes**:
1. User doesn't have modify permissions
2. Resource is protected or locked
3. Field-level permissions restrict updates
4. Service requires special permissions for modifications

**Solution Steps**:
1. Verify user has modify permissions for the resource type
2. Check if resource has special protection or locking
3. Ensure user has permissions for all fields being updated
4. Contact administrator for permission adjustments
5. Test with a resource the user definitely can modify

### "Update Failed" System Error
**Symptoms**: Service returns system error during update operation
**Possible Causes**:
1. Database connection issues
2. Service internal errors
3. Resource locking problems
4. Transaction rollback issues

**Solution Steps**:
1. Check service status and availability
2. Retry the operation after a brief delay
3. Verify database connectivity and health
4. Contact service administrator if errors persist
5. Check service logs for detailed error information

## See Also

- [Extension Configuration](/pages/ExtensionConfiguration.md) - Setup and configuration
- [Authentication](/pages/Authentication.md) - Authentication methods
- [Modify Using Headers](/pages/ModifyUsingHeaders.md) - Modify with custom headers
- [Error Reference Guide](/pages/ErrorReference.md) - Complete error reference
