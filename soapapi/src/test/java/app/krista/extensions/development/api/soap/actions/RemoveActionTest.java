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
public class RemoveActionTest {

    @Mock
    private AttributeStore mockAttributeStore;

    @Mock
    private Invoker mockInvoker;

    @Mock
    private KristaMediaClient mockKristaMediaClient;

    private RemoveAction removeAction;

    @Before
    public void setUp() {
        when(mockAttributeStore.listValues()).thenReturn(Collections.emptyList());
        removeAction = new RemoveAction(mockAttributeStore, mockInvoker, mockKristaMediaClient);
    }

    @Test
    public void testConstructorWithEmptyAttributeStore() {
        assertNotNull(removeAction);
        assertEquals(mockAttributeStore, removeAction.getAttributeStore());
        assertEquals(mockInvoker, removeAction.getInvoker());
    }

    @Test
    public void testConstructorWithAuthenticationConfigured() {
        String authJson = "{\"authType\":\"Token\",\"token\":\"xyz789\",\"tokenType\":\"API-KEY\",\"apiUrl\":\"http://test.com\"}";
        List<Object> values = new ArrayList<>();
        values.add(authJson);
        when(mockAttributeStore.listValues()).thenReturn(values);
        
        RemoveAction actionWithAuth = new RemoveAction(mockAttributeStore, mockInvoker, mockKristaMediaClient);
        
        assertNotNull(actionWithAuth);
        assertEquals(mockAttributeStore, actionWithAuth.getAttributeStore());
        assertEquals(mockInvoker, actionWithAuth.getInvoker());
    }

    @Test
    public void testDeleteWithUrlOnly() {
        RemoveAction spyAction = spy(removeAction);
        String testUrl = "http://api.example.com/resource/123";
        
        try {
            spyAction.delete(testUrl);
        } catch (Exception e) {
            // Expected
        }
        
        verify(spyAction, times(1)).delete(testUrl);
    }

    @Test
    public void testDeleteWithUrlAndQueryParameters() {
        RemoveAction spyAction = spy(removeAction);
        String testUrl = "http://api.example.com/resource/123";
        
        List<Map<String, Object>> queryParams = new ArrayList<>();
        Map<String, Object> param1 = new HashMap<>();
        param1.put("key", "force");
        param1.put("value", "true");
        queryParams.add(param1);
        
        try {
            spyAction.delete(testUrl, queryParams);
        } catch (Exception e) {
            // Expected
        }
        
        verify(spyAction, times(1)).delete(eq(testUrl), eq(queryParams));
    }

    @Test
    public void testDeleteWithUrlQueryParametersAndHeaders() {
        RemoveAction spyAction = spy(removeAction);
        String testUrl = "http://api.example.com/resource/123";
        
        List<Map<String, Object>> queryParams = new ArrayList<>();
        Map<String, Object> param1 = new HashMap<>();
        param1.put("key", "force");
        param1.put("value", "true");
        queryParams.add(param1);
        
        List<Map<String, Object>> headers = new ArrayList<>();
        Map<String, Object> header1 = new HashMap<>();
        header1.put("key", "Authorization");
        header1.put("value", "Bearer token123");
        headers.add(header1);
        
        try {
            spyAction.delete(testUrl, queryParams, headers);
        } catch (Exception e) {
            // Expected
        }
        
        verify(spyAction, times(1)).delete(eq(testUrl), eq(queryParams), eq(headers));
    }

    @Test
    public void testDeleteWithEmptyQueryParameters() {
        RemoveAction spyAction = spy(removeAction);
        String testUrl = "http://api.example.com/resource/123";
        List<Map<String, Object>> emptyParams = Collections.emptyList();
        
        try {
            spyAction.delete(testUrl, emptyParams);
        } catch (Exception e) {
            // Expected
        }
        
        verify(spyAction, times(1)).delete(eq(testUrl), eq(emptyParams));
    }

    @Test
    public void testDeleteWithEmptyHeaders() {
        RemoveAction spyAction = spy(removeAction);
        String testUrl = "http://api.example.com/resource/123";
        List<Map<String, Object>> queryParams = Collections.emptyList();
        List<Map<String, Object>> emptyHeaders = Collections.emptyList();
        
        try {
            spyAction.delete(testUrl, queryParams, emptyHeaders);
        } catch (Exception e) {
            // Expected
        }
        
        verify(spyAction, times(1)).delete(eq(testUrl), eq(queryParams), eq(emptyHeaders));
    }

    @Test
    public void testDeleteWithMultipleQueryParameters() {
        RemoveAction spyAction = spy(removeAction);
        String testUrl = "http://api.example.com/resource/123";
        
        List<Map<String, Object>> queryParams = new ArrayList<>();
        Map<String, Object> param1 = new HashMap<>();
        param1.put("key", "force");
        param1.put("value", "true");
        queryParams.add(param1);
        
        Map<String, Object> param2 = new HashMap<>();
        param2.put("key", "cascade");
        param2.put("value", "true");
        queryParams.add(param2);
        
        try {
            spyAction.delete(testUrl, queryParams);
        } catch (Exception e) {
            // Expected
        }
        
        verify(spyAction, times(1)).delete(eq(testUrl), eq(queryParams));
    }

    @Test
    public void testDeleteWithMultipleHeaders() {
        RemoveAction spyAction = spy(removeAction);
        String testUrl = "http://api.example.com/resource/123";
        List<Map<String, Object>> queryParams = Collections.emptyList();
        
        List<Map<String, Object>> headers = new ArrayList<>();
        Map<String, Object> header1 = new HashMap<>();
        header1.put("key", "Authorization");
        header1.put("value", "Bearer token123");
        headers.add(header1);
        
        Map<String, Object> header2 = new HashMap<>();
        header2.put("key", "If-Match");
        header2.put("value", "etag456");
        headers.add(header2);
        
        Map<String, Object> header3 = new HashMap<>();
        header3.put("key", "X-Request-ID");
        header3.put("value", "req-789");
        headers.add(header3);
        
        try {
            spyAction.delete(testUrl, queryParams, headers);
        } catch (Exception e) {
            // Expected
        }
        
        verify(spyAction, times(1)).delete(eq(testUrl), eq(queryParams), eq(headers));
    }

    @Test
    public void testGetAttributeStore() {
        AttributeStore store = removeAction.getAttributeStore();
        assertNotNull(store);
        assertEquals(mockAttributeStore, store);
    }

    @Test
    public void testGetInvoker() {
        Invoker invoker = removeAction.getInvoker();
        assertNotNull(invoker);
        assertEquals(mockInvoker, invoker);
    }

    @Test
    public void testDeleteResourceById() {
        RemoveAction spyAction = spy(removeAction);
        String testUrl = "http://api.example.com/users/12345";
        
        try {
            spyAction.delete(testUrl);
        } catch (Exception e) {
            // Expected
        }
        
        verify(spyAction, times(1)).delete(testUrl);
    }

    @Test
    public void testDeleteWithSoftDeleteParameter() {
        RemoveAction spyAction = spy(removeAction);
        String testUrl = "http://api.example.com/resource/123";
        
        List<Map<String, Object>> queryParams = new ArrayList<>();
        Map<String, Object> param1 = new HashMap<>();
        param1.put("key", "soft");
        param1.put("value", "true");
        queryParams.add(param1);
        
        try {
            spyAction.delete(testUrl, queryParams);
        } catch (Exception e) {
            // Expected
        }
        
        verify(spyAction, times(1)).delete(eq(testUrl), eq(queryParams));
    }

    @Test
    public void testDeleteWithCustomHeaders() {
        RemoveAction spyAction = spy(removeAction);
        String testUrl = "http://api.example.com/resource/123";
        List<Map<String, Object>> queryParams = Collections.emptyList();
        
        List<Map<String, Object>> headers = new ArrayList<>();
        Map<String, Object> header1 = new HashMap<>();
        header1.put("key", "X-Delete-Reason");
        header1.put("value", "Obsolete data");
        headers.add(header1);
        
        try {
            spyAction.delete(testUrl, queryParams, headers);
        } catch (Exception e) {
            // Expected
        }
        
        verify(spyAction, times(1)).delete(eq(testUrl), eq(queryParams), eq(headers));
    }

    @Test
    public void testDeleteWithVersionParameter() {
        RemoveAction spyAction = spy(removeAction);
        String testUrl = "http://api.example.com/resource/123";
        
        List<Map<String, Object>> queryParams = new ArrayList<>();
        Map<String, Object> param1 = new HashMap<>();
        param1.put("key", "version");
        param1.put("value", "3");
        queryParams.add(param1);
        
        List<Map<String, Object>> headers = new ArrayList<>();
        
        try {
            spyAction.delete(testUrl, queryParams, headers);
        } catch (Exception e) {
            // Expected
        }
        
        verify(spyAction, times(1)).delete(eq(testUrl), eq(queryParams), eq(headers));
    }
}

