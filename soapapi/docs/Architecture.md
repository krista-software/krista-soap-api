# SOAP API Extension - Architecture Documentation

## Table of Contents
1. [Overview](#overview)
2. [High-Level Architecture](#high-level-architecture)
3. [Layer Architecture](#layer-architecture)
4. [Component Details](#component-details)
5. [Request Flow](#request-flow)
6. [Authentication Architecture](#authentication-architecture)
7. [Error Handling Architecture](#error-handling-architecture)
8. [Performance Characteristics](#performance-characteristics)
9. [Limitations](#limitations)
10. [Security Considerations](#security-considerations)

---

## Overview

The SOAP API Extension is a Krista extension that enables seamless integration with SOAP-based web services. Built on Java 21, it provides a robust, layered architecture for executing HTTP operations (GET, POST, PUT, PATCH, DELETE) with comprehensive authentication, error handling, and XML processing capabilities.

### Key Architectural Principles
- **Layered Architecture**: Clear separation between presentation, business logic, and data access layers
- **Dependency Injection**: HK2-based dependency injection for loose coupling
- **Immutability**: Thread-safe attribute storage and configuration
- **Security-First**: XXE prevention, credential encryption, and secure HTTP communication
- **Extensibility**: Modular design allowing easy addition of new catalog requests

### Technology Stack
- **Language**: Java 21
- **HTTP Client**: OkHttp 3.x
- **XML Processing**: DOM Parser with XXE protection
- **Dependency Injection**: HK2 (Jersey)
- **JSON Processing**: Gson
- **REST Framework**: JAX-RS (Jersey)
- **Build Tool**: Gradle

---

## High-Level Architecture

```mermaid
graph TB
    subgraph "Krista Platform"
        KP[Krista Platform Core]
        INV[Invoker]
        KVS[KeyValueStore]
        MC[Media Client]
    end
    
    subgraph "SOAP API Extension"
        EXT[SoapApiExtension<br/>@Extension]
        APP[SoapApiApplication<br/>JAX-RS App]
        
        subgraph "Presentation Layer"
            UI[React UI<br/>Authentication Tab]
            AUTH_RES[AuthResource<br/>REST Endpoints]
            AUTH_CB[AuthCallBackResource]
        end
        
        subgraph "Catalog Layer"
            READ[ReadArea<br/>@Domain]
            WRITE[WriteArea<br/>@Domain]
            UPDATE[UpdateArea<br/>@Domain]
            DELETE[DeleteArea<br/>@Domain]
            DOWNLOAD[DownloadArea<br/>@Domain]
        end
        
        subgraph "Business Logic Layer"
            READ_ACT[ReadAction]
            WRITE_ACT[WriteAction]
            MOD_ACT[ModifyAction]
            REM_ACT[RemoveAction]
            ACTION[ActionableImpl]
        end
        
        subgraph "Infrastructure Layer"
            HTTP[HTTPRequest]
            AUTH_HELP[AuthHelper]
            ATTR_STORE[AttributeStore]
            SOAP_STORE[SoapApiAttributeStore]
            DOWNLOAD_IMPL[DownloadImpl]
            KRISTA_MC[KristaMediaClient]
        end
    end
    
    subgraph "External Systems"
        SOAP[SOAP Web Services]
    end
    
    KP --> EXT
    INV --> ACTION
    KVS --> ATTR_STORE
    MC --> KRISTA_MC
    
    UI --> AUTH_RES
    AUTH_RES --> AUTH_HELP
    AUTH_RES --> ATTR_STORE
    
    READ --> READ_ACT
    WRITE --> WRITE_ACT
    UPDATE --> MOD_ACT
    DELETE --> REM_ACT
    DOWNLOAD --> DOWNLOAD_IMPL
    
    READ_ACT --> ACTION
    WRITE_ACT --> ACTION
    MOD_ACT --> ACTION
    REM_ACT --> ACTION
    
    ACTION --> HTTP
    ACTION --> KRISTA_MC
    HTTP --> ATTR_STORE
    HTTP --> KRISTA_MC
    
    AUTH_HELP --> ATTR_STORE
    SOAP_STORE --> KVS
    
    HTTP --> SOAP
    DOWNLOAD_IMPL --> SOAP
    
    style EXT fill:#e1f5ff
    style ACTION fill:#fff3e0
    style HTTP fill:#f3e5f5
    style ATTR_STORE fill:#e8f5e9
```

---

## Layer Architecture

### 1. Extension Layer
**Purpose**: Extension registration and lifecycle management

**Components**:
- `SoapApiExtension`: Main extension class with `@Extension` annotation
  - Version: 2.0.2
  - Name: "Soap API"
  - JAX-RS ID: "soap"
  - Registers custom tabs (Authentication, Documentation)

**Responsibilities**:
- Extension initialization
- Custom tab registration
- Static resource serving (documentation)

---

### 2. Presentation Layer
**Purpose**: User interface and REST API endpoints

**Components**:

#### React UI (`soapapiauth`)
- **Technology**: React + TypeScript
- **Purpose**: Authentication configuration interface
- **Features**:
  - Basic Authentication form
  - Token-Based Authentication form
  - Connection testing
  - Credential management

#### REST Resources
- **AuthResource**: Main authentication endpoint
  - `POST /saveCredentials`: Save authentication credentials
  - `GET /getCredentials`: Retrieve stored credentials
  - `GET /getAuthKey`: Get current authentication type
  - `POST /testConnection`: Test service connectivity
  - `GET /docs/{subPath}`: Serve UI assets

- **AuthCallBackResource**: OAuth callback handling (future use)

**Communication**: JSON over HTTP

---

### 3. Catalog Layer
**Purpose**: Expose catalog requests to Krista platform

**Domain Configuration**:
- Domain ID: `catEntryDomain_d71d6d2e-f830-46bb-aa3d-9453b3de9efa`
- Domain Name: "API Integrations"
- Ecosystem: "Development"

**Catalog Areas**:

| Area | Class | Catalog Requests | Type |
|------|-------|------------------|------|
| Read | ReadArea | Get, GetWithFilters, GetWithHeaders, GetWithFiltersAndHeaders, GetResponseAsFile | QUERY_SYSTEM |
| Write | WriteArea | Post, PostWithFilter, PostWithHeaders, PostWithFilterAndHeader, GetPostRequestResponseAsFile | CHANGE_SYSTEM |
| Update | UpdateArea | Modify, ModifyUsingHeaders, ModifyUsingFilters, ModifyUsingFiltersAndHeaders | CHANGE_SYSTEM |
| Delete | DeleteArea | Remove, RemoveWithFilters, RemoveWithHeaders, RemoveWithFiltersAndHeaders | CHANGE_SYSTEM |
| Download | DownloadArea | GetTheFileUsingDownloadURL | CHANGE_SYSTEM |

**Responsibilities**:
- Catalog request registration via `@CatalogRequest` annotations
- Input parameter validation via `@Field` annotations
- Delegation to action classes
- Exception handling and response formatting

---

### 4. Business Logic Layer
**Purpose**: Core business logic and HTTP operation execution

**Action Classes**:

#### ReadAction
- **HTTP Method**: GET
- **Purpose**: Read data from SOAP services
- **Methods**:
  - `get(url)`: Simple GET request
  - `get(url, queryParameters)`: GET with query params
  - `get(url, queryParameters, headers)`: GET with params and headers
  - `getPostResponseAsFile(url, filters, headers)`: GET response as file

#### WriteAction
- **HTTP Method**: POST
- **Purpose**: Send data to SOAP services
- **Methods**:
  - `post(url)`: Simple POST request
  - `post(url, queryParameters)`: POST with query params
  - `post(url, queryParameters, headers)`: POST with params and headers
  - `post(url, queryParameters, headers, payload)`: POST with full options
  - `getPostResponseAsFile(url, filters, headers, payload)`: POST response as file

#### ModifyAction
- **HTTP Methods**: PUT, PATCH
- **Purpose**: Update resources on SOAP services
- **Methods**:
  - `put(url, requestType, payload)`: Simple PUT/PATCH
  - `put(url, requestType, queryParameters, headers, payload)`: Full PUT/PATCH

#### RemoveAction
- **HTTP Method**: DELETE
- **Purpose**: Delete resources from SOAP services
- **Methods**:
  - `delete(url)`: Simple DELETE
  - `delete(url, queryParameters)`: DELETE with query params
  - `delete(url, queryParameters, headers)`: DELETE with params and headers

**Common Pattern**:
All action classes follow the same pattern:
1. Inject dependencies (AttributeStore, Invoker, KristaMediaClient)
2. Initialize ActionableImpl with authentication attributes
3. Delegate HTTP execution to ActionableImpl
4. Return standardized response format

---

### 5. Execution Layer
**Purpose**: HTTP request execution and response processing

#### ActionableImpl
**Core Responsibilities**:
- HTTP request execution via OkHttp
- XML response parsing with DOM
- Error handling and formatting
- File download operations

**Key Methods**:

| Method | Purpose | Returns |
|--------|---------|---------|
| `executeApiRequest()` | Execute HTTP request and parse XML response | `Map<String, Object>` |
| `getResponse()` | Create and execute OkHttp request | `Response` |
| `convertXmlResponseToMappedList()` | Parse XML to Map structure | `List<LinkedHashMap>` |
| `fetchApiResponseFile()` | Execute request and save response as file | `Map<String, Object>` |
| `testConnection()` | Test authentication and connectivity | `Response` |
| `createApiErrorResponse()` | Format error responses | `Map<String, Object>` |

**XML Processing Security**:
```java
// XXE Prevention
factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
factory.setFeature("http://xml.org/sax/features/external-general-entities", false);
factory.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
factory.setFeature("http://apache.org/xml/features/nonvalidating/load-external-dtd", false);
factory.setXIncludeAware(false);
factory.setExpandEntityReferences(false);
```

---

### 6. Infrastructure Layer
**Purpose**: Low-level utilities and cross-cutting concerns

#### HTTPRequest
**Responsibilities**:
- HTTP request construction
- Authentication header injection
- Query parameter encoding
- Custom header management
- Payload processing (XML, JSON, File)

**Request Building Process**:
1. Validate URL format
2. Append query parameters
3. Create request body (if applicable)
4. Add authentication headers
5. Add custom headers
6. Build OkHttp Request object

**Payload Types Supported**:
- **XML**: `key: "xml"`, `value: "<xml>...</xml>"`
- **JSON**: `key: "json"`, `value: "{...}"`
- **Text**: `key: "text"`, `value: "plain text"`
- **File**: `key: "xml"`, `file: File object`

#### AuthHelper
**Responsibilities**:
- Authentication payload processing
- Credential switching logic
- Connection testing
- Attribute store management

**Authentication Flow**:
1. Receive AuthPayload from UI
2. Create SoapApiAttributes
3. Remove previous authentication type from store
4. Store new authentication type
5. Test connection with new credentials
6. Rollback on failure

#### AttributeStore
**Responsibilities**:
- Credential storage via KeyValueStore
- Authentication type management
- Secure credential retrieval

**Storage Keys**:
- `"Basic"`: Basic authentication credentials
- `"Token"`: Token-based authentication credentials

**Data Format** (JSON):
```json
{
  "Username": "user",
  "password": "pass",
  "Api Url": "https://api.example.com",
  "token": "abc123",
  "Token Type": "BEARER",
  "Auth Type": "Basic"
}
```

#### SoapApiAttributeStore
**Responsibilities**:
- Persistent credential storage
- Authentication context management
- Credential serialization/deserialization

#### KristaMediaClient
**Responsibilities**:
- File upload/download operations
- File format validation
- Integration with Krista Media Service

---

## Request Flow

### Standard Request Flow (GET/POST/PUT/PATCH/DELETE)

```mermaid
sequenceDiagram
    participant User as Krista User
    participant Catalog as Catalog Area
    participant Action as Action Class
    participant Actionable as ActionableImpl
    participant HTTP as HTTPRequest
    participant OkHttp as OkHttp Client
    participant SOAP as SOAP Service
    participant Store as AttributeStore

    User->>Catalog: Execute Catalog Request
    Note over Catalog: Validate inputs via @Field
    Catalog->>Action: Call action method
    Action->>Actionable: executeApiRequest(url, method, params, headers, payload)

    Actionable->>HTTP: create(url, method, headers, params, payload)
    HTTP->>Store: getAuthTypeKey()
    Store-->>HTTP: "Basic" or "Token"
    HTTP->>Store: getSoapApiAttributes(key)
    Store-->>HTTP: SoapApiAttributes

    Note over HTTP: Build Request
    HTTP->>HTTP: createAuthHeader()
    HTTP->>HTTP: addCustomHeaders()
    HTTP->>HTTP: getBody()
    HTTP-->>Actionable: OkHttp Request

    Actionable->>OkHttp: execute(request)
    OkHttp->>SOAP: HTTP Request
    SOAP-->>OkHttp: HTTP Response
    OkHttp-->>Actionable: Response

    alt Success (2xx)
        Actionable->>Actionable: convertXmlResponseToMappedList()
        Note over Actionable: Parse XML with DOM<br/>Apply XXE protection
        Actionable->>Actionable: createApiResponseDetails()
        Actionable-->>Action: Map<String, Object>
    else Error (4xx/5xx)
        Actionable->>Actionable: createApiErrorResponse()
        Actionable-->>Action: Error Map
    else Exception
        Actionable->>Actionable: createApiErrorResponse()
        Note over Actionable: Format user-friendly<br/>error message
        Actionable-->>Action: Error Map
    end

    Action-->>Catalog: Response Map
    Catalog-->>User: Response Info + Response Data
```

### Authentication Configuration Flow

```mermaid
sequenceDiagram
    participant UI as React UI
    participant AuthRes as AuthResource
    participant Helper as AuthHelper
    participant Store as AttributeStore
    participant Actionable as ActionableImpl
    participant SOAP as SOAP Service

    UI->>AuthRes: POST /saveCredentials(AuthPayload)
    AuthRes->>Helper: payloadHandle(authPayload, attributes)

    Note over Helper: Store previous credentials
    Helper->>Store: get(previousAuthType)
    Store-->>Helper: Previous credentials
    Helper->>Store: remove(previousAuthType)
    Helper->>Store: put(currentAuthType, newCredentials)
    Helper-->>AuthRes: previousCred Map

    AuthRes->>Actionable: new ActionableImpl(attributes)
    AuthRes->>Actionable: testConnection()
    Actionable->>SOAP: GET Auth URL

    alt Connection Success
        SOAP-->>Actionable: 200 OK
        Actionable-->>AuthRes: Success Response
        AuthRes-->>UI: {success: true, error: false}
    else Connection Failed
        SOAP-->>Actionable: Error Response
        Actionable-->>AuthRes: Error Response
        AuthRes->>Helper: updateAttributeStore(rollback)
        Helper->>Store: remove(currentAuthType)
        Helper->>Store: put(previousAuthType, previousCred)
        AuthRes-->>UI: {success: false, error: true}
    end
```

### File Download Flow

```mermaid
sequenceDiagram
    participant User as Krista User
    participant Download as DownloadArea
    participant DownloadImpl as DownloadImpl
    participant Actionable as ActionableImpl
    participant SOAP as SOAP Service
    participant Media as KristaMediaClient
    participant File as File System

    User->>Download: GetTheFileUsingDownloadURL(url)
    Download->>DownloadImpl: downloadFile(url)
    DownloadImpl->>Actionable: getResponse(url, GET)
    Actionable->>SOAP: HTTP GET Request
    SOAP-->>Actionable: File Response

    Actionable->>Actionable: convertResponseToFile()
    Note over Actionable: Determine file extension<br/>from Content-Type
    Actionable->>File: Write to temp file
    File-->>Actionable: File object

    Actionable->>Media: toKristaFile(file)
    Media-->>Actionable: Krista File object
    Actionable-->>DownloadImpl: Krista File
    DownloadImpl-->>Download: Krista File
    Download-->>User: File Response
```

---

## Authentication Architecture

### Authentication Types

```mermaid
graph TB
    subgraph "Authentication Methods"
        BASIC[Basic Authentication]
        TOKEN[Token-Based Authentication]
        NONE[No Authentication]
    end

    subgraph "Basic Auth Flow"
        B1[Username + Password]
        B2[Base64 Encode]
        B3[Authorization: Basic base64]
    end

    subgraph "Token Auth Flow"
        T1[Token + Token Type]
        T2[Format Token Header]
        T3[Authorization: Bearer token<br/>OR<br/>Custom-Header: token]
    end

    subgraph "No Auth Flow"
        N1[Custom Headers Only]
        N2[Per-Request Auth]
    end

    BASIC --> B1
    B1 --> B2
    B2 --> B3

    TOKEN --> T1
    T1 --> T2
    T2 --> T3

    NONE --> N1
    N1 --> N2

    style BASIC fill:#e3f2fd
    style TOKEN fill:#f3e5f5
    style NONE fill:#e8f5e9
```

### Authentication Storage

**Storage Mechanism**: Krista KeyValueStore (encrypted at rest)

**Storage Structure**:
```
KeyValueStore
├── "Basic" → {username, password, apiUrl, authType}
└── "Token" → {token, tokenType, apiUrl, authType}
```

**Security Features**:
1. **Encryption at Rest**: All credentials encrypted by Krista platform
2. **Single Active Auth**: Only one authentication type active at a time
3. **Automatic Cleanup**: Previous auth type removed when switching
4. **Rollback on Failure**: Credentials restored if connection test fails
5. **No Plaintext Logging**: Credentials never logged in plaintext

### Authentication Header Injection

**Process** (in HTTPRequest.createAuthHeader()):
1. Check if authentication configured: `AuthUtils.getAuthTypeKey()`
2. Retrieve credentials: `AuthUtils.getSoapApiAttributes()`
3. Determine auth type: Basic or Token
4. Format header:
   - **Basic**: `Authorization: Basic <base64(username:password)>`
   - **Bearer Token**: `Authorization: Bearer <token>`
   - **Custom Token**: `<TokenType>: <token>`
5. Add to request builder

---

## Error Handling Architecture

### Error Classification

```mermaid
graph TB
    ERROR[Error Occurs]

    ERROR --> INPUT{Input Error?}
    ERROR --> LOGIC{Logic Error?}
    ERROR --> SYSTEM{System Error?}
    ERROR --> AUTH{Auth Error?}

    INPUT --> |Invalid URL| INPUT_URL[URL Validation Error]
    INPUT --> |Invalid Payload| INPUT_PAY[Payload Format Error]
    INPUT --> |Missing Required| INPUT_REQ[Required Field Error]

    LOGIC --> |Empty Response| LOGIC_EMPTY[Empty Response Warning]
    LOGIC --> |Business Rule| LOGIC_BUS[Business Logic Error]

    SYSTEM --> |Connection| SYS_CONN[ConnectException]
    SYSTEM --> |Timeout| SYS_TIME[SocketTimeoutException]
    SYSTEM --> |Network| SYS_NET[IOException]
    SYSTEM --> |XML Parse| SYS_XML[XML Parsing Error]

    AUTH --> |401| AUTH_UNAUTH[Unauthorized]
    AUTH --> |403| AUTH_FORBID[Forbidden]
    AUTH --> |No Config| AUTH_NONE[No Auth Configured]

    style INPUT fill:#ffebee
    style LOGIC fill:#fff3e0
    style SYSTEM fill:#fce4ec
    style AUTH fill:#f3e5f5
```

### Error Response Format

**Standard Error Response Structure**:
```json
{
  "Response Info": {
    "Status and Message": "⚠ Error Type\n\nWhat happened:\n<description>\n\nHow to resolve:\n<steps>\n\nService URL: <url>"
  },
  "Response": []
}
```

### Error Handling by Layer

| Layer | Error Type | Handling Strategy |
|-------|-----------|-------------------|
| **Catalog Layer** | Input Validation | Catch exceptions, return Response.create(cause) |
| **Action Layer** | Delegation Errors | Pass through to ActionableImpl |
| **Execution Layer** | HTTP/Network Errors | Catch IOException, format user-friendly message |
| **Execution Layer** | XML Parsing Errors | Catch SAXException, provide raw response + guidance |
| **Infrastructure Layer** | Request Building | Throw IllegalArgumentException with clear message |

### User-Friendly Error Messages

**Design Principles**:
1. **Clear Error Type**: Use emoji and descriptive title (⚠, ⏱, 🌐)
2. **What Happened**: Plain language explanation
3. **How to Resolve**: Numbered action steps
4. **Context**: Include relevant details (URL, without sensitive data)
5. **Escalation Path**: When to contact administrator

**Example Error Types**:
- `⚠ Connection Failed`: ConnectException
- `⏱ Request Timeout`: SocketTimeoutException
- `🌐 Network Error`: IOException
- `⚠ System Error`: General exceptions
- `XML Parsing Failed`: SAXException/ParserConfigurationException

---

## Performance Characteristics

### Throughput

| Operation | Typical Response Time | Max Throughput |
|-----------|----------------------|----------------|
| Simple GET | 100-500ms | ~100 req/sec |
| GET with XML parsing | 200-800ms | ~50 req/sec |
| POST with payload | 200-1000ms | ~50 req/sec |
| File download | 500ms-5s | ~20 req/sec |
| Authentication test | 100-500ms | ~100 req/sec |

**Factors Affecting Performance**:
1. **Network Latency**: Distance to SOAP service
2. **Service Response Time**: External service performance
3. **Payload Size**: Larger XML payloads take longer to parse
4. **XML Complexity**: Deeply nested XML structures
5. **File Size**: Large file downloads

### Resource Utilization

**Memory**:
- **Base Extension**: ~50MB
- **Per Request**: ~1-5MB (depending on response size)
- **XML Parsing**: ~2x response size (DOM parsing)
- **File Operations**: Response size + temp file storage

**CPU**:
- **HTTP Operations**: Low (delegated to OkHttp)
- **XML Parsing**: Medium (DOM parsing is CPU-intensive)
- **Authentication**: Low (simple header formatting)

**Disk I/O**:
- **File Downloads**: High (streaming to disk)
- **Credential Storage**: Low (KeyValueStore operations)
- **Logging**: Low-Medium (depends on log level)

### Concurrency

**Thread Safety**:
- ✅ **AttributeStore**: Thread-safe (backed by KeyValueStore)
- ✅ **SoapApiAttributes**: Immutable (thread-safe)
- ✅ **Action Classes**: Stateless (thread-safe)
- ✅ **ActionableImpl**: Stateless (thread-safe)
- ✅ **HTTPRequest**: Stateless (thread-safe)

**Concurrent Request Handling**:
- **Max Concurrent Requests**: Limited by Krista platform thread pool
- **Connection Pooling**: OkHttp default connection pool (5 connections)
- **No Request Queuing**: Each request executes independently

### Timeout Configuration

**Default Timeouts** (OkHttp defaults):
- **Connect Timeout**: 10 seconds
- **Read Timeout**: 10 seconds
- **Write Timeout**: 10 seconds

**Timeout Behavior**:
- Throws `SocketTimeoutException`
- Caught and formatted as user-friendly error
- No automatic retry (user must retry manually)

---

## Limitations

### Functional Limitations

| Limitation | Description | Workaround |
|------------|-------------|------------|
| **Payload Size** | Max 10MB per request | Split large payloads into multiple requests |
| **File Upload Size** | Limited by Krista Media Service | Use chunked uploads if supported by service |
| **XML Only Response** | Only XML responses parsed to Map | Use file download for other formats |
| **No Streaming** | Entire response loaded into memory | Use file download for large responses |
| **No Request Retry** | Failed requests not automatically retried | Implement retry logic in workflow |
| **Single Auth Type** | Only one auth type active at a time | Switch auth type as needed |
| **No OAuth Flow** | No built-in OAuth 2.0 flow | Obtain token externally, use Token auth |
| **No Certificate Pinning** | Standard SSL/TLS validation only | Ensure HTTPS endpoints use valid certificates |

### Performance Limitations

| Limitation | Impact | Mitigation |
|------------|--------|------------|
| **DOM Parsing** | High memory usage for large XML | Use file download for large responses |
| **Synchronous Execution** | Blocks thread until response received | Use async workflows in Krista |
| **No Connection Pooling Config** | Uses OkHttp defaults | Acceptable for most use cases |
| **No Request Caching** | Every request hits service | Implement caching in workflow if needed |

### Security Limitations

| Limitation | Risk | Mitigation |
|------------|------|------------|
| **Credential Storage** | Stored in KeyValueStore | Encrypted by Krista platform |
| **No Token Refresh** | Expired tokens must be manually updated | Monitor token expiration |
| **No Rate Limiting** | Can overwhelm external service | Implement rate limiting in workflow |
| **No Request Signing** | No HMAC or signature support | Use service's built-in auth |

---

## Security Considerations

### XXE (XML External Entity) Prevention

**Protection Mechanisms**:
```java
// Disable all external entity processing
factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
factory.setFeature("http://xml.org/sax/features/external-general-entities", false);
factory.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
factory.setFeature("http://apache.org/xml/features/nonvalidating/load-external-dtd", false);
factory.setXIncludeAware(false);
factory.setExpandEntityReferences(false);
```

**Risk Mitigation**: Prevents XXE attacks from malicious SOAP responses

### Credential Security

**Storage Security**:
1. **Encryption at Rest**: KeyValueStore encrypts all data
2. **No Plaintext Logging**: Credentials never logged
3. **Secure Transmission**: HTTPS recommended for all endpoints
4. **Workspace Isolation**: Credentials scoped to workspace

**Best Practices**:
- Use HTTPS endpoints only
- Rotate credentials regularly
- Use least-privilege service accounts
- Monitor authentication logs

### Input Validation

**URL Validation**:
- Must start with `http://` or `https://`
- Validated before request execution
- Malformed URLs rejected with clear error

**Payload Validation**:
- Payload structure validated
- File and value cannot both be provided
- Invalid formats rejected with guidance

### HTTPS/TLS

**SSL/TLS Configuration**:
- Uses OkHttp default SSL configuration
- Validates server certificates
- Supports TLS 1.2 and TLS 1.3
- No certificate pinning (uses system trust store)

**Recommendations**:
- Always use HTTPS endpoints in production
- Ensure valid SSL certificates on SOAP services
- Monitor for SSL/TLS errors

---

## Deployment Architecture

```mermaid
graph TB
    subgraph "Krista Appliance"
        subgraph "Extension Container"
            EXT[SOAP API Extension<br/>Java 21]
            UI[React UI<br/>Authentication Tab]
        end

        subgraph "Krista Services"
            PLATFORM[Krista Platform]
            KVS[KeyValueStore Service]
            MEDIA[Media Service]
            INVOKER[Invoker Service]
        end
    end

    subgraph "External Network"
        SOAP1[SOAP Service 1]
        SOAP2[SOAP Service 2]
        SOAPN[SOAP Service N]
    end

    EXT --> PLATFORM
    EXT --> KVS
    EXT --> MEDIA
    EXT --> INVOKER
    UI --> EXT

    EXT --> |HTTPS| SOAP1
    EXT --> |HTTPS| SOAP2
    EXT --> |HTTPS| SOAPN

    style EXT fill:#e1f5ff
    style PLATFORM fill:#fff3e0
    style SOAP1 fill:#e8f5e9
    style SOAP2 fill:#e8f5e9
    style SOAPN fill:#e8f5e9
```

### Deployment Requirements

**System Requirements**:
- **Java**: Java 21 or higher
- **Krista Platform**: 3.3.1+
- **Krista Service APIs**: 1.0.94+
- **Global Catalog**: 1.0.44+

**Network Requirements**:
- Outbound HTTPS access to SOAP services
- Inbound access for Krista platform communication
- DNS resolution for SOAP service endpoints

**Resource Requirements**:
- **Memory**: 512MB minimum, 1GB recommended
- **CPU**: 1 core minimum, 2 cores recommended
- **Disk**: 100MB for extension, additional for file operations

---

## Monitoring and Observability

### Logging

**Log Levels**:
- **ERROR**: Critical failures, authentication errors
- **WARN**: Deprecated features, configuration issues
- **INFO**: Request execution, authentication changes
- **DEBUG**: Detailed request/response information

**Key Log Events**:
- Extension initialization
- Authentication configuration changes
- Connection test results
- Request execution (URL, method, status code)
- Error conditions with stack traces

### Metrics (Future Enhancement)

**Potential Telemetry Metrics**:
- `SOAP_REQUEST_COUNT`: Total requests executed
- `SOAP_REQUEST_DURATION`: Request execution time
- `SOAP_REQUEST_ERRORS`: Failed requests by error type
- `SOAP_PAYLOAD_SIZE`: Request/response payload sizes
- `SOAP_AUTH_FAILURES`: Authentication failures

---

## Extension Points and Customization

### Adding New Catalog Requests

**Steps**:
1. Add method to appropriate Area class (ReadArea, WriteArea, etc.)
2. Annotate with `@CatalogRequest`
3. Define input parameters with `@Field` annotations
4. Delegate to Action class
5. Handle exceptions and return Response

**Example**:
```java
@CatalogRequest(
    name = "Custom Request",
    description = "Custom SOAP operation",
    area = "Read",
    type = CatalogRequest.Type.QUERY_SYSTEM)
public Map<String, Object> customRequest(
    @Field(name = "URL", type = "Text", required = true) String url) {
    try {
        return readable.get(url);
    } catch (Exception cause) {
        return Response.create(cause);
    }
}
```

### Adding New Authentication Methods

**Steps**:
1. Add new AuthType to `AuthPayload.AuthType` enum
2. Update `HTTPRequest.createAuthHeader()` to handle new type
3. Update React UI to support new auth form
4. Update `AuthHelper` for credential management
5. Test connection flow

### Custom Error Handling

**Customization Points**:
- `ActionableImpl.createApiErrorResponse()`: Modify error message format
- `Response.create()`: Custom exception handling
- Catalog Area methods: Add validation logic

---

## Conclusion

The SOAP API Extension provides a robust, secure, and performant solution for integrating SOAP-based web services with the Krista platform. Its layered architecture ensures maintainability, extensibility, and clear separation of concerns.

**Key Strengths**:
- ✅ Clean layered architecture
- ✅ Comprehensive error handling
- ✅ Security-first design (XXE prevention, credential encryption)
- ✅ User-friendly error messages
- ✅ Flexible authentication support
- ✅ Thread-safe implementation

**Areas for Future Enhancement**:
- OAuth 2.0 flow support
- Request/response caching
- Configurable timeouts
- Connection pool tuning
- Telemetry and metrics
- Async request execution
- Request retry logic

---

## References

- **Krista Platform Documentation**: [Krista Docs](https://docs.kristasoft.com)
- **OkHttp Documentation**: [OkHttp](https://square.github.io/okhttp/)
- **JAX-RS Specification**: [Jakarta RESTful Web Services](https://jakarta.ee/specifications/restful-ws/)
- **OWASP XXE Prevention**: [XXE Prevention Cheat Sheet](https://cheatsheetseries.owasp.org/cheatsheets/XML_External_Entity_Prevention_Cheat_Sheet.html)

---

**Document Version**: 1.0
**Last Updated**: 2025-12-05
**Extension Version**: 2.0.2

