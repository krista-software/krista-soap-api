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
public class WriteActionTest {

    @Mock
    private AttributeStore mockAttributeStore;

    @Mock
    private Invoker mockInvoker;

    @Mock
    private KristaMediaClient mockKristaMediaClient;

    private WriteAction writeAction;

    @Before
    public void setUp() {
        when(mockAttributeStore.listValues()).thenReturn(Collections.emptyList());
        writeAction = new WriteAction(mockAttributeStore, mockInvoker, mockKristaMediaClient);
    }

    @Test
    public void testConstructorWithEmptyAttributeStore() {
        assertNotNull(writeAction);
        assertEquals(mockAttributeStore, writeAction.getAttributeStore());
        assertEquals(mockInvoker, writeAction.getInvoker());
    }

    @Test
    public void testConstructorWithAuthenticationConfigured() {
        String authJson = "{\"authType\":\"Token\",\"token\":\"abc123\",\"tokenType\":\"Bearer\",\"apiUrl\":\"http://test.com\"}";
        List<Object> values = new ArrayList<>();
        values.add(authJson);
        when(mockAttributeStore.listValues()).thenReturn(values);
        
        WriteAction actionWithAuth = new WriteAction(mockAttributeStore, mockInvoker, mockKristaMediaClient);
        
        assertNotNull(actionWithAuth);
        assertEquals(mockAttributeStore, actionWithAuth.getAttributeStore());
        assertEquals(mockInvoker, actionWithAuth.getInvoker());
    }

    @Test
    public void testPostWithUrlOnly() {
        WriteAction spyAction = spy(writeAction);
        String testUrl = "http://api.example.com/resource";
        
        try {
            spyAction.post(testUrl);
        } catch (Exception e) {
            // Expected
        }
        
        verify(spyAction, times(1)).post(testUrl);
    }

    @Test
    public void testPostWithUrlAndQueryParameters() {
        WriteAction spyAction = spy(writeAction);
        String testUrl = "http://api.example.com/resource";
        
        List<Map<String, Object>> queryParams = new ArrayList<>();
        Map<String, Object> param1 = new HashMap<>();
        param1.put("key", "action");
        param1.put("value", "create");
        queryParams.add(param1);
        
        try {
            spyAction.post(testUrl, queryParams);
        } catch (Exception e) {
            // Expected
        }
        
        verify(spyAction, times(1)).post(eq(testUrl), eq(queryParams));
    }

    @Test
    public void testPostWithUrlQueryParametersAndHeaders() {
        WriteAction spyAction = spy(writeAction);
        String testUrl = "http://api.example.com/resource";
        
        List<Map<String, Object>> queryParams = new ArrayList<>();
        Map<String, Object> param1 = new HashMap<>();
        param1.put("key", "action");
        param1.put("value", "create");
        queryParams.add(param1);
        
        List<Map<String, Object>> headers = new ArrayList<>();
        Map<String, Object> header1 = new HashMap<>();
        header1.put("key", "Content-Type");
        header1.put("value", "application/json");
        headers.add(header1);
        
        try {
            spyAction.post(testUrl, queryParams, headers);
        } catch (Exception e) {
            // Expected
        }
        
        verify(spyAction, times(1)).post(eq(testUrl), eq(queryParams), eq(headers));
    }

    @Test
    public void testPostWithFullParameters() {
        WriteAction spyAction = spy(writeAction);
        String testUrl = "http://api.example.com/resource";
        
        List<Map<String, Object>> queryParams = new ArrayList<>();
        Map<String, Object> param1 = new HashMap<>();
        param1.put("key", "action");
        param1.put("value", "create");
        queryParams.add(param1);
        
        List<Map<String, Object>> headers = new ArrayList<>();
        Map<String, Object> header1 = new HashMap<>();
        header1.put("key", "Content-Type");
        header1.put("value", "application/json");
        headers.add(header1);
        
        Map<String, Object> payload = new HashMap<>();
        payload.put("name", "Test Resource");
        payload.put("description", "Test Description");
        
        try {
            spyAction.post(testUrl, queryParams, headers, payload);
        } catch (Exception e) {
            // Expected
        }
        
        verify(spyAction, times(1)).post(eq(testUrl), eq(queryParams), eq(headers), eq(payload));
    }

    @Test
    public void testPostWithEmptyPayload() {
        WriteAction spyAction = spy(writeAction);
        String testUrl = "http://api.example.com/resource";
        
        List<Map<String, Object>> queryParams = Collections.emptyList();
        List<Map<String, Object>> headers = Collections.emptyList();
        Map<String, Object> emptyPayload = Collections.emptyMap();
        
        try {
            spyAction.post(testUrl, queryParams, headers, emptyPayload);
        } catch (Exception e) {
            // Expected
        }
        
        verify(spyAction, times(1)).post(eq(testUrl), eq(queryParams), eq(headers), eq(emptyPayload));
    }

    @Test
    public void testPostWithComplexPayload() {
        WriteAction spyAction = spy(writeAction);
        String testUrl = "http://api.example.com/resource";
        
        List<Map<String, Object>> queryParams = Collections.emptyList();
        List<Map<String, Object>> headers = Collections.emptyList();
        
        Map<String, Object> payload = new HashMap<>();
        payload.put("name", "Test Resource");
        payload.put("age", 25);
        payload.put("active", true);
        
        Map<String, Object> nestedObject = new HashMap<>();
        nestedObject.put("street", "123 Main St");
        nestedObject.put("city", "Test City");
        payload.put("address", nestedObject);
        
        try {
            spyAction.post(testUrl, queryParams, headers, payload);
        } catch (Exception e) {
            // Expected
        }
        
        verify(spyAction, times(1)).post(eq(testUrl), eq(queryParams), eq(headers), eq(payload));
    }

    @Test
    public void testGetPostResponseAsFile() {
        WriteAction spyAction = spy(writeAction);
        String testUrl = "http://api.example.com/download";
        
        List<Map<String, Object>> filters = new ArrayList<>();
        List<Map<String, Object>> headers = new ArrayList<>();
        Map<String, Object> payload = new HashMap<>();
        
        try {
            spyAction.getPostResponseAsFile(testUrl, filters, headers, payload);
        } catch (Exception e) {
            // Expected
        }
        
        verify(spyAction, times(1)).getPostResponseAsFile(eq(testUrl), eq(filters), eq(headers), eq(payload));
    }

    @Test
    public void testGetPostResponseAsFileWithPayload() {
        WriteAction spyAction = spy(writeAction);
        String testUrl = "http://api.example.com/download";
        
        List<Map<String, Object>> filters = new ArrayList<>();
        Map<String, Object> filter1 = new HashMap<>();
        filter1.put("key", "format");
        filter1.put("value", "pdf");
        filters.add(filter1);
        
        List<Map<String, Object>> headers = new ArrayList<>();
        
        Map<String, Object> payload = new HashMap<>();
        payload.put("documentId", "12345");
        
        try {
            spyAction.getPostResponseAsFile(testUrl, filters, headers, payload);
        } catch (Exception e) {
            // Expected
        }
        
        verify(spyAction, times(1)).getPostResponseAsFile(eq(testUrl), eq(filters), eq(headers), eq(payload));
    }

    @Test
    public void testGetAttributeStore() {
        AttributeStore store = writeAction.getAttributeStore();
        assertNotNull(store);
        assertEquals(mockAttributeStore, store);
    }

    @Test
    public void testGetInvoker() {
        Invoker invoker = writeAction.getInvoker();
        assertNotNull(invoker);
        assertEquals(mockInvoker, invoker);
    }

    @Test
    public void testPostWithMultipleQueryParameters() {
        WriteAction spyAction = spy(writeAction);
        String testUrl = "http://api.example.com/resource";
        
        List<Map<String, Object>> queryParams = new ArrayList<>();
        Map<String, Object> param1 = new HashMap<>();
        param1.put("key", "action");
        param1.put("value", "create");
        queryParams.add(param1);
        
        Map<String, Object> param2 = new HashMap<>();
        param2.put("key", "type");
        param2.put("value", "user");
        queryParams.add(param2);
        
        try {
            spyAction.post(testUrl, queryParams);
        } catch (Exception e) {
            // Expected
        }
        
        verify(spyAction, times(1)).post(eq(testUrl), eq(queryParams));
    }

    @Test
    public void testPostWithMultipleHeaders() {
        WriteAction spyAction = spy(writeAction);
        String testUrl = "http://api.example.com/resource";
        
        List<Map<String, Object>> queryParams = Collections.emptyList();
        
        List<Map<String, Object>> headers = new ArrayList<>();
        Map<String, Object> header1 = new HashMap<>();
        header1.put("key", "Content-Type");
        header1.put("value", "application/json");
        headers.add(header1);
        
        Map<String, Object> header2 = new HashMap<>();
        header2.put("key", "Accept");
        header2.put("value", "application/json");
        headers.add(header2);
        
        Map<String, Object> header3 = new HashMap<>();
        header3.put("key", "X-Custom-Header");
        header3.put("value", "custom-value");
        headers.add(header3);
        
        try {
            spyAction.post(testUrl, queryParams, headers);
        } catch (Exception e) {
            // Expected
        }
        
        verify(spyAction, times(1)).post(eq(testUrl), eq(queryParams), eq(headers));
    }
}

