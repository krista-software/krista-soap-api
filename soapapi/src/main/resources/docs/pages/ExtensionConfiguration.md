# Extension Configuration

## Overview

The SOAP API Extension configuration allows you to set up authentication credentials and connection parameters for secure communication with SOAP-based web services. This configuration is optional - the extension can operate without authentication for public endpoints.

## Configuration Parameters

| Parameter | Type | Required | Description | Example |
|-----------|------|----------|-------------|---------|
| Username | Text | No | Username for Basic Authentication | "api_user" |
| Password | Text | No | Password for Basic Authentication | "secure_password" |
| Token | Text | No | Authentication token for Token-Based Auth | "Bearer abc123xyz" |
| Token Type | Text | No | Type of token (e.g., BEARER, API-KEY) | "BEARER" |
| Auth URL | Text | No | Test URL for validating authentication | "https://api.example.com/test" |

## Step-by-Step Setup

### 1. Access Extension Configuration

1. Navigate to your workspace
2. Go to the **Extensions** section
3. Find the **SOAP API Extension**
4. Click on the **Authentication** tab

### 2. Choose Authentication Method

The extension supports three authentication modes:

#### Option A: No Authentication
- Leave all fields empty
- Use for public SOAP endpoints
- Authentication can be passed via headers in individual requests

#### Option B: Basic Authentication
1. Enter your **Username**
2. Enter your **Password**
3. Provide an **Auth URL** for connection testing
4. Click **Test Connection** to verify

#### Option C: Token-Based Authentication
1. Enter your **Token** value
2. Specify the **Token Type** (e.g., "BEARER")
3. Provide an **Auth URL** for connection testing
4. Click **Test Connection** to verify

### 3. Verify Configuration

After entering your credentials:
1. Click the **Test Connection** button
2. Verify you receive a successful response
3. Save the configuration

## Authentication Type Selection

### Basic Authentication
- **Use When**: You have username/password credentials
- **Security**: Credentials are base64 encoded in HTTP headers
- **Best For**: Internal systems, legacy SOAP services

### Token-Based Authentication
- **Use When**: You have API tokens or bearer tokens
- **Security**: Token is passed in Authorization header
- **Best For**: Modern APIs, OAuth-based systems

### No Authentication
- **Use When**: Accessing public endpoints
- **Security**: No credentials stored
- **Best For**: Public SOAP services, custom header authentication

## Security Considerations

### 1. Credential Storage
- All credentials are encrypted at rest
- Credentials are only accessible within your workspace
- Use strong passwords and rotate tokens regularly

### 2. Connection Security
- Always use HTTPS endpoints when possible
- Validate SSL certificates in production
- Monitor authentication logs for suspicious activity

### 3. Access Control
- Limit extension access to authorized users
- Use least-privilege principle for service accounts
- Regularly audit authentication configurations

## Troubleshooting

### Connection Test Fails

**Cause**: Invalid credentials or unreachable Auth URL  
**Resolution**:
1. Verify credentials are correct
2. Check Auth URL is accessible
3. Ensure network connectivity
4. Validate SOAP service is running

### Authentication Headers Not Working

**Cause**: Conflicting authentication methods  
**Resolution**:
1. Choose either extension-level auth OR header-level auth
2. Clear extension configuration if using headers
3. Ensure header format matches service requirements

### Token Expiration Issues

**Cause**: Authentication token has expired  
**Resolution**:
1. Obtain a new token from your service provider
2. Update the token in extension configuration
3. Test connection to verify new token works

## Best Practices

### 1. **Use Environment-Specific Configurations**
Configure different credentials for development, staging, and production environments.

### 2. **Regular Token Rotation**
Implement a schedule for rotating authentication tokens and passwords.

### 3. **Monitor Authentication**
Set up monitoring for authentication failures and token expiration.

### 4. **Document Service Requirements**
Keep documentation of required authentication methods for each SOAP service.

## See Also

- [Authentication](/pages/Authentication.md) - Detailed authentication flows
- [Creating SOAP App](/pages/CreatingSOAPApp.md) - Setting up SOAP service connections
- [Get](/pages/Get.md) - Making authenticated requests
