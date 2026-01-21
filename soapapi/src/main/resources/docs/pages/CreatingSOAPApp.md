# Creating SOAP App

## Overview

This guide walks you through setting up a SOAP service connection for use with the Krista SOAP API Extension. You'll learn how to configure your SOAP service endpoints and prepare them for integration.

## Prerequisites

Before setting up your SOAP service connection, ensure you have:

- Access to the SOAP service documentation
- Valid credentials for the SOAP service (if authentication is required)
- Network connectivity to the SOAP service endpoints
- Understanding of the SOAP service's XML schema and operations

## Step-by-Step Instructions

### 1. Identify SOAP Service Details

First, gather the following information about your SOAP service:

#### Service Information
- **Service URL**: The base URL of the SOAP service
- **WSDL Location**: URL to the Web Services Description Language file
- **Namespace**: XML namespace used by the service
- **Operations**: Available SOAP operations/methods
- **Authentication**: Required authentication method

#### Example Service Details
```
Service URL: https://webservices.example.com/soap/v1/
WSDL: https://webservices.example.com/soap/v1/service.wsdl
Namespace: http://example.com/soap/v1/
Operations: GetCustomer, CreateCustomer, UpdateCustomer
Authentication: Basic Auth or API Key
```

### 2. Analyze WSDL Documentation

Review the WSDL file to understand:

#### Service Structure
- Available operations and their parameters
- Input and output message formats
- Required XML schema elements
- Fault/error handling specifications

#### Message Formats
- SOAP envelope structure
- Required headers and namespaces
- Parameter data types and constraints
- Optional vs required elements

### 3. Test Service Connectivity

Before configuring the extension, test basic connectivity:

#### Manual Testing
1. Use a SOAP client tool (like SoapUI or Postman)
2. Import the WSDL file
3. Test basic operations with sample data
4. Verify authentication requirements
5. Document successful request/response examples

#### Connection Verification
```xml
<!-- Example test request -->
<?xml version="1.0" encoding="utf-8"?>
<soap:Envelope xmlns:soap="http://schemas.xmlsoap.org/soap/envelope/">
  <soap:Header>
    <!-- Authentication headers if required -->
  </soap:Header>
  <soap:Body>
    <TestConnection xmlns="http://example.com/soap/v1/">
      <!-- Test parameters -->
    </TestConnection>
  </soap:Body>
</soap:Envelope>
```

### 4. Configure Authentication

Set up authentication based on your service requirements:

#### For Basic Authentication
1. Obtain username and password from service provider
2. Test authentication with a simple GET request
3. Document the authentication endpoint for testing

#### For Token-Based Authentication
1. Obtain API token from service provider
2. Identify token type (Bearer, API-Key, etc.)
3. Test token validity with service endpoints
4. Note token expiration and renewal procedures

#### For Custom Authentication
1. Identify required custom headers
2. Document header names and value formats
3. Test custom authentication with sample requests

### 5. Document Service Operations

Create documentation for each SOAP operation you plan to use:

#### Operation Documentation Template
```
Operation Name: [Name]
Description: [What it does]
Input Parameters: [List with types]
Output Format: [Response structure]
Required Headers: [Any special headers]
Example Request: [Sample XML]
Example Response: [Sample XML]
Error Codes: [Possible errors]
```

### 6. Prepare XML Templates

Create reusable XML templates for common operations:

#### Basic SOAP Envelope Template
```xml
<?xml version="1.0" encoding="utf-8"?>
<soap12:Envelope xmlns:soap12="http://www.w3.org/2003/05/soap-envelope">
  <soap12:Header>
    <!-- Add authentication headers here if needed -->
  </soap12:Header>
  <soap12:Body>
    <[OperationName] xmlns="[ServiceNamespace]">
      <!-- Operation parameters here -->
    </[OperationName]>
  </soap12:Body>
</soap12:Envelope>
```

#### Service-Specific Template
```xml
<?xml version="1.0" encoding="utf-8"?>
<soap:Envelope xmlns:soap="http://schemas.xmlsoap.org/soap/envelope/"
               xmlns:example="http://example.com/soap/v1/">
  <soap:Body>
    <example:GetCustomer>
      <example:CustomerID>12345</example:CustomerID>
    </example:GetCustomer>
  </soap:Body>
</soap:Envelope>
```

## Verification

After completing the setup, verify your configuration:

### 1. Test Basic Connectivity
- Use the extension's authentication test feature
- Verify successful connection to service endpoints
- Confirm authentication is working properly

### 2. Test Sample Operations
- Execute a simple read operation (GET)
- Try a write operation (POST) with test data
- Verify response formats match expectations

### 3. Error Handling Test
- Test with invalid parameters
- Verify error responses are handled correctly
- Document common error scenarios

## Next Steps

Once your SOAP service connection is configured:

1. **Configure Extension**: Set up authentication in the SOAP API Extension
2. **Create Workflows**: Build Krista workflows using the catalog requests
3. **Test Integration**: Thoroughly test all operations in your environment
4. **Monitor Performance**: Set up monitoring for service calls and responses
5. **Document Usage**: Create user guides for your specific SOAP service integration

## Common SOAP Service Types

### Web Service Examples
- **Country Information Services**: Public services for country/region data
- **Weather Services**: Weather data and forecasting APIs
- **Financial Services**: Banking and payment processing APIs
- **CRM Systems**: Customer relationship management integrations
- **ERP Systems**: Enterprise resource planning connections

### Service Characteristics
- **Public Services**: Usually no authentication required
- **Enterprise Services**: Typically require authentication and have rate limits
- **Legacy Services**: May use older SOAP versions or custom schemas
- **Modern Services**: Often support both SOAP and REST interfaces

## Troubleshooting

### Common Setup Issues

#### WSDL Access Problems
**Cause**: WSDL file is not accessible or requires authentication  
**Solution**: Verify WSDL URL and check if authentication is needed for WSDL access

#### Namespace Issues
**Cause**: Incorrect XML namespaces in requests  
**Solution**: Carefully review WSDL for correct namespace declarations

#### Authentication Failures
**Cause**: Invalid credentials or incorrect authentication method  
**Solution**: Verify credentials with service provider and test authentication separately

#### Schema Validation Errors
**Cause**: Request XML doesn't match service schema requirements  
**Solution**: Validate XML against service schema and check required elements

## See Also

- [Extension Configuration](/pages/ExtensionConfiguration.md) - Configure the extension
- [Authentication](/pages/Authentication.md) - Set up authentication
- [Post](/pages/Post.md) - Send SOAP requests with XML payloads
