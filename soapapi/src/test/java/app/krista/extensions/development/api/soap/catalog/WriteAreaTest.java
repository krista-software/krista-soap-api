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

import app.krista.extensions.development.api.soap.actions.WriteAction;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.*;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class WriteAreaTest {

    @Mock
    private WriteAction mockWriteAction;

    private WriteArea writeArea;

    @Before
    public void setUp() {
        writeArea = new WriteArea(mockWriteAction);
    }

    @Test
    public void testConstructor() {
        assertNotNull(writeArea);
    }

    @Test
    public void testPost() {
        String url = "http://test.com/api/resource";
        Map<String, Object> payload = new HashMap<>();
        payload.put("name", "test");

        Map<String, Object> expectedResponse = new HashMap<>();
        expectedResponse.put("id", "123");

        when(mockWriteAction.post(url, Collections.emptyList(), Collections.emptyList(), payload)).thenReturn(expectedResponse);

        Map<String, Object> result = writeArea.post(url, payload);

        assertNotNull(result);
        assertEquals("123", result.get("id"));
        verify(mockWriteAction, times(1)).post(url, Collections.emptyList(), Collections.emptyList(), payload);
    }

    @Test
    public void testPostException() {
        String url = "http://test.com/api/resource";
        Map<String, Object> payload = new HashMap<>();

        when(mockWriteAction.post(url, Collections.emptyList(), Collections.emptyList(), payload))
                .thenThrow(new RuntimeException("Server error"));

        Map<String, Object> result = writeArea.post(url, payload);

        assertNotNull(result);
        assertTrue(result.containsKey("Response Info"));
        verify(mockWriteAction, times(1)).post(url, Collections.emptyList(), Collections.emptyList(), payload);
    }

    @Test
    public void testPostWithHeaders() {
        String url = "http://test.com/api/resource";
        Map<String, Object> payload = new HashMap<>();
        payload.put("data", "value");

        List<Map<String, Object>> headers = new ArrayList<>();
        Map<String, Object> header = new HashMap<>();
        header.put("key", "Content-Type");
        header.put("value", "application/json");
        headers.add(header);

        Map<String, Object> expectedResponse = new HashMap<>();
        expectedResponse.put("created", true);

        when(mockWriteAction.post(url, Collections.emptyList(), headers, payload)).thenReturn(expectedResponse);

        Map<String, Object> result = writeArea.postWithHeaders(url, payload, headers);

        assertNotNull(result);
        assertEquals(true, result.get("created"));
        verify(mockWriteAction, times(1)).post(url, Collections.emptyList(), headers, payload);
    }

    @Test
    public void testPostWithHeadersException() {
        String url = "http://test.com/api/resource";
        Map<String, Object> payload = new HashMap<>();
        List<Map<String, Object>> headers = Collections.emptyList();

        when(mockWriteAction.post(url, Collections.emptyList(), headers, payload))
                .thenThrow(new RuntimeException("Unauthorized"));

        Map<String, Object> result = writeArea.postWithHeaders(url, payload, headers);

        assertNotNull(result);
        assertTrue(result.containsKey("Response Info"));
        verify(mockWriteAction, times(1)).post(url, Collections.emptyList(), headers, payload);
    }

    @Test
    public void testPostWithFilter() {
        String url = "http://test.com/api/resource";
        Map<String, Object> payload = new HashMap<>();
        payload.put("status", "active");

        List<Map<String, Object>> queryParameters = new ArrayList<>();
        Map<String, Object> param = new HashMap<>();
        param.put("key", "version");
        param.put("value", "2");
        queryParameters.add(param);

        Map<String, Object> expectedResponse = new HashMap<>();
        expectedResponse.put("updated", true);

        when(mockWriteAction.post(url, queryParameters, Collections.emptyList(), payload)).thenReturn(expectedResponse);

        Map<String, Object> result = writeArea.postWithFilter(url, payload, queryParameters);

        assertNotNull(result);
        assertEquals(true, result.get("updated"));
        verify(mockWriteAction, times(1)).post(url, queryParameters, Collections.emptyList(), payload);
    }

    @Test
    public void testPostWithFilterException() {
        String url = "http://test.com/api/resource";
        Map<String, Object> payload = new HashMap<>();
        List<Map<String, Object>> queryParameters = Collections.emptyList();

        when(mockWriteAction.post(url, queryParameters, Collections.emptyList(), payload))
                .thenThrow(new RuntimeException("Bad request"));

        Map<String, Object> result = writeArea.postWithFilter(url, payload, queryParameters);

        assertNotNull(result);
        assertTrue(result.containsKey("Response Info"));
        verify(mockWriteAction, times(1)).post(url, queryParameters, Collections.emptyList(), payload);
    }

    @Test
    public void testPostWithFilterAndHeader() {
        String url = "http://test.com/api/resource";
        Map<String, Object> payload = new HashMap<>();
        payload.put("name", "test");

        List<Map<String, Object>> queryParameters = new ArrayList<>();
        Map<String, Object> param = new HashMap<>();
        param.put("key", "type");
        param.put("value", "json");
        queryParameters.add(param);

        List<Map<String, Object>> headers = new ArrayList<>();
        Map<String, Object> header = new HashMap<>();
        header.put("key", "Authorization");
        header.put("value", "Bearer token");
        headers.add(header);

        Map<String, Object> expectedResponse = new HashMap<>();
        expectedResponse.put("success", true);

        when(mockWriteAction.post(url, queryParameters, headers, payload)).thenReturn(expectedResponse);

        Map<String, Object> result = writeArea.postWithFilterAndHeader(url, payload, queryParameters, headers);

        assertNotNull(result);
        assertEquals(true, result.get("success"));
        verify(mockWriteAction, times(1)).post(url, queryParameters, headers, payload);
    }

    @Test
    public void testPostWithFilterAndHeaderException() {
        String url = "http://test.com/api/resource";
        Map<String, Object> payload = new HashMap<>();
        List<Map<String, Object>> queryParameters = Collections.emptyList();
        List<Map<String, Object>> headers = Collections.emptyList();

        when(mockWriteAction.post(url, queryParameters, headers, payload))
                .thenThrow(new RuntimeException("Forbidden"));

        Map<String, Object> result = writeArea.postWithFilterAndHeader(url, payload, queryParameters, headers);

        assertNotNull(result);
        assertTrue(result.containsKey("Response Info"));
        verify(mockWriteAction, times(1)).post(url, queryParameters, headers, payload);
    }

    @Test
    public void testGetPostRequestResponseAsFile() {
        String url = "http://test.com/api/export";
        Map<String, Object> payload = new HashMap<>();
        List<Map<String, Object>> filters = new ArrayList<>();
        List<Map<String, Object>> headers = new ArrayList<>();

        Map<String, Object> expectedResponse = new HashMap<>();
        expectedResponse.put("file", "exported.pdf");

        when(mockWriteAction.getPostResponseAsFile(url, filters, headers, payload)).thenReturn(expectedResponse);

        Map<String, Object> result = writeArea.getPostRequestResponseAsFile(url, payload, filters, headers);

        assertNotNull(result);
        assertEquals("exported.pdf", result.get("file"));
        verify(mockWriteAction, times(1)).getPostResponseAsFile(url, filters, headers, payload);
    }

    @Test
    public void testGetPostRequestResponseAsFileException() {
        String url = "http://test.com/api/export";
        Map<String, Object> payload = new HashMap<>();
        List<Map<String, Object>> filters = Collections.emptyList();
        List<Map<String, Object>> headers = Collections.emptyList();

        when(mockWriteAction.getPostResponseAsFile(url, filters, headers, payload))
                .thenThrow(new RuntimeException("Export failed"));

        Map<String, Object> result = writeArea.getPostRequestResponseAsFile(url, payload, filters, headers);

        assertNotNull(result);
        assertTrue(result.containsKey("Response Info"));
        verify(mockWriteAction, times(1)).getPostResponseAsFile(url, filters, headers, payload);
    }

    @Test
    public void testPostWithNullPayload() {
        String url = "http://test.com/api/resource";
        Map<String, Object> expectedResponse = new HashMap<>();
        expectedResponse.put("received", "empty");

        when(mockWriteAction.post(url, Collections.emptyList(), Collections.emptyList(), null)).thenReturn(expectedResponse);

        Map<String, Object> result = writeArea.post(url, null);

        assertNotNull(result);
        verify(mockWriteAction, times(1)).post(url, Collections.emptyList(), Collections.emptyList(), null);
    }

    @Test
    public void testPostWithEmptyPayload() {
        String url = "http://test.com/api/resource";
        Map<String, Object> payload = new HashMap<>();
        Map<String, Object> expectedResponse = new HashMap<>();
        expectedResponse.put("status", "ok");

        when(mockWriteAction.post(url, Collections.emptyList(), Collections.emptyList(), payload)).thenReturn(expectedResponse);

        Map<String, Object> result = writeArea.post(url, payload);

        assertNotNull(result);
        assertEquals("ok", result.get("status"));
        verify(mockWriteAction, times(1)).post(url, Collections.emptyList(), Collections.emptyList(), payload);
    }
}

