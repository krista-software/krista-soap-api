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

package app.krista.extensions.development.api.soap.catalog;

import app.krista.extensions.development.api.soap.actions.RemoveAction;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.*;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class DeleteAreaTest {

    @Mock
    private RemoveAction mockRemoveAction;

    private DeleteArea deleteArea;

    @Before
    public void setUp() {
        deleteArea = new DeleteArea(mockRemoveAction);
    }

    @Test
    public void testConstructor() {
        assertNotNull(deleteArea);
    }

    @Test
    public void testRemove() {
        String url = "http://test.com/api/resource/123";
        Map<String, Object> expectedResponse = new HashMap<>();
        expectedResponse.put("deleted", true);

        when(mockRemoveAction.delete(url)).thenReturn(expectedResponse);

        Map<String, Object> result = deleteArea.remove(url);

        assertNotNull(result);
        assertEquals(true, result.get("deleted"));
        verify(mockRemoveAction, times(1)).delete(url);
    }

    @Test
    public void testRemoveException() {
        String url = "http://test.com/api/resource/123";

        when(mockRemoveAction.delete(url)).thenThrow(new RuntimeException("Delete failed"));

        Map<String, Object> result = deleteArea.remove(url);

        assertNotNull(result);
        assertTrue(result.containsKey("Response Info"));
        verify(mockRemoveAction, times(1)).delete(url);
    }

    @Test
    public void testRemoveWithFilters() {
        String url = "http://test.com/api/resource";
        List<Map<String, Object>> queryParameters = new ArrayList<>();
        Map<String, Object> param = new HashMap<>();
        param.put("key", "status");
        param.put("value", "inactive");
        queryParameters.add(param);

        Map<String, Object> expectedResponse = new HashMap<>();
        expectedResponse.put("count", 5);

        when(mockRemoveAction.delete(url, queryParameters)).thenReturn(expectedResponse);

        Map<String, Object> result = deleteArea.removeWithFilters(url, queryParameters);

        assertNotNull(result);
        assertEquals(5, result.get("count"));
        verify(mockRemoveAction, times(1)).delete(url, queryParameters);
    }

    @Test
    public void testRemoveWithFiltersException() {
        String url = "http://test.com/api/resource";
        List<Map<String, Object>> queryParameters = Collections.emptyList();

        when(mockRemoveAction.delete(url, queryParameters)).thenThrow(new RuntimeException("Bad request"));

        Map<String, Object> result = deleteArea.removeWithFilters(url, queryParameters);

        assertNotNull(result);
        assertTrue(result.containsKey("Response Info"));
        verify(mockRemoveAction, times(1)).delete(url, queryParameters);
    }

    @Test
    public void testRemoveWithHeaders() {
        String url = "http://test.com/api/resource/456";
        List<Map<String, Object>> headers = new ArrayList<>();
        Map<String, Object> header = new HashMap<>();
        header.put("key", "If-Match");
        header.put("value", "etag456");
        headers.add(header);

        Map<String, Object> expectedResponse = new HashMap<>();
        expectedResponse.put("success", true);

        when(mockRemoveAction.delete(url, Collections.emptyList(), headers)).thenReturn(expectedResponse);

        Map<String, Object> result = deleteArea.removeWithHeaders(url, headers);

        assertNotNull(result);
        assertEquals(true, result.get("success"));
        verify(mockRemoveAction, times(1)).delete(url, Collections.emptyList(), headers);
    }

    @Test
    public void testRemoveWithHeadersException() {
        String url = "http://test.com/api/resource/456";
        List<Map<String, Object>> headers = Collections.emptyList();

        when(mockRemoveAction.delete(url, Collections.emptyList(), headers))
                .thenThrow(new RuntimeException("Precondition failed"));

        Map<String, Object> result = deleteArea.removeWithHeaders(url, headers);

        assertNotNull(result);
        assertTrue(result.containsKey("Response Info"));
        verify(mockRemoveAction, times(1)).delete(url, Collections.emptyList(), headers);
    }

    @Test
    public void testRemoveWithFiltersAndHeaders() {
        String url = "http://test.com/api/resource";
        List<Map<String, Object>> queryParameters = new ArrayList<>();
        Map<String, Object> param = new HashMap<>();
        param.put("key", "type");
        param.put("value", "temp");
        queryParameters.add(param);

        List<Map<String, Object>> headers = new ArrayList<>();
        Map<String, Object> header = new HashMap<>();
        header.put("key", "Authorization");
        header.put("value", "Bearer token");
        headers.add(header);

        Map<String, Object> expectedResponse = new HashMap<>();
        expectedResponse.put("removed", 10);

        when(mockRemoveAction.delete(url, queryParameters, headers)).thenReturn(expectedResponse);

        Map<String, Object> result = deleteArea.removeWithFiltersAndHeaders(url, queryParameters, headers);

        assertNotNull(result);
        assertEquals(10, result.get("removed"));
        verify(mockRemoveAction, times(1)).delete(url, queryParameters, headers);
    }

    @Test
    public void testRemoveWithFiltersAndHeadersException() {
        String url = "http://test.com/api/resource";
        List<Map<String, Object>> queryParameters = Collections.emptyList();
        List<Map<String, Object>> headers = Collections.emptyList();

        when(mockRemoveAction.delete(url, queryParameters, headers))
                .thenThrow(new RuntimeException("Forbidden"));

        Map<String, Object> result = deleteArea.removeWithFiltersAndHeaders(url, queryParameters, headers);

        assertNotNull(result);
        assertTrue(result.containsKey("Response Info"));
        verify(mockRemoveAction, times(1)).delete(url, queryParameters, headers);
    }

    @Test
    public void testRemoveWithNullUrl() {
        when(mockRemoveAction.delete(null)).thenThrow(new IllegalArgumentException("URL cannot be null"));

        Map<String, Object> result = deleteArea.remove(null);

        assertNotNull(result);
        assertTrue(result.containsKey("Response Info"));
        verify(mockRemoveAction, times(1)).delete(null);
    }

    @Test
    public void testRemoveWithEmptyUrl() {
        String url = "";
        Map<String, Object> expectedResponse = new HashMap<>();
        expectedResponse.put("error", "Invalid URL");

        when(mockRemoveAction.delete(url)).thenReturn(expectedResponse);

        Map<String, Object> result = deleteArea.remove(url);

        assertNotNull(result);
        verify(mockRemoveAction, times(1)).delete(url);
    }

    @Test
    public void testRemoveMultipleFilters() {
        String url = "http://test.com/api/resource";
        List<Map<String, Object>> queryParameters = new ArrayList<>();
        
        Map<String, Object> param1 = new HashMap<>();
        param1.put("key", "status");
        param1.put("value", "archived");
        queryParameters.add(param1);
        
        Map<String, Object> param2 = new HashMap<>();
        param2.put("key", "age");
        param2.put("value", "30");
        queryParameters.add(param2);

        Map<String, Object> expectedResponse = new HashMap<>();
        expectedResponse.put("deleted", 3);

        when(mockRemoveAction.delete(url, queryParameters)).thenReturn(expectedResponse);

        Map<String, Object> result = deleteArea.removeWithFilters(url, queryParameters);

        assertNotNull(result);
        assertEquals(3, result.get("deleted"));
        verify(mockRemoveAction, times(1)).delete(url, queryParameters);
    }

    @Test
    public void testRemoveMultipleHeaders() {
        String url = "http://test.com/api/resource/789";
        List<Map<String, Object>> headers = new ArrayList<>();
        
        Map<String, Object> header1 = new HashMap<>();
        header1.put("key", "If-Match");
        header1.put("value", "etag789");
        headers.add(header1);
        
        Map<String, Object> header2 = new HashMap<>();
        header2.put("key", "X-Request-ID");
        header2.put("value", "req-123");
        headers.add(header2);

        Map<String, Object> expectedResponse = new HashMap<>();
        expectedResponse.put("success", true);

        when(mockRemoveAction.delete(url, Collections.emptyList(), headers)).thenReturn(expectedResponse);

        Map<String, Object> result = deleteArea.removeWithHeaders(url, headers);

        assertNotNull(result);
        assertEquals(true, result.get("success"));
        verify(mockRemoveAction, times(1)).delete(url, Collections.emptyList(), headers);
    }
}

