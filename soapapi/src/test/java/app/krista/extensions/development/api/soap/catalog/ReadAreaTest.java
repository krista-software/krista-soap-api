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

import app.krista.extensions.development.api.soap.actions.ReadAction;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.*;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class ReadAreaTest {

    @Mock
    private ReadAction mockReadAction;

    private ReadArea readArea;

    @Before
    public void setUp() {
        readArea = new ReadArea(mockReadAction);
    }

    @Test
    public void testConstructor() {
        assertNotNull(readArea);
    }

    @Test
    public void testGet() {
        String url = "http://test.com/api/resource";
        Map<String, Object> expectedResponse = new HashMap<>();
        expectedResponse.put("status", "success");

        when(mockReadAction.get(url, Collections.emptyList(), Collections.emptyList())).thenReturn(expectedResponse);

        Map<String, Object> result = readArea.get(url);

        assertNotNull(result);
        assertEquals("success", result.get("status"));
        verify(mockReadAction, times(1)).get(url, Collections.emptyList(), Collections.emptyList());
    }

    @Test
    public void testGetWithException() {
        String url = "http://test.com/api/resource";

        when(mockReadAction.get(url, Collections.emptyList(), Collections.emptyList())).thenThrow(new RuntimeException("Connection failed"));

        Map<String, Object> result = readArea.get(url);

        assertNotNull(result);
        assertTrue(result.containsKey("Response Info"));
        verify(mockReadAction, times(1)).get(url, Collections.emptyList(), Collections.emptyList());
    }

    @Test
    public void testGetWithFilters() {
        String url = "http://test.com/api/resource";
        List<Map<String, Object>> queryParameters = new ArrayList<>();
        Map<String, Object> param = new HashMap<>();
        param.put("key", "status");
        param.put("value", "active");
        queryParameters.add(param);

        Map<String, Object> expectedResponse = new HashMap<>();
        expectedResponse.put("data", "filtered");

        when(mockReadAction.get(url, queryParameters, Collections.emptyList())).thenReturn(expectedResponse);

        Map<String, Object> result = readArea.getWithFilters(url, queryParameters);

        assertNotNull(result);
        assertEquals("filtered", result.get("data"));
        verify(mockReadAction, times(1)).get(url, queryParameters, Collections.emptyList());
    }

    @Test
    public void testGetWithFiltersException() {
        String url = "http://test.com/api/resource";
        List<Map<String, Object>> queryParameters = Collections.emptyList();

        when(mockReadAction.get(url, queryParameters, Collections.emptyList())).thenThrow(new RuntimeException("Invalid parameters"));

        Map<String, Object> result = readArea.getWithFilters(url, queryParameters);

        assertNotNull(result);
        assertTrue(result.containsKey("Response Info"));
        verify(mockReadAction, times(1)).get(url, queryParameters, Collections.emptyList());
    }

    @Test
    public void testGetWithHeaders() {
        String url = "http://test.com/api/resource";
        List<Map<String, Object>> headers = new ArrayList<>();
        Map<String, Object> header = new HashMap<>();
        header.put("key", "Authorization");
        header.put("value", "Bearer token123");
        headers.add(header);

        Map<String, Object> expectedResponse = new HashMap<>();
        expectedResponse.put("authenticated", true);

        when(mockReadAction.get(url, Collections.emptyList(), headers)).thenReturn(expectedResponse);

        Map<String, Object> result = readArea.getWithHeaders(url, headers);

        assertNotNull(result);
        assertEquals(true, result.get("authenticated"));
        verify(mockReadAction, times(1)).get(url, Collections.emptyList(), headers);
    }

    @Test
    public void testGetWithHeadersException() {
        String url = "http://test.com/api/resource";
        List<Map<String, Object>> headers = Collections.emptyList();

        when(mockReadAction.get(url, Collections.emptyList(), headers)).thenThrow(new RuntimeException("Unauthorized"));

        Map<String, Object> result = readArea.getWithHeaders(url, headers);

        assertNotNull(result);
        assertTrue(result.containsKey("Response Info"));
        verify(mockReadAction, times(1)).get(url, Collections.emptyList(), headers);
    }

    @Test
    public void testGetWithFiltersAndHeaders() {
        String url = "http://test.com/api/resource";
        List<Map<String, Object>> queryParameters = new ArrayList<>();
        Map<String, Object> param = new HashMap<>();
        param.put("key", "limit");
        param.put("value", "10");
        queryParameters.add(param);

        List<Map<String, Object>> headers = new ArrayList<>();
        Map<String, Object> header = new HashMap<>();
        header.put("key", "Content-Type");
        header.put("value", "application/json");
        headers.add(header);

        Map<String, Object> expectedResponse = new HashMap<>();
        expectedResponse.put("count", 10);

        when(mockReadAction.get(url, queryParameters, headers)).thenReturn(expectedResponse);

        Map<String, Object> result = readArea.getWithFiltersAndHeaders(url, queryParameters, headers);

        assertNotNull(result);
        assertEquals(10, result.get("count"));
        verify(mockReadAction, times(1)).get(url, queryParameters, headers);
    }

    @Test
    public void testGetWithFiltersAndHeadersException() {
        String url = "http://test.com/api/resource";
        List<Map<String, Object>> queryParameters = Collections.emptyList();
        List<Map<String, Object>> headers = Collections.emptyList();

        when(mockReadAction.get(url, queryParameters, headers)).thenThrow(new RuntimeException("Server error"));

        Map<String, Object> result = readArea.getWithFiltersAndHeaders(url, queryParameters, headers);

        assertNotNull(result);
        assertTrue(result.containsKey("Response Info"));
        verify(mockReadAction, times(1)).get(url, queryParameters, headers);
    }

    @Test
    public void testGetResponseAsAFile() {
        String url = "http://test.com/api/download";
        List<Map<String, Object>> filters = new ArrayList<>();
        List<Map<String, Object>> headers = new ArrayList<>();

        Map<String, Object> expectedResponse = new HashMap<>();
        expectedResponse.put("file", "data");

        when(mockReadAction.getPostResponseAsFile(url, filters, headers)).thenReturn(expectedResponse);

        Map<String, Object> result = readArea.getResponseAsAFile(url, filters, headers);

        assertNotNull(result);
        assertEquals("data", result.get("file"));
        verify(mockReadAction, times(1)).getPostResponseAsFile(url, filters, headers);
    }

    @Test
    public void testGetResponseAsAFileException() {
        String url = "http://test.com/api/download";
        List<Map<String, Object>> filters = Collections.emptyList();
        List<Map<String, Object>> headers = Collections.emptyList();

        when(mockReadAction.getPostResponseAsFile(url, filters, headers)).thenThrow(new RuntimeException("Download failed"));

        Map<String, Object> result = readArea.getResponseAsAFile(url, filters, headers);

        assertNotNull(result);
        assertTrue(result.containsKey("Response Info"));
        verify(mockReadAction, times(1)).getPostResponseAsFile(url, filters, headers);
    }

    @Test
    public void testGetWithNullUrl() {
        when(mockReadAction.get(null, Collections.emptyList(), Collections.emptyList())).thenThrow(new IllegalArgumentException("URL cannot be null"));

        Map<String, Object> result = readArea.get(null);

        assertNotNull(result);
        assertTrue(result.containsKey("Response Info"));
        verify(mockReadAction, times(1)).get(null, Collections.emptyList(), Collections.emptyList());
    }

    @Test
    public void testGetWithEmptyUrl() {
        String url = "";
        Map<String, Object> expectedResponse = new HashMap<>();
        expectedResponse.put("error", "Invalid URL");

        when(mockReadAction.get(url, Collections.emptyList(), Collections.emptyList())).thenReturn(expectedResponse);

        Map<String, Object> result = readArea.get(url);

        assertNotNull(result);
        verify(mockReadAction, times(1)).get(url, Collections.emptyList(), Collections.emptyList());
    }
}

