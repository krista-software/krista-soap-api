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

package app.krista.extensions.development.api.soap.stores;

import app.krista.extensions.development.api.soap.SoapApiAttributes;
import app.krista.extensions.development.api.soap.auth.AuthPayload;
import app.krista.extensions.util.KeyValueStore;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class SoapApiAttributeStoreTest {

    @Mock
    private KeyValueStore mockKeyValueStore;

    private SoapApiAttributeStore soapApiAttributeStore;

    @Before
    public void setUp() {
        soapApiAttributeStore = new SoapApiAttributeStore(mockKeyValueStore);
    }

    @Test
    public void testConstructor() {
        assertNotNull(soapApiAttributeStore);
    }

    @Test
    public void testSaveBasicAuth() {
        SoapApiAttributes attributes = new SoapApiAttributes(
                "testuser",
                "testpass",
                null,
                null,
                AuthPayload.AuthType.Basic,
                "http://test.com"
        );

        String authContextId = soapApiAttributeStore.save(attributes);

        assertNotNull(authContextId);
        verify(mockKeyValueStore, times(1)).put(eq(authContextId), anyString());
    }

    @Test
    public void testSaveTokenAuth() {
        SoapApiAttributes attributes = new SoapApiAttributes(
                null,
                null,
                "token123",
                "Bearer",
                AuthPayload.AuthType.Token,
                "http://test.com"
        );

        String authContextId = soapApiAttributeStore.save(attributes);

        assertNotNull(authContextId);
        verify(mockKeyValueStore, times(1)).put(eq(authContextId), anyString());
    }

    @Test
    public void testSaveCredWithCustomKey() {
        SoapApiAttributes attributes = new SoapApiAttributes(
                "user",
                "pass",
                null,
                null,
                AuthPayload.AuthType.Basic,
                "http://api.test.com"
        );
        String customKey = "custom-key-123";

        String result = soapApiAttributeStore.saveCred(attributes, customKey);

        assertEquals(customKey, result);
        verify(mockKeyValueStore, times(1)).put(eq(customKey), anyString());
    }

    @Test
    public void testRemove() {
        String authContextId = "test-context-id";

        soapApiAttributeStore.remove(authContextId);

        verify(mockKeyValueStore, times(1)).remove(authContextId);
    }

    // Note: load() tests are complex as they require proper JSON deserialization
    // These would be better suited for integration tests with actual KeyValueStore implementation

    @Test
    public void testSaveWithNullUsername() {
        SoapApiAttributes attributes = new SoapApiAttributes(
                null,
                "pass",
                null,
                null,
                AuthPayload.AuthType.Basic,
                "http://test.com"
        );

        String authContextId = soapApiAttributeStore.save(attributes);

        assertNotNull(authContextId);
        verify(mockKeyValueStore, times(1)).put(eq(authContextId), anyString());
    }

    @Test
    public void testSaveWithNullPassword() {
        SoapApiAttributes attributes = new SoapApiAttributes(
                "user",
                null,
                null,
                null,
                AuthPayload.AuthType.Basic,
                "http://test.com"
        );

        String authContextId = soapApiAttributeStore.save(attributes);

        assertNotNull(authContextId);
        verify(mockKeyValueStore, times(1)).put(eq(authContextId), anyString());
    }

    @Test
    public void testSaveWithNullToken() {
        SoapApiAttributes attributes = new SoapApiAttributes(
                null,
                null,
                null,
                "Bearer",
                AuthPayload.AuthType.Token,
                "http://test.com"
        );

        String authContextId = soapApiAttributeStore.save(attributes);

        assertNotNull(authContextId);
        verify(mockKeyValueStore, times(1)).put(eq(authContextId), anyString());
    }

    @Test
    public void testSaveWithNullApiUrl() {
        SoapApiAttributes attributes = new SoapApiAttributes(
                "user",
                "pass",
                null,
                null,
                AuthPayload.AuthType.Basic,
                null
        );

        String authContextId = soapApiAttributeStore.save(attributes);

        assertNotNull(authContextId);
        verify(mockKeyValueStore, times(1)).put(eq(authContextId), anyString());
    }

    @Test
    public void testSaveCredMultipleTimes() {
        SoapApiAttributes attributes1 = new SoapApiAttributes(
                "user1",
                "pass1",
                null,
                null,
                AuthPayload.AuthType.Basic,
                "http://test1.com"
        );
        SoapApiAttributes attributes2 = new SoapApiAttributes(
                "user2",
                "pass2",
                null,
                null,
                AuthPayload.AuthType.Basic,
                "http://test2.com"
        );

        String key1 = "key1";
        String key2 = "key2";

        String result1 = soapApiAttributeStore.saveCred(attributes1, key1);
        String result2 = soapApiAttributeStore.saveCred(attributes2, key2);

        assertEquals(key1, result1);
        assertEquals(key2, result2);
        verify(mockKeyValueStore, times(1)).put(eq(key1), anyString());
        verify(mockKeyValueStore, times(1)).put(eq(key2), anyString());
    }

    @Test
    public void testRemoveMultipleTimes() {
        String id1 = "id1";
        String id2 = "id2";

        soapApiAttributeStore.remove(id1);
        soapApiAttributeStore.remove(id2);

        verify(mockKeyValueStore, times(1)).remove(id1);
        verify(mockKeyValueStore, times(1)).remove(id2);
    }

    @Test
    public void testSaveGeneratesUniqueIds() {
        SoapApiAttributes attributes = new SoapApiAttributes(
                "user",
                "pass",
                null,
                null,
                AuthPayload.AuthType.Basic,
                "http://test.com"
        );

        String id1 = soapApiAttributeStore.save(attributes);
        String id2 = soapApiAttributeStore.save(attributes);

        assertNotNull(id1);
        assertNotNull(id2);
        assertNotEquals(id1, id2);
    }
}

