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

import app.krista.extensions.development.api.soap.actions.ModifyAction;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.*;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class UpdateAreaTest {

    @Mock
    private ModifyAction mockModifyAction;

    private UpdateArea updateArea;

    @Before
    public void setUp() {
        updateArea = new UpdateArea(mockModifyAction);
    }

    @Test
    public void testConstructor() {
        assertNotNull(updateArea);
    }

    @Test
    public void testModifyWithPUT() {
        String url = "http://test.com/api/resource/123";
        String requestType = "PUT";
        Map<String, Object> payload = new HashMap<>();
        payload.put("name", "updated");

        Map<String, Object> expectedResponse = new HashMap<>();
        expectedResponse.put("success", true);

        when(mockModifyAction.put(url, requestType, Collections.emptyList(), Collections.emptyList(), payload))
                .thenReturn(expectedResponse);

        Map<String, Object> result = updateArea.modify(url, requestType, payload);

        assertNotNull(result);
        assertEquals(true, result.get("success"));
        verify(mockModifyAction, times(1)).put(url, requestType, Collections.emptyList(), Collections.emptyList(), payload);
    }

    @Test
    public void testModifyWithPATCH() {
        String url = "http://test.com/api/resource/123";
        String requestType = "PATCH";
        Map<String, Object> payload = new HashMap<>();
        payload.put("status", "active");

        Map<String, Object> expectedResponse = new HashMap<>();
        expectedResponse.put("patched", true);

        when(mockModifyAction.put(url, requestType, Collections.emptyList(), Collections.emptyList(), payload))
                .thenReturn(expectedResponse);

        Map<String, Object> result = updateArea.modify(url, requestType, payload);

        assertNotNull(result);
        assertEquals(true, result.get("patched"));
        verify(mockModifyAction, times(1)).put(url, requestType, Collections.emptyList(), Collections.emptyList(), payload);
    }

    @Test
    public void testModifyException() {
        String url = "http://test.com/api/resource/123";
        String requestType = "PUT";
        Map<String, Object> payload = new HashMap<>();

        when(mockModifyAction.put(url, requestType, Collections.emptyList(), Collections.emptyList(), payload))
                .thenThrow(new RuntimeException("Update failed"));

        Map<String, Object> result = updateArea.modify(url, requestType, payload);

        assertNotNull(result);
        assertTrue(result.containsKey("Response Info"));
        verify(mockModifyAction, times(1)).put(url, requestType, Collections.emptyList(), Collections.emptyList(), payload);
    }

    @Test
    public void testModifyUsingHeaders() {
        String url = "http://test.com/api/resource/123";
        String requestType = "PUT";
        Map<String, Object> payload = new HashMap<>();
        payload.put("data", "value");

        List<Map<String, Object>> headers = new ArrayList<>();
        Map<String, Object> header = new HashMap<>();
        header.put("key", "If-Match");
        header.put("value", "etag123");
        headers.add(header);

        Map<String, Object> expectedResponse = new HashMap<>();
        expectedResponse.put("updated", true);

        when(mockModifyAction.put(url, requestType, Collections.emptyList(), headers, payload))
                .thenReturn(expectedResponse);

        Map<String, Object> result = updateArea.modifyUsingHeaders(url, requestType, payload, headers);

        assertNotNull(result);
        assertEquals(true, result.get("updated"));
        verify(mockModifyAction, times(1)).put(url, requestType, Collections.emptyList(), headers, payload);
    }

    @Test
    public void testModifyUsingHeadersException() {
        String url = "http://test.com/api/resource/123";
        String requestType = "PATCH";
        Map<String, Object> payload = new HashMap<>();
        List<Map<String, Object>> headers = Collections.emptyList();

        when(mockModifyAction.put(url, requestType, Collections.emptyList(), headers, payload))
                .thenThrow(new RuntimeException("Precondition failed"));

        Map<String, Object> result = updateArea.modifyUsingHeaders(url, requestType, payload, headers);

        assertNotNull(result);
        assertTrue(result.containsKey("Response Info"));
        verify(mockModifyAction, times(1)).put(url, requestType, Collections.emptyList(), headers, payload);
    }

    @Test
    public void testModifyUsingFilters() {
        String url = "http://test.com/api/resource";
        String requestType = "PUT";
        Map<String, Object> payload = new HashMap<>();
        payload.put("status", "completed");

        List<Map<String, Object>> queryParameters = new ArrayList<>();
        Map<String, Object> param = new HashMap<>();
        param.put("key", "id");
        param.put("value", "456");
        queryParameters.add(param);

        Map<String, Object> expectedResponse = new HashMap<>();
        expectedResponse.put("modified", true);

        when(mockModifyAction.put(url, requestType, queryParameters, Collections.emptyList(), payload))
                .thenReturn(expectedResponse);

        Map<String, Object> result = updateArea.modifyUsingFilters(url, requestType, payload, queryParameters);

        assertNotNull(result);
        assertEquals(true, result.get("modified"));
        verify(mockModifyAction, times(1)).put(url, requestType, queryParameters, Collections.emptyList(), payload);
    }

    @Test
    public void testModifyUsingFiltersException() {
        String url = "http://test.com/api/resource";
        String requestType = "PATCH";
        Map<String, Object> payload = new HashMap<>();
        List<Map<String, Object>> queryParameters = Collections.emptyList();

        when(mockModifyAction.put(url, requestType, queryParameters, Collections.emptyList(), payload))
                .thenThrow(new RuntimeException("Not found"));

        Map<String, Object> result = updateArea.modifyUsingFilters(url, requestType, payload, queryParameters);

        assertNotNull(result);
        assertTrue(result.containsKey("Response Info"));
        verify(mockModifyAction, times(1)).put(url, requestType, queryParameters, Collections.emptyList(), payload);
    }

    @Test
    public void testModifyUsingFiltersAndHeaders() {
        String url = "http://test.com/api/resource";
        String requestType = "PUT";
        Map<String, Object> payload = new HashMap<>();
        payload.put("name", "updated");

        List<Map<String, Object>> queryParameters = new ArrayList<>();
        Map<String, Object> param = new HashMap<>();
        param.put("key", "version");
        param.put("value", "2");
        queryParameters.add(param);

        List<Map<String, Object>> headers = new ArrayList<>();
        Map<String, Object> header = new HashMap<>();
        header.put("key", "Content-Type");
        header.put("value", "application/json");
        headers.add(header);

        Map<String, Object> expectedResponse = new HashMap<>();
        expectedResponse.put("success", true);

        when(mockModifyAction.put(url, requestType, queryParameters, headers, payload))
                .thenReturn(expectedResponse);

        Map<String, Object> result = updateArea.modifyUsingFiltersAndHeaders(url, requestType, payload, queryParameters, headers);

        assertNotNull(result);
        assertEquals(true, result.get("success"));
        verify(mockModifyAction, times(1)).put(url, requestType, queryParameters, headers, payload);
    }

    @Test
    public void testModifyUsingFiltersAndHeadersException() {
        String url = "http://test.com/api/resource";
        String requestType = "PATCH";
        Map<String, Object> payload = new HashMap<>();
        List<Map<String, Object>> queryParameters = Collections.emptyList();
        List<Map<String, Object>> headers = Collections.emptyList();

        when(mockModifyAction.put(url, requestType, queryParameters, headers, payload))
                .thenThrow(new RuntimeException("Conflict"));

        Map<String, Object> result = updateArea.modifyUsingFiltersAndHeaders(url, requestType, payload, queryParameters, headers);

        assertNotNull(result);
        assertTrue(result.containsKey("Response Info"));
        verify(mockModifyAction, times(1)).put(url, requestType, queryParameters, headers, payload);
    }

    @Test
    public void testModifyWithNullPayload() {
        String url = "http://test.com/api/resource/123";
        String requestType = "PUT";

        Map<String, Object> expectedResponse = new HashMap<>();
        expectedResponse.put("cleared", true);

        when(mockModifyAction.put(url, requestType, Collections.emptyList(), Collections.emptyList(), null))
                .thenReturn(expectedResponse);

        Map<String, Object> result = updateArea.modify(url, requestType, null);

        assertNotNull(result);
        verify(mockModifyAction, times(1)).put(url, requestType, Collections.emptyList(), Collections.emptyList(), null);
    }

    @Test
    public void testModifyWithEmptyPayload() {
        String url = "http://test.com/api/resource/123";
        String requestType = "PATCH";
        Map<String, Object> payload = new HashMap<>();

        Map<String, Object> expectedResponse = new HashMap<>();
        expectedResponse.put("status", "no changes");

        when(mockModifyAction.put(url, requestType, Collections.emptyList(), Collections.emptyList(), payload))
                .thenReturn(expectedResponse);

        Map<String, Object> result = updateArea.modify(url, requestType, payload);

        assertNotNull(result);
        assertEquals("no changes", result.get("status"));
        verify(mockModifyAction, times(1)).put(url, requestType, Collections.emptyList(), Collections.emptyList(), payload);
    }
}

