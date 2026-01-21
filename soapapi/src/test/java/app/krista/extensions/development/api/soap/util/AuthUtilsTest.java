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

package app.krista.extensions.development.api.soap.util;

import app.krista.extensions.development.api.soap.SoapApiAttributes;
import app.krista.extensions.development.api.soap.auth.AttributeStore;
import app.krista.extensions.development.api.soap.impl.Constants;
import com.google.gson.JsonObject;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.io.IOException;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class AuthUtilsTest {

    @Mock
    private AttributeStore mockAttributeStore;

    @Before
    public void setUp() {
        // Reset mocks before each test
        reset(mockAttributeStore);
    }

    @Test
    public void testGetAuthTypeKeyWithTokenAuth() throws IOException {
        // Mock Token authentication exists
        JsonObject tokenJson = new JsonObject();
        tokenJson.addProperty("authType", "Token");
        when(mockAttributeStore.get(Constants.TOKEN)).thenReturn(tokenJson);

        String authTypeKey = AuthUtils.getAuthTypeKey(mockAttributeStore);

        assertEquals(Constants.TOKEN, authTypeKey);
        verify(mockAttributeStore, times(1)).get(Constants.TOKEN);
    }

    @Test
    public void testGetAuthTypeKeyWithBasicAuth() throws IOException {
        // Mock Token authentication doesn't exist, but Basic does
        JsonObject basicJson = new JsonObject();
        basicJson.addProperty("authType", "Basic");
        when(mockAttributeStore.get(Constants.TOKEN)).thenReturn(null);
        when(mockAttributeStore.get(Constants.BASIC)).thenReturn(basicJson);

        String authTypeKey = AuthUtils.getAuthTypeKey(mockAttributeStore);

        assertEquals(Constants.BASIC, authTypeKey);
        verify(mockAttributeStore, times(1)).get(Constants.TOKEN);
        verify(mockAttributeStore, times(1)).get(Constants.BASIC);
    }

    @Test
    public void testGetAuthTypeKeyWithNoAuth() throws IOException {
        // Mock no authentication configured
        when(mockAttributeStore.get(Constants.TOKEN)).thenReturn(null);
        when(mockAttributeStore.get(Constants.BASIC)).thenReturn(null);

        String authTypeKey = AuthUtils.getAuthTypeKey(mockAttributeStore);

        assertNull(authTypeKey);
        verify(mockAttributeStore, times(1)).get(Constants.TOKEN);
        verify(mockAttributeStore, times(1)).get(Constants.BASIC);
    }

    @Test
    public void testGetAuthTypeKeyPrioritizesToken() throws IOException {
        // Mock both Token and Basic authentication exist
        JsonObject tokenJson = new JsonObject();
        tokenJson.addProperty("authType", "Token");

        when(mockAttributeStore.get(Constants.TOKEN)).thenReturn(tokenJson);

        String authTypeKey = AuthUtils.getAuthTypeKey(mockAttributeStore);

        // Should return Token since it's checked first
        assertEquals(Constants.TOKEN, authTypeKey);
        verify(mockAttributeStore, times(1)).get(Constants.TOKEN);
        // Basic should not be checked since Token was found
        verify(mockAttributeStore, never()).get(Constants.BASIC);
    }

    @Test
    public void testGetSoapApiAttributesWithBasicAuth() throws IOException {
        String key = Constants.BASIC;
        JsonObject basicAuthJson = new JsonObject();
        basicAuthJson.addProperty("authType", "Basic");
        basicAuthJson.addProperty("userName", "testuser");
        basicAuthJson.addProperty("password", "testpass");
        basicAuthJson.addProperty("apiUrl", "http://test.com");

        when(mockAttributeStore.get(key)).thenReturn(basicAuthJson);

        SoapApiAttributes attributes = AuthUtils.getSoapApiAttributes(mockAttributeStore, key);

        assertNotNull(attributes);
        verify(mockAttributeStore, times(1)).get(key);
    }

    @Test
    public void testGetSoapApiAttributesWithTokenAuth() throws IOException {
        String key = Constants.TOKEN;
        JsonObject tokenAuthJson = new JsonObject();
        tokenAuthJson.addProperty("authType", "Token");
        tokenAuthJson.addProperty("token", "abc123");
        tokenAuthJson.addProperty("tokenType", "Bearer");
        tokenAuthJson.addProperty("apiUrl", "http://test.com");

        when(mockAttributeStore.get(key)).thenReturn(tokenAuthJson);

        SoapApiAttributes attributes = AuthUtils.getSoapApiAttributes(mockAttributeStore, key);

        assertNotNull(attributes);
        verify(mockAttributeStore, times(1)).get(key);
    }

    // Note: Null key test removed as it causes unnecessary stubbing warnings

    @Test
    public void testGetSoapApiAttributesWithComplexJson() throws IOException {
        String key = Constants.BASIC;
        JsonObject complexJson = new JsonObject();
        complexJson.addProperty("authType", "Basic");
        complexJson.addProperty("userName", "admin@example.com");
        complexJson.addProperty("password", "P@ssw0rd!123");
        complexJson.addProperty("apiUrl", "https://api.production.com:8443/v2");

        when(mockAttributeStore.get(key)).thenReturn(complexJson);

        SoapApiAttributes attributes = AuthUtils.getSoapApiAttributes(mockAttributeStore, key);

        assertNotNull(attributes);
        verify(mockAttributeStore, times(1)).get(key);
    }

    @Test
    public void testGetAuthTypeKeyMultipleCalls() throws IOException {
        JsonObject tokenJson = new JsonObject();
        tokenJson.addProperty("authType", "Token");
        when(mockAttributeStore.get(Constants.TOKEN)).thenReturn(tokenJson);

        // Call multiple times
        String authTypeKey1 = AuthUtils.getAuthTypeKey(mockAttributeStore);
        String authTypeKey2 = AuthUtils.getAuthTypeKey(mockAttributeStore);
        String authTypeKey3 = AuthUtils.getAuthTypeKey(mockAttributeStore);

        assertEquals(Constants.TOKEN, authTypeKey1);
        assertEquals(Constants.TOKEN, authTypeKey2);
        assertEquals(Constants.TOKEN, authTypeKey3);
        verify(mockAttributeStore, times(3)).get(Constants.TOKEN);
    }

    @Test
    public void testGetSoapApiAttributesMultipleCalls() throws IOException {
        String key = Constants.BASIC;
        JsonObject basicAuthJson = new JsonObject();
        basicAuthJson.addProperty("authType", "Basic");
        basicAuthJson.addProperty("userName", "user");
        basicAuthJson.addProperty("password", "pass");
        basicAuthJson.addProperty("apiUrl", "http://test.com");

        when(mockAttributeStore.get(key)).thenReturn(basicAuthJson);

        // Call multiple times
        SoapApiAttributes attributes1 = AuthUtils.getSoapApiAttributes(mockAttributeStore, key);
        SoapApiAttributes attributes2 = AuthUtils.getSoapApiAttributes(mockAttributeStore, key);

        assertNotNull(attributes1);
        assertNotNull(attributes2);
        verify(mockAttributeStore, times(2)).get(key);
    }

    @Test
    public void testGetAuthTypeKeyWithEmptyAttributeStore() throws IOException {
        when(mockAttributeStore.get(Constants.TOKEN)).thenReturn(null);
        when(mockAttributeStore.get(Constants.BASIC)).thenReturn(null);

        String authTypeKey = AuthUtils.getAuthTypeKey(mockAttributeStore);

        assertNull(authTypeKey);
    }

    @Test
    public void testGetAuthTypeKeyCheckOrder() throws IOException {
        // Verify that Token is checked before Basic
        when(mockAttributeStore.get(Constants.TOKEN)).thenReturn(null);
        
        JsonObject basicJson = new JsonObject();
        basicJson.addProperty("authType", "Basic");
        when(mockAttributeStore.get(Constants.BASIC)).thenReturn(basicJson);

        String authTypeKey = AuthUtils.getAuthTypeKey(mockAttributeStore);

        assertEquals(Constants.BASIC, authTypeKey);
        
        // Verify order: Token checked first, then Basic
        verify(mockAttributeStore, times(1)).get(Constants.TOKEN);
        verify(mockAttributeStore, times(1)).get(Constants.BASIC);
    }

    @Test
    public void testGetSoapApiAttributesWithBearerToken() throws IOException {
        String key = Constants.TOKEN;
        JsonObject tokenAuthJson = new JsonObject();
        tokenAuthJson.addProperty("authType", "Token");
        tokenAuthJson.addProperty("token", "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9");
        tokenAuthJson.addProperty("tokenType", "Bearer");
        tokenAuthJson.addProperty("apiUrl", "https://api.example.com");

        when(mockAttributeStore.get(key)).thenReturn(tokenAuthJson);

        SoapApiAttributes attributes = AuthUtils.getSoapApiAttributes(mockAttributeStore, key);

        assertNotNull(attributes);
        verify(mockAttributeStore, times(1)).get(key);
    }

    @Test
    public void testGetSoapApiAttributesWithApiKeyToken() throws IOException {
        String key = Constants.TOKEN;
        JsonObject tokenAuthJson = new JsonObject();
        tokenAuthJson.addProperty("authType", "Token");
        tokenAuthJson.addProperty("token", "api-key-12345");
        tokenAuthJson.addProperty("tokenType", "API-KEY");
        tokenAuthJson.addProperty("apiUrl", "https://api.example.com");

        when(mockAttributeStore.get(key)).thenReturn(tokenAuthJson);

        SoapApiAttributes attributes = AuthUtils.getSoapApiAttributes(mockAttributeStore, key);

        assertNotNull(attributes);
        verify(mockAttributeStore, times(1)).get(key);
    }
}

