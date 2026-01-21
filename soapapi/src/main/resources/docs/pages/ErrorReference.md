# Error Reference Guide

## Overview

This comprehensive guide covers all possible error messages you may encounter when using the SOAP API Extension, along with their causes and step-by-step solutions.

## Error Categories

### 🔴 Input Errors (INPUT_ERROR)
These errors occur when the provided input parameters are invalid or missing.

### 🟡 Logic Errors (LOGIC_ERROR)  
These errors occur when the service rejects the request due to business logic or validation rules.

### 🟠 System Errors (SYSTEM_ERROR)
These errors occur due to network, connectivity, or system-level issues.

### 🔵 Authorization Errors
These errors occur when authentication fails or permissions are insufficient.

---

## Common Error Messages

### "URL is required. Please provide a valid URL for the SOAP service endpoint."

**Category**: Input Error  
**When it occurs**: When URL parameter is empty or null  
**Immediate action**: Provide a valid URL

**Solution Steps**:
1. Ensure URL field is not empty
2. Enter complete service URL including protocol
3. Example format: `https://api.example.com/soap/service`

---

### "Invalid URL format. Please ensure the URL starts with 'http://' or 'https://' and is properly formatted."

**Category**: Input Error  
**When it occurs**: When URL format is incorrect  
**Immediate action**: Fix URL format

**Solution Steps**:
1. Ensure URL starts with `http://` or `https://`
2. Check for typos in the URL
3. Verify URL structure: `protocol://domain/path`
4. Remove any extra spaces or invalid characters

**Examples**:
- ✅ Correct: `https://api.example.com/soap/service`
- ❌ Incorrect: `api.example.com/soap/service` (missing protocol)
- ❌ Incorrect: `http://api .example.com` (space in URL)

---

### "Invalid payload format. Expected a text string containing XML data, but received [type]."

**Category**: Input Error  
**When it occurs**: When payload is not a string or contains invalid data  
**Immediate action**: Fix payload format

**Solution Steps**:
1. Ensure payload value is a text string
2. Convert any objects to XML string format
3. Verify payload structure: `{"key": "xml", "value": "<?xml version='1.0'?>..."}`
4. Validate XML syntax before sending

**Examples**:
- ✅ Correct: `{"key": "xml", "value": "<?xml version='1.0'?><soap:Envelope>...</soap:Envelope>"}`
- ❌ Incorrect: `{"key": "xml", "value": {"object": "data"}}` (object instead of string)

---

### "Unsupported HTTP method '[method]'. Supported methods are: GET, POST, PUT, PATCH, DELETE"

**Category**: Input Error  
**When it occurs**: When an invalid HTTP method is specified  
**Immediate action**: Use a supported HTTP method

**Solution Steps**:
1. Check the method parameter
2. Use one of: GET, POST, PUT, PATCH, DELETE
3. Verify the service supports the chosen method

---

### "Unable to connect to the SOAP service"

**Category**: System Error  
**When it occurs**: When connection to the service fails  
**Immediate action**: Check connectivity

**Solution Steps**:
1. Verify the service URL is correct
2. Test URL accessibility in a web browser
3. Check if the service is running
4. Verify network connectivity
5. Check firewall settings
6. Ensure the service port is open

**Troubleshooting checklist**:
- [ ] URL is correct and accessible
- [ ] Service is running and responding
- [ ] Network connection is stable
- [ ] Firewall allows outbound connections
- [ ] Service port is open and accessible

---

### "The request took too long to complete"

**Category**: System Error  
**When it occurs**: When request exceeds timeout limits  
**Immediate action**: Wait and retry

**Solution Steps**:
1. Wait a few moments and try again
2. Check service status and performance
3. Verify network connection stability
4. Contact service administrator if timeouts persist
5. Consider if the request is appropriate for the service

**Common causes**:
- Service is overloaded or slow
- Network latency issues
- Large response data
- Service processing delays

---

### "Network communication failed"

**Category**: System Error  
**When it occurs**: When network-level communication fails  
**Immediate action**: Check network connectivity

**Solution Steps**:
1. Check your network connection
2. Verify the service is accessible
3. Test with other network tools (ping, curl)
4. Check for proxy or firewall issues
5. Verify DNS resolution is working

---

### "Authentication configuration not found. Please configure authentication in the Extension Configuration tab."

**Category**: Authorization Error  
**When it occurs**: When no authentication is configured  
**Immediate action**: Configure authentication

**Solution Steps**:
1. Go to Extension Configuration tab
2. Select appropriate authentication type:
   - Basic Auth (username/password)
   - Token-Based Auth (API token)
3. Enter valid credentials
4. Click "Test Connection" to verify
5. Save the configuration

---

### "Connection test failed. Please verify your service URL and authentication settings."

**Category**: Authorization Error  
**When it occurs**: When connection test fails  
**Immediate action**: Verify configuration

**Solution Steps**:
1. Check service URL is correct and accessible
2. Verify authentication credentials
3. Test URL in web browser
4. Check network connectivity
5. Ensure service is running
6. Review system logs for detailed errors

---

### "The service returned an empty response. This may be normal for some operations or indicate the requested data was not found."

**Category**: Logic Error  
**When it occurs**: When service returns no data  
**Immediate action**: Verify if this is expected

**Solution Steps**:
1. Check if empty response is normal for this operation
2. Verify the requested data exists
3. Review service documentation
4. Try with different parameters if appropriate
5. Check service logs if available

---

## Error Prevention Best Practices

### 1. **URL Validation**
- Always include protocol (http:// or https://)
- Test URLs before using in production
- Use HTTPS for secure communications

### 2. **Payload Validation**
- Validate XML syntax before sending
- Ensure proper encoding (UTF-8)
- Test with minimal valid XML first

### 3. **Authentication Setup**
- Configure authentication before making requests
- Test connection after configuration
- Keep credentials secure and up-to-date

### 4. **Network Considerations**
- Ensure stable network connectivity
- Configure appropriate timeouts
- Handle network errors gracefully

### 5. **Service Integration**
- Review service documentation thoroughly
- Understand expected request/response formats
- Test with service provider's examples

---

## Getting Additional Help

### 1. **Check System Logs**
Detailed error information is available in system logs for troubleshooting.

### 2. **Service Documentation**
Consult the SOAP service provider's documentation for specific requirements.

### 3. **Test Tools**
Use tools like Postman, curl, or SoapUI to test service endpoints independently.

### 4. **Contact Support**
If errors persist, contact your system administrator with:
- Complete error message
- Steps to reproduce the issue
- Service URL (without sensitive data)
- Authentication method being used

---

## HTTP Status Code Errors

### 400 Bad Request
**Message**: "HTTP 400 - Bad Request"
**Cause**: Invalid request format or parameters
**Solution**:
1. Validate request parameters
2. Check XML payload format
3. Ensure all required fields are present
4. Verify data types match service requirements

### 401 Unauthorized
**Message**: "HTTP 401 - Unauthorized"
**Cause**: Authentication failed
**Solution**:
1. Verify authentication credentials
2. Check if credentials have expired
3. Ensure proper authentication method
4. Test credentials with service provider

### 403 Forbidden
**Message**: "HTTP 403 - Forbidden"
**Cause**: Insufficient permissions
**Solution**:
1. Verify account has required permissions
2. Check if operation is allowed for your account
3. Contact service administrator for access
4. Ensure proper authorization headers

### 404 Not Found
**Message**: "HTTP 404 - Not Found"
**Cause**: Service endpoint not found
**Solution**:
1. Verify service URL is correct
2. Check if service path has changed
3. Ensure service is deployed and running
4. Confirm API version in URL

### 405 Method Not Allowed
**Message**: "HTTP 405 - Method Not Allowed"
**Cause**: HTTP method not supported by endpoint
**Solution**:
1. Check service documentation for supported methods
2. Verify endpoint supports the HTTP method being used
3. Use correct method (GET, POST, PUT, etc.)

### 408 Request Timeout
**Message**: "HTTP 408 - Request Timeout"
**Cause**: Request took too long to process
**Solution**:
1. Reduce payload size if possible
2. Check network connectivity
3. Retry the request
4. Contact service administrator if timeouts persist

### 413 Payload Too Large
**Message**: "HTTP 413 - Payload Too Large"
**Cause**: Request payload exceeds size limits
**Solution**:
1. Reduce XML payload size
2. Remove unnecessary elements
3. Use file upload for large content
4. Check service documentation for size limits

### 415 Unsupported Media Type
**Message**: "HTTP 415 - Unsupported Media Type"
**Cause**: Content-Type not supported by service
**Solution**:
1. Set correct Content-Type header (text/xml or application/xml)
2. Check service documentation for supported content types
3. Ensure XML format matches service requirements

### 429 Too Many Requests
**Message**: "HTTP 429 - Too Many Requests"
**Cause**: Rate limit exceeded
**Solution**:
1. Wait before making additional requests
2. Implement request throttling
3. Check service documentation for rate limits
4. Contact service provider for higher limits

### 500 Internal Server Error
**Message**: "HTTP 500 - Internal Server Error"
**Cause**: Server-side error in the service
**Solution**:
1. Retry the request after a delay
2. Check if service is experiencing issues
3. Verify request format is correct
4. Contact service provider if error persists

### 502 Bad Gateway
**Message**: "HTTP 502 - Bad Gateway"
**Cause**: Gateway or proxy error
**Solution**:
1. Retry the request
2. Check if service is behind a proxy/gateway
3. Verify network connectivity
4. Contact network administrator

### 503 Service Unavailable
**Message**: "HTTP 503 - Service Unavailable"
**Cause**: Service is temporarily unavailable
**Solution**:
1. Wait and retry the request
2. Check service status page
3. Verify service maintenance schedule
4. Contact service provider for status updates

### 504 Gateway Timeout
**Message**: "HTTP 504 - Gateway Timeout"
**Cause**: Gateway timeout waiting for service response
**Solution**:
1. Retry the request
2. Check if service is responding slowly
3. Verify network connectivity
4. Contact service administrator

---

## XML and SOAP Specific Errors

### "Unable to process the XML response from the service"
**Category**: Data Format Error
**Cause**: Invalid XML returned by service
**Solution**:
1. Check if service returned valid XML
2. Verify XML encoding is correct
3. Contact service provider if XML is malformed
4. Check for special characters in response

### "SOAP Fault" Errors
**Category**: Logic Error
**Cause**: Service returned SOAP fault
**Solution**:
1. Check SOAP fault details for specific error
2. Verify request meets service requirements
3. Check business logic validation
4. Review service documentation for fault codes

### "XML Parsing Error"
**Category**: Data Format Error
**Cause**: Cannot parse XML response
**Solution**:
1. Verify XML is well-formed
2. Check for encoding issues
3. Ensure proper XML declaration
4. Validate against XML schema if available

---

## Quick Reference

### Most Common Errors and Quick Fixes

| Error | Quick Fix |
|-------|-----------|
| URL required | Add complete URL with protocol |
| Invalid URL format | Ensure URL starts with http:// or https:// |
| Authentication not found | Configure auth in Extension Configuration |
| Connection failed | Check URL and network connectivity |
| Timeout | Wait and retry, check service status |
| Invalid payload | Ensure payload is XML string |
| 401 Unauthorized | Verify credentials |
| 404 Not Found | Check service URL |
| 500 Server Error | Retry request, contact service provider |

### Emergency Troubleshooting Steps

1. **Check URL**: Ensure it's correct and accessible
2. **Verify Authentication**: Test credentials separately
3. **Test Network**: Use ping or curl to test connectivity
4. **Check Service Status**: Verify service is running
5. **Review Logs**: Check system logs for detailed errors
6. **Simplify Request**: Test with minimal valid request
7. **Contact Support**: Provide complete error details
