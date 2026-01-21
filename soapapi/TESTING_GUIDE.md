# SOAP API Extension - Testing Guide

## Overview

This guide provides comprehensive test inputs for all catalog requests in the SOAP API extension. Use these examples to test each operation thoroughly.

---

## Test Endpoints

### Public Test APIs (No Authentication Required)

1. **JSONPlaceholder** (REST API for testing)
   - Base URL: `https://jsonplaceholder.typicode.com`
   - Good for: GET, POST, PUT, PATCH, DELETE operations
   - Returns: JSON responses

2. **Public SOAP Services**
   - Number Conversion: `https://www.dataaccess.com/webservicesserver/NumberConversion.wso`
   - Weather Service: `http://www.webservicex.net/globalweather.asmx`
   - Calculator: `http://www.dneonline.com/calculator.asmx`

---

## READ OPERATIONS (5 Catalog Requests)

### 1. Get

**Description**: Simple GET request without filters or headers

**Input**:
```json
{
  "URL": "https://jsonplaceholder.typicode.com/posts/1"
}
```

**Expected Response**:
- HTTP Status Code: 200
- Response contains post data with id, title, body, userId

---

### 2. GetWithFilters

**Description**: GET request with query parameters

**Input**:
```json
{
  "URL": "https://jsonplaceholder.typicode.com/posts",
  "QueryParameters": [
    {"key": "userId", "value": "1"},
    {"key": "_limit", "value": "5"}
  ]
}
```

**Expected Response**:
- HTTP Status Code: 200
- Response contains filtered posts (max 5 posts for userId=1)

---

### 3. Get With Headers

**Description**: GET request with custom headers

**Input**:
```json
{
  "URL": "https://jsonplaceholder.typicode.com/posts/1",
  "Headers": [
    {"key": "Accept", "value": "application/json"},
    {"key": "User-Agent", "value": "Krista-SOAP-Extension/1.0"}
  ]
}
```

**Expected Response**:
- HTTP Status Code: 200
- Headers are sent with the request

---

### 4. Get With Filters and Headers

**Description**: GET request with both filters and headers

**Input**:
```json
{
  "URL": "https://jsonplaceholder.typicode.com/posts",
  "Filters": [
    {"key": "userId", "value": "1"},
    {"key": "_limit", "value": "3"}
  ],
  "Headers": [
    {"key": "Accept", "value": "application/json"},
    {"key": "X-Custom-Header", "value": "test-value"}
  ]
}
```

**Expected Response**:
- HTTP Status Code: 200
- Response contains 3 posts for userId=1

---

### 5. Get Response as a file

**Description**: GET request that saves response as a file

**Input**:
```json
{
  "Url": "https://jsonplaceholder.typicode.com/posts",
  "File Name": "posts_export.json",
  "File Type": "json"
}
```

**Expected Response**:
- HTTP Status Code: 200
- File created with name "posts_export.json"
- File contains all posts data

---

## WRITE OPERATIONS (5 Catalog Requests)

### 6. Post

**Description**: Simple POST request

**REST Example**:
```json
{
  "URL": "https://jsonplaceholder.typicode.com/posts",
  "Payload": {
    "key": "json",
    "value": "{\"title\": \"Test Post\", \"body\": \"This is a test post\", \"userId\": 1}",
    "file": null
  }
}
```

**SOAP Example** (Number Conversion):
```json
{
  "URL": "https://www.dataaccess.com/webservicesserver/NumberConversion.wso",
  "Payload": {
    "key": "xml",
    "value": "<?xml version=\"1.0\" encoding=\"utf-8\"?><soap:Envelope xmlns:soap=\"http://schemas.xmlsoap.org/soap/envelope/\"><soap:Body><NumberToWords xmlns=\"http://www.dataaccess.com/webservicesserver/\"><ubiNum>500</ubiNum></NumberToWords></soap:Body></soap:Envelope>",
    "file": null
  }
}
```

**Expected Response**:
- HTTP Status Code: 200 or 201
- Response contains created resource or SOAP response

---

### 7. Post With Filter

**Description**: POST request with query parameters

**Input**:
```json
{
  "URL": "https://jsonplaceholder.typicode.com/posts",
  "Payload": {
    "key": "json",
    "value": "{\"title\": \"Filtered Post\", \"body\": \"Post with filters\", \"userId\": 1}",
    "file": null
  },
  "Query Parameters": [
    {"key": "category", "value": "test"},
    {"key": "priority", "value": "high"}
  ]
}
```

**Expected Response**:
- HTTP Status Code: 201
- Query parameters appended to URL

---

### 8. Post With Headers

**Description**: POST request with custom headers

**REST Example**:
```json
{
  "URL": "https://jsonplaceholder.typicode.com/posts",
  "Payload": {
    "key": "json",
    "value": "{\"title\": \"Post with Headers\", \"body\": \"Testing headers\", \"userId\": 1}",
    "file": null
  },
  "Headers": [
    {"key": "Content-Type", "value": "application/json"},
    {"key": "X-Request-ID", "value": "req-12345"}
  ]
}
```

**SOAP Example with SOAPAction**:
```json
{
  "URL": "https://www.dataaccess.com/webservicesserver/NumberConversion.wso",
  "Payload": {
    "key": "xml",
    "value": "<?xml version=\"1.0\" encoding=\"utf-8\"?><soap:Envelope xmlns:soap=\"http://schemas.xmlsoap.org/soap/envelope/\"><soap:Body><NumberToWords xmlns=\"http://www.dataaccess.com/webservicesserver/\"><ubiNum>1000</ubiNum></NumberToWords></soap:Body></soap:Envelope>",
    "file": null
  },
  "Headers": [
    {"key": "Content-Type", "value": "text/xml; charset=utf-8"},
    {"key": "SOAPAction", "value": "http://www.dataaccess.com/webservicesserver/NumberToWords"}
  ]
}
```

**Expected Response**:
- HTTP Status Code: 200 or 201
- Custom headers sent with request

---

### 9. Post With Filter and Header

**Description**: POST request with both filters and headers

**Input**:
```json
{
  "URL": "https://jsonplaceholder.typicode.com/posts",
  "Payload": {
    "key": "json",
    "value": "{\"title\": \"Complete Post\", \"body\": \"Post with filters and headers\", \"userId\": 1}",
    "file": null
  },
  "Query Parameters": [
    {"key": "source", "value": "api"},
    {"key": "version", "value": "v2"}
  ],
  "Headers": [
    {"key": "Content-Type", "value": "application/json"},
    {"key": "X-API-Version", "value": "2.0"}
  ]
}
```

**Expected Response**:
- HTTP Status Code: 201
- Both filters and headers applied

---

### 10. Get Post Request Response as File

**Description**: POST request that returns response as a file

**Input**:
```json
{
  "URL": "https://jsonplaceholder.typicode.com/posts",
  "Payload": {
    "key": "json",
    "value": "{\"title\": \"Export Request\", \"body\": \"Generate report\", \"userId\": 1}",
    "file": null
  },
  "Query Parameters": [
    {"key": "format", "value": "json"}
  ],
  "Headers": [
    {"key": "Accept", "value": "application/json"}
  ],
  "File Name": "post_response.json",
  "File Type": "json"
}
```

**Expected Response**:
- HTTP Status Code: 201
- Response saved as file "post_response.json"

---

## UPDATE OPERATIONS (3 Catalog Requests)

### 11. Modify

**Description**: PUT/PATCH request to update a resource

**PUT Example** (Full Update):
```json
{
  "URL": "https://jsonplaceholder.typicode.com/posts/1",
  "Request Type": "PUT",
  "Payload": {
    "key": "json",
    "value": "{\"id\": 1, \"title\": \"Updated Post\", \"body\": \"This post has been updated\", \"userId\": 1}",
    "file": null
  }
}
```

**PATCH Example** (Partial Update):
```json
{
  "URL": "https://jsonplaceholder.typicode.com/posts/1",
  "Request Type": "PATCH",
  "Payload": {
    "key": "json",
    "value": "{\"title\": \"Partially Updated Post\"}",
    "file": null
  }
}
```

**Expected Response**:
- HTTP Status Code: 200
- Response contains updated resource

---

### 12. Modify Using Headers

**Description**: PUT/PATCH request with custom headers

**Input**:
```json
{
  "URL": "https://jsonplaceholder.typicode.com/posts/1",
  "Request Type": "PUT",
  "Payload": {
    "key": "json",
    "value": "{\"id\": 1, \"title\": \"Updated with Headers\", \"body\": \"Updated content\", \"userId\": 1}",
    "file": null
  },
  "Headers": [
    {"key": "Content-Type", "value": "application/json"},
    {"key": "If-Match", "value": "\"etag-12345\""}
  ]
}
```

**Expected Response**:
- HTTP Status Code: 200
- Headers sent with update request

---

### 13. Modify Using Filters And Headers

**Description**: PUT/PATCH request with filters and headers

**Input**:
```json
{
  "URL": "https://jsonplaceholder.typicode.com/posts/1",
  "Request Type": "PATCH",
  "Payload": {
    "key": "json",
    "value": "{\"title\": \"Fully Updated Post\"}",
    "file": null
  },
  "Query Parameters": [
    {"key": "notify", "value": "true"},
    {"key": "version", "value": "2"}
  ],
  "Headers": [
    {"key": "Content-Type", "value": "application/json"},
    {"key": "X-Update-Source", "value": "api"}
  ]
}
```

**Expected Response**:
- HTTP Status Code: 200
- Both filters and headers applied

---

## DELETE OPERATIONS (3 Catalog Requests)

### 14. Remove With Filters

**Description**: DELETE request with query parameters

**Input**:
```json
{
  "URL": "https://jsonplaceholder.typicode.com/posts/1",
  "Query Parameters": [
    {"key": "force", "value": "true"}
  ]
}
```

**Expected Response**:
- HTTP Status Code: 200
- Resource deleted

---

### 15. Remove With Filters And Headers

**Description**: DELETE request with filters and headers

**Input**:
```json
{
  "URL": "https://jsonplaceholder.typicode.com/posts/1",
  "Query Parameters": [
    {"key": "permanent", "value": "true"}
  ],
  "Headers": [
    {"key": "X-Delete-Reason", "value": "cleanup"}
  ]
}
```

**Expected Response**:
- HTTP Status Code: 200
- Resource deleted with filters and headers

---

### 16. Remove With Headers

**Description**: DELETE request with custom headers

**Input**:
```json
{
  "URL": "https://jsonplaceholder.typicode.com/posts/1",
  "Headers": [
    {"key": "X-Confirm-Delete", "value": "yes"}
  ]
}
```

**Expected Response**:
- HTTP Status Code: 200
- Resource deleted

---

## DOWNLOAD OPERATIONS (1 Catalog Request)

### 17. Get the file using download URL

**Description**: Download a file from a URL

**Input**:
```json
{
  "Download URL": "https://jsonplaceholder.typicode.com/posts"
}
```

**Expected Response**:
- File downloaded successfully
- File contains response data

---

## Testing Checklist

### For Each Catalog Request:

- [ ] Test with valid inputs
- [ ] Test with invalid URL (expect error)
- [ ] Test with missing required parameters (expect error)
- [ ] Test with malformed payload (expect error)
- [ ] Test with authentication headers (if required)
- [ ] Verify response structure matches expected output
- [ ] Check HTTP status codes
- [ ] Validate error handling

### Specific Tests:

#### Read Operations:
- [ ] Test with different query parameters
- [ ] Test with various header combinations
- [ ] Test file download functionality

#### Write Operations:
- [ ] Test JSON payload
- [ ] Test XML/SOAP payload
- [ ] Test with file upload
- [ ] Test SOAPAction header for SOAP services

#### Update Operations:
- [ ] Test PUT (full update)
- [ ] Test PATCH (partial update)
- [ ] Test with If-Match header for optimistic locking

#### Delete Operations:
- [ ] Test successful deletion
- [ ] Test deletion of non-existent resource
- [ ] Test with confirmation headers

---

## Common SOAP Envelopes for Testing

### Number to Words (DataAccess)
```xml
<?xml version="1.0" encoding="utf-8"?>
<soap:Envelope xmlns:soap="http://schemas.xmlsoap.org/soap/envelope/">
  <soap:Body>
    <NumberToWords xmlns="http://www.dataaccess.com/webservicesserver/">
      <ubiNum>500</ubiNum>
    </NumberToWords>
  </soap:Body>
</soap:Envelope>
```

### Number to Dollars (DataAccess)
```xml
<?xml version="1.0" encoding="utf-8"?>
<soap:Envelope xmlns:soap="http://schemas.xmlsoap.org/soap/envelope/">
  <soap:Body>
    <NumberToDollars xmlns="http://www.dataaccess.com/webservicesserver/">
      <dNum>1234.56</dNum>
    </NumberToDollars>
  </soap:Body>
</soap:Envelope>
```

---

## Error Testing

### Test Invalid URL:
```json
{
  "URL": "https://invalid-url-that-does-not-exist.com/api"
}
```
**Expected**: Connection error or 404

### Test Malformed JSON:
```json
{
  "URL": "https://jsonplaceholder.typicode.com/posts",
  "Payload": {
    "key": "json",
    "value": "{invalid json}",
    "file": null
  }
}
```
**Expected**: 400 Bad Request

### Test Missing Required Parameter:
```json
{
  "Payload": {
    "key": "json",
    "value": "{\"title\": \"Test\"}"
  }
}
```
**Expected**: Validation error (missing URL)

---

## Performance Testing

Test with large payloads and responses:

1. **Large Response**: `https://jsonplaceholder.typicode.com/photos` (5000 items)
2. **Large Payload**: Create payload with 1000+ records
3. **File Download**: Test with large files (>10MB)

---

## Summary

**Total Catalog Requests**: 17

| Area | Count | Catalog Requests |
|------|-------|------------------|
| Read | 5 | Get, GetWithFilters, Get With Headers, Get With Filters and Headers, Get Response as a file |
| Write | 5 | Post, Post With Filter, Post With Headers, Post With Filter and Header, Get Post Request Response as File |
| Update | 3 | Modify, Modify Using Headers, Modify Using Filters And Headers |
| Delete | 3 | Remove With Filters, Remove With Filters And Headers, Remove With Headers |
| Download | 1 | Get the file using download URL |

---

**Happy Testing!** 🚀

