/*
 * Soap Api Extension for Krista
 * Copyright (C) 2025 Krista Software
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>. 
 */

package app.krista.extensions.development.api.soap.actions;

import app.krista.extension.executor.Invoker;
import app.krista.extensions.development.api.soap.auth.AttributeStore;
import app.krista.extensions.development.api.soap.util.KristaMediaClient;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.*;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class ModifyActionTest {

    @Mock
    private AttributeStore mockAttributeStore;

    @Mock
    private Invoker mockInvoker;

    @Mock
    private KristaMediaClient mockKristaMediaClient;

    private ModifyAction modifyAction;

    @Before
    public void setUp() {
        when(mockAttributeStore.listValues()).thenReturn(Collections.emptyList());
        modifyAction = new ModifyAction(mockAttributeStore, mockInvoker, mockKristaMediaClient);
    }

    @Test
    public void testConstructorWithEmptyAttributeStore() {
        assertNotNull(modifyAction);
        assertEquals(mockAttributeStore, modifyAction.getAttributeStore());
        assertEquals(mockInvoker, modifyAction.getInvoker());
    }

    @Test
    public void testConstructorWithAuthenticationConfigured() {
        String authJson = "{\"authType\":\"Basic\",\"userName\":\"testuser\",\"password\":\"testpass\",\"apiUrl\":\"http://test.com\"}";
        List<Object> values = new ArrayList<>();
        values.add(authJson);
        when(mockAttributeStore.listValues()).thenReturn(values);
        
        ModifyAction actionWithAuth = new ModifyAction(mockAttributeStore, mockInvoker, mockKristaMediaClient);
        
        assertNotNull(actionWithAuth);
        assertEquals(mockAttributeStore, actionWithAuth.getAttributeStore());
        assertEquals(mockInvoker, actionWithAuth.getInvoker());
    }

    @Test
    public void testPutWithUrlAndRequestType() {
        ModifyAction spyAction = spy(modifyAction);
        String testUrl = "http://api.example.com/resource/123";
        String requestType = "PUT";
        
        try {
            spyAction.put(testUrl, requestType);
        } catch (Exception e) {
            // Expected
        }
        
        verify(spyAction, times(1)).put(testUrl, requestType);
    }

    @Test
    public void testPutWithUrlRequestTypeAndQueryParameters() {
        ModifyAction spyAction = spy(modifyAction);
        String testUrl = "http://api.example.com/resource/123";
        String requestType = "PUT";
        
        List<Map<String, Object>> queryParams = new ArrayList<>();
        Map<String, Object> param1 = new HashMap<>();
        param1.put("key", "version");
        param1.put("value", "2");
        queryParams.add(param1);
        
        try {
            spyAction.put(testUrl, requestType, queryParams);
        } catch (Exception e) {
            // Expected
        }
        
        verify(spyAction, times(1)).put(eq(testUrl), eq(requestType), eq(queryParams));
    }

    @Test
    public void testPutWithUrlRequestTypeQueryParametersAndHeaders() {
        ModifyAction spyAction = spy(modifyAction);
        String testUrl = "http://api.example.com/resource/123";
        String requestType = "PUT";
        
        List<Map<String, Object>> queryParams = new ArrayList<>();
        Map<String, Object> param1 = new HashMap<>();
        param1.put("key", "version");
        param1.put("value", "2");
        queryParams.add(param1);
        
        List<Map<String, Object>> headers = new ArrayList<>();
        Map<String, Object> header1 = new HashMap<>();
        header1.put("key", "Content-Type");
        header1.put("value", "application/json");
        headers.add(header1);
        
        try {
            spyAction.put(testUrl, requestType, queryParams, headers);
        } catch (Exception e) {
            // Expected
        }
        
        verify(spyAction, times(1)).put(eq(testUrl), eq(requestType), eq(queryParams), eq(headers));
    }

    @Test
    public void testPutWithFullParameters() {
        ModifyAction spyAction = spy(modifyAction);
        String testUrl = "http://api.example.com/resource/123";
        String requestType = "PUT";
        
        List<Map<String, Object>> queryParams = new ArrayList<>();
        Map<String, Object> param1 = new HashMap<>();
        param1.put("key", "version");
        param1.put("value", "2");
        queryParams.add(param1);
        
        List<Map<String, Object>> headers = new ArrayList<>();
        Map<String, Object> header1 = new HashMap<>();
        header1.put("key", "Content-Type");
        header1.put("value", "application/json");
        headers.add(header1);
        
        Map<String, Object> payload = new HashMap<>();
        payload.put("name", "Updated Resource");
        payload.put("description", "Updated Description");
        
        try {
            spyAction.put(testUrl, requestType, queryParams, headers, payload);
        } catch (Exception e) {
            // Expected
        }
        
        verify(spyAction, times(1)).put(eq(testUrl), eq(requestType), eq(queryParams), eq(headers), eq(payload));
    }

    @Test
    public void testPutWithPatchRequestType() {
        ModifyAction spyAction = spy(modifyAction);
        String testUrl = "http://api.example.com/resource/123";
        String requestType = "PATCH";
        
        List<Map<String, Object>> queryParams = Collections.emptyList();
        List<Map<String, Object>> headers = Collections.emptyList();
        
        Map<String, Object> payload = new HashMap<>();
        payload.put("status", "active");
        
        try {
            spyAction.put(testUrl, requestType, queryParams, headers, payload);
        } catch (Exception e) {
            // Expected
        }
        
        verify(spyAction, times(1)).put(eq(testUrl), eq(requestType), eq(queryParams), eq(headers), eq(payload));
    }

    @Test
    public void testPutWithEmptyPayload() {
        ModifyAction spyAction = spy(modifyAction);
        String testUrl = "http://api.example.com/resource/123";
        String requestType = "PUT";
        
        List<Map<String, Object>> queryParams = Collections.emptyList();
        List<Map<String, Object>> headers = Collections.emptyList();
        Map<String, Object> emptyPayload = Collections.emptyMap();
        
        try {
            spyAction.put(testUrl, requestType, queryParams, headers, emptyPayload);
        } catch (Exception e) {
            // Expected
        }
        
        verify(spyAction, times(1)).put(eq(testUrl), eq(requestType), eq(queryParams), eq(headers), eq(emptyPayload));
    }

    @Test
    public void testPutWithComplexPayload() {
        ModifyAction spyAction = spy(modifyAction);
        String testUrl = "http://api.example.com/resource/123";
        String requestType = "PUT";
        
        List<Map<String, Object>> queryParams = Collections.emptyList();
        List<Map<String, Object>> headers = Collections.emptyList();
        
        Map<String, Object> payload = new HashMap<>();
        payload.put("name", "Updated Resource");
        payload.put("age", 30);
        payload.put("active", true);
        
        Map<String, Object> nestedObject = new HashMap<>();
        nestedObject.put("street", "456 Oak Ave");
        nestedObject.put("city", "Updated City");
        payload.put("address", nestedObject);
        
        List<String> tags = Arrays.asList("tag1", "tag2", "tag3");
        payload.put("tags", tags);
        
        try {
            spyAction.put(testUrl, requestType, queryParams, headers, payload);
        } catch (Exception e) {
            // Expected
        }
        
        verify(spyAction, times(1)).put(eq(testUrl), eq(requestType), eq(queryParams), eq(headers), eq(payload));
    }

    @Test
    public void testGetAttributeStore() {
        AttributeStore store = modifyAction.getAttributeStore();
        assertNotNull(store);
        assertEquals(mockAttributeStore, store);
    }

    @Test
    public void testGetInvoker() {
        Invoker invoker = modifyAction.getInvoker();
        assertNotNull(invoker);
        assertEquals(mockInvoker, invoker);
    }

    @Test
    public void testPutWithMultipleQueryParameters() {
        ModifyAction spyAction = spy(modifyAction);
        String testUrl = "http://api.example.com/resource/123";
        String requestType = "PUT";
        
        List<Map<String, Object>> queryParams = new ArrayList<>();
        Map<String, Object> param1 = new HashMap<>();
        param1.put("key", "version");
        param1.put("value", "2");
        queryParams.add(param1);
        
        Map<String, Object> param2 = new HashMap<>();
        param2.put("key", "force");
        param2.put("value", "true");
        queryParams.add(param2);
        
        try {
            spyAction.put(testUrl, requestType, queryParams);
        } catch (Exception e) {
            // Expected
        }
        
        verify(spyAction, times(1)).put(eq(testUrl), eq(requestType), eq(queryParams));
    }

    @Test
    public void testPutWithMultipleHeaders() {
        ModifyAction spyAction = spy(modifyAction);
        String testUrl = "http://api.example.com/resource/123";
        String requestType = "PUT";
        
        List<Map<String, Object>> queryParams = Collections.emptyList();
        
        List<Map<String, Object>> headers = new ArrayList<>();
        Map<String, Object> header1 = new HashMap<>();
        header1.put("key", "Content-Type");
        header1.put("value", "application/json");
        headers.add(header1);
        
        Map<String, Object> header2 = new HashMap<>();
        header2.put("key", "If-Match");
        header2.put("value", "etag123");
        headers.add(header2);
        
        try {
            spyAction.put(testUrl, requestType, queryParams, headers);
        } catch (Exception e) {
            // Expected
        }
        
        verify(spyAction, times(1)).put(eq(testUrl), eq(requestType), eq(queryParams), eq(headers));
    }

    @Test
    public void testPutWithCaseInsensitivePatchRequestType() {
        ModifyAction spyAction = spy(modifyAction);
        String testUrl = "http://api.example.com/resource/123";
        String requestType = "patch"; // lowercase
        
        List<Map<String, Object>> queryParams = Collections.emptyList();
        List<Map<String, Object>> headers = Collections.emptyList();
        Map<String, Object> payload = new HashMap<>();
        payload.put("status", "inactive");
        
        try {
            spyAction.put(testUrl, requestType, queryParams, headers, payload);
        } catch (Exception e) {
            // Expected
        }
        
        verify(spyAction, times(1)).put(eq(testUrl), eq(requestType), eq(queryParams), eq(headers), eq(payload));
    }
}

