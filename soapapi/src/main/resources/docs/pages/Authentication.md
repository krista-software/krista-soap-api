# Authentication

## Overview

The Krista SOAP API Extension supports multiple authentication modes to ensure secure communication with SOAP-based web services. You can choose from Basic Authentication, Token-Based Authentication, or operate without authentication for public endpoints.

## Authentication Modes

### Service Account Authentication
Use extension-level authentication configuration for consistent, automated access across all requests.

### User Account Authentication
Pass authentication credentials via headers on individual requests for user-specific access.

### When to Use Each Mode

| Mode | Use Case | Benefits | Considerations |
|------|----------|----------|----------------|
| Service Account | Automated workflows, system integration | Consistent authentication, no per-request setup | Shared credentials across requests |
| User Account | User-specific operations, dynamic credentials | Per-request flexibility, user context | Requires header management |
| No Authentication | Public endpoints, custom auth schemes | Simple setup, flexible implementation | Limited to public services |

## Authentication Methods

### Basic Authentication

Basic Authentication uses username and password credentials encoded in HTTP headers.

#### Configuration Parameters
- **Username**: Your service account username
- **Password**: Your service account password or API key
- **Auth URL**: Test endpoint to validate credentials

#### Authentication Flow
1. Credentials are base64 encoded as `username:password`
2. Added to Authorization header as `Basic <encoded-credentials>`
3. Sent with each SOAP request for authentication
4. Server validates credentials and processes request

#### Example Request Headers
```
Authorization: Basic dXNlcm5hbWU6cGFzc3dvcmQ=
Content-Type: text/xml; charset=utf-8
SOAPAction: "http://example.com/action"
```

![Basic Authentication Reference](../_media/Authentication_BasicAuth.png)

### Token-Based Authentication

Token-Based Authentication uses pre-issued tokens for secure API access.

#### Configuration Parameters
- **Token**: Your authentication token or API key
- **Token Type**: Token prefix (e.g., "BEARER", "API-KEY", "Token")
- **Auth URL**: Test endpoint to validate token

#### Authentication Flow
1. Token is obtained from your service provider
2. Added to Authorization header with specified type
3. Sent with each SOAP request for authentication
4. Server validates token and processes request

#### Supported Token Types
- **BEARER**: OAuth 2.0 bearer tokens
- **API-KEY**: Custom API key authentication
- **Token**: Generic token authentication
- **Custom**: Any custom token type

#### Example Request Headers
```
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
Content-Type: text/xml; charset=utf-8
SOAPAction: "http://example.com/action"
```

![Token Authentication Reference](../_media/Authentication_TokenAuth.png)

## Token Management

### Token Expiration Handling

#### Access Token Lifecycle
- **Typical Lifetime**: Varies by service provider (1 hour to 24 hours)
- **Expiration Detection**: HTTP 401 Unauthorized responses
- **Renewal Process**: Manual token refresh required

#### Token Expiration Scenarios
1. **Natural Expiration**: Token reaches end of configured lifetime
2. **Service Revocation**: Token revoked by service provider
3. **Security Events**: Token invalidated due to security concerns
4. **Rate Limiting**: Token suspended due to usage limits

#### Error Handling Flow
```
1. Request sent with current token
2. Service returns 401 Unauthorized
3. Extension reports authentication failure
4. User must obtain new token
5. Update extension configuration
6. Retry request with new token
```

## Security Best Practices

### 1. Credential Protection
- Store credentials securely in extension configuration
- Never expose credentials in logs or error messages
- Use environment-specific credentials for different stages

### 2. Token Security
- Rotate tokens regularly according to security policies
- Use tokens with minimal required permissions
- Monitor token usage for suspicious activity

### 3. Connection Security
- Always use HTTPS endpoints when available
- Validate SSL certificates in production environments
- Implement proper error handling for authentication failures

### 4. Access Control
- Limit extension access to authorized personnel
- Use service accounts with least-privilege access
- Regularly audit authentication configurations

## Troubleshooting Authentication

### Common Authentication Issues

#### Invalid Credentials Error
**Cause**: Incorrect username, password, or token
**Resolution**:
1. Verify credentials with service provider
2. Check for typos in configuration
3. Ensure credentials haven't expired
4. Test with service provider's documentation

#### "Connection test failed. Please verify your service URL and authentication settings"
**Symptoms**: Test connection button shows failure message
**Possible Causes**:
1. Service URL is incorrect or inaccessible
2. Authentication credentials are invalid
3. Network connectivity issues
4. Service is temporarily unavailable

**Resolution Steps**:
1. Verify the service URL is correct and accessible
2. Test the URL in a web browser to ensure it responds
3. Check authentication credentials with service provider
4. Verify network connectivity and firewall settings
5. Ensure the service is running and operational
6. Check system logs for detailed error information

#### "Authentication configuration not found"
**Symptoms**: Error when making requests without configured authentication
**Possible Causes**:
1. No authentication method selected
2. Authentication configuration was cleared
3. Extension configuration not saved properly

**Resolution Steps**:
1. Go to Extension Configuration tab
2. Select appropriate authentication type (Basic Auth or Token)
3. Enter valid credentials
4. Click "Test Connection" to verify
5. Save the configuration before making requests

#### Token Format Error
**Symptoms**: Token authentication fails with format errors
**Possible Causes**:
1. Incorrect token type (Bearer vs API Key)
2. Extra spaces or characters in token
3. Token has been truncated or corrupted
4. Wrong token format for the service

**Resolution Steps**:
1. Verify token type matches service requirements
2. Check token format (no extra spaces or characters)
3. Ensure token hasn't been truncated during copy/paste
4. Validate token format with service provider documentation
5. Regenerate token if necessary

#### Mixed Authentication Error
**Symptoms**: Conflicting authentication methods causing failures
**Possible Causes**:
1. Both extension-level and header-level authentication configured
2. Inconsistent authentication across requests
3. Authentication headers overriding extension configuration

**Resolution Steps**:
1. Choose either extension-level OR header-level authentication, not both
2. Clear extension configuration if using custom headers
3. Ensure consistent authentication method across all requests
4. Document which authentication method is being used

## Advanced Configuration

### Custom Header Authentication

For services requiring custom authentication headers:

1. Leave extension authentication empty
2. Add authentication headers to individual requests
3. Use the Headers parameter in catalog requests

#### Example Custom Headers
```json
[
  {
    "key": "X-API-Key",
    "value": "your-api-key-here"
  },
  {
    "key": "X-Client-ID",
    "value": "your-client-id"
  }
]
```

### Multiple Service Authentication

For connecting to multiple SOAP services:

1. Configure extension for primary service
2. Use header authentication for secondary services
3. Document authentication requirements for each service

## See Also

- [Extension Configuration](/pages/ExtensionConfiguration.md) - Setup and configuration
- [Creating SOAP App](/pages/CreatingSOAPApp.md) - Service setup guide
- [Get With Headers](/pages/GetWithHeaders.md) - Using custom authentication headers