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

package app.krista.extensions.development.api.soap.auth;

import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

public class AuthPayloadTest {

    private AuthPayload authPayload;

    @Before
    public void setUp() {
        authPayload = new AuthPayload();
    }

    @Test
    public void testDefaultConstructor() {
        assertNotNull(authPayload);
        assertNull(authPayload.getAuthType());
        assertNull(authPayload.getUserName());
        assertNull(authPayload.getPassword());
        assertNull(authPayload.getApiUrl());
        assertNull(authPayload.getToken());
        assertNull(authPayload.getTokenType());
    }

    @Test
    public void testSetAndGetAuthType() {
        authPayload.setAuthType(AuthPayload.AuthType.Basic);
        assertEquals(AuthPayload.AuthType.Basic, authPayload.getAuthType());

        authPayload.setAuthType(AuthPayload.AuthType.Token);
        assertEquals(AuthPayload.AuthType.Token, authPayload.getAuthType());
    }

    @Test
    public void testSetAndGetUserName() {
        String userName = "testuser";
        authPayload.setUserName(userName);
        assertEquals(userName, authPayload.getUserName());
    }

    @Test
    public void testSetAndGetPassword() {
        String password = "testpassword";
        authPayload.setPassword(password);
        assertEquals(password, authPayload.getPassword());
    }

    @Test
    public void testSetAndGetApiUrl() {
        String apiUrl = "http://api.example.com";
        authPayload.setApiUrl(apiUrl);
        assertEquals(apiUrl, authPayload.getApiUrl());
    }

    @Test
    public void testSetAndGetToken() {
        String token = "abc123xyz";
        authPayload.setToken(token);
        assertEquals(token, authPayload.getToken());
    }

    @Test
    public void testSetAndGetTokenType() {
        String tokenType = "Bearer";
        authPayload.setTokenType(tokenType);
        assertEquals(tokenType, authPayload.getTokenType());
    }

    @Test
    public void testBasicAuthConfiguration() {
        authPayload.setAuthType(AuthPayload.AuthType.Basic);
        authPayload.setUserName("admin");
        authPayload.setPassword("admin123");
        authPayload.setApiUrl("http://api.example.com");

        assertEquals(AuthPayload.AuthType.Basic, authPayload.getAuthType());
        assertEquals("admin", authPayload.getUserName());
        assertEquals("admin123", authPayload.getPassword());
        assertEquals("http://api.example.com", authPayload.getApiUrl());
    }

    @Test
    public void testTokenAuthConfiguration() {
        authPayload.setAuthType(AuthPayload.AuthType.Token);
        authPayload.setToken("mytoken123");
        authPayload.setTokenType("Bearer");
        authPayload.setApiUrl("http://api.example.com");

        assertEquals(AuthPayload.AuthType.Token, authPayload.getAuthType());
        assertEquals("mytoken123", authPayload.getToken());
        assertEquals("Bearer", authPayload.getTokenType());
        assertEquals("http://api.example.com", authPayload.getApiUrl());
    }

    @Test
    public void testAuthTypeEnum() {
        AuthPayload.AuthType[] authTypes = AuthPayload.AuthType.values();
        assertEquals(2, authTypes.length);
        assertEquals(AuthPayload.AuthType.Basic, authTypes[0]);
        assertEquals(AuthPayload.AuthType.Token, authTypes[1]);
    }

    @Test
    public void testAuthTypeEnumValueOf() {
        assertEquals(AuthPayload.AuthType.Basic, AuthPayload.AuthType.valueOf("Basic"));
        assertEquals(AuthPayload.AuthType.Token, AuthPayload.AuthType.valueOf("Token"));
    }

    @Test
    public void testSetNullValues() {
        authPayload.setAuthType(AuthPayload.AuthType.Basic);
        authPayload.setUserName("user");
        authPayload.setPassword("pass");

        authPayload.setAuthType(null);
        authPayload.setUserName(null);
        authPayload.setPassword(null);

        assertNull(authPayload.getAuthType());
        assertNull(authPayload.getUserName());
        assertNull(authPayload.getPassword());
    }

    @Test
    public void testSetEmptyStrings() {
        authPayload.setUserName("");
        authPayload.setPassword("");
        authPayload.setApiUrl("");
        authPayload.setToken("");
        authPayload.setTokenType("");

        assertEquals("", authPayload.getUserName());
        assertEquals("", authPayload.getPassword());
        assertEquals("", authPayload.getApiUrl());
        assertEquals("", authPayload.getToken());
        assertEquals("", authPayload.getTokenType());
    }

    @Test
    public void testApiUrlWithHttps() {
        String httpsUrl = "https://secure.api.example.com";
        authPayload.setApiUrl(httpsUrl);
        assertEquals(httpsUrl, authPayload.getApiUrl());
    }

    @Test
    public void testApiUrlWithPort() {
        String urlWithPort = "http://api.example.com:8080";
        authPayload.setApiUrl(urlWithPort);
        assertEquals(urlWithPort, authPayload.getApiUrl());
    }

    @Test
    public void testApiUrlWithPath() {
        String urlWithPath = "http://api.example.com/v1/api";
        authPayload.setApiUrl(urlWithPath);
        assertEquals(urlWithPath, authPayload.getApiUrl());
    }

    @Test
    public void testTokenTypeBearer() {
        authPayload.setTokenType("Bearer");
        assertEquals("Bearer", authPayload.getTokenType());
    }

    @Test
    public void testTokenTypeApiKey() {
        authPayload.setTokenType("API-KEY");
        assertEquals("API-KEY", authPayload.getTokenType());
    }

    @Test
    public void testCompleteBasicAuthPayload() {
        authPayload.setAuthType(AuthPayload.AuthType.Basic);
        authPayload.setUserName("john.doe");
        authPayload.setPassword("SecureP@ss123");
        authPayload.setApiUrl("https://api.production.com/v2");

        assertNotNull(authPayload.getAuthType());
        assertNotNull(authPayload.getUserName());
        assertNotNull(authPayload.getPassword());
        assertNotNull(authPayload.getApiUrl());
        assertEquals(AuthPayload.AuthType.Basic, authPayload.getAuthType());
    }

    @Test
    public void testCompleteTokenAuthPayload() {
        authPayload.setAuthType(AuthPayload.AuthType.Token);
        authPayload.setToken("eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9");
        authPayload.setTokenType("Bearer");
        authPayload.setApiUrl("https://api.production.com/v2");

        assertNotNull(authPayload.getAuthType());
        assertNotNull(authPayload.getToken());
        assertNotNull(authPayload.getTokenType());
        assertNotNull(authPayload.getApiUrl());
        assertEquals(AuthPayload.AuthType.Token, authPayload.getAuthType());
    }

    @Test
    public void testUpdateAuthType() {
        authPayload.setAuthType(AuthPayload.AuthType.Basic);
        assertEquals(AuthPayload.AuthType.Basic, authPayload.getAuthType());

        authPayload.setAuthType(AuthPayload.AuthType.Token);
        assertEquals(AuthPayload.AuthType.Token, authPayload.getAuthType());
    }

    @Test
    public void testUpdateCredentials() {
        authPayload.setUserName("olduser");
        authPayload.setPassword("oldpass");

        authPayload.setUserName("newuser");
        authPayload.setPassword("newpass");

        assertEquals("newuser", authPayload.getUserName());
        assertEquals("newpass", authPayload.getPassword());
    }

    @Test
    public void testUpdateToken() {
        authPayload.setToken("oldtoken");
        authPayload.setToken("newtoken");
        assertEquals("newtoken", authPayload.getToken());
    }

    @Test
    public void testLongToken() {
        String longToken = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiIxMjM0NTY3ODkwIiwibmFtZSI6IkpvaG4gRG9lIiwiaWF0IjoxNTE2MjM5MDIyfQ.SflKxwRJSMeKKF2QT4fwpMeJf36POk6yJV_adQssw5c";
        authPayload.setToken(longToken);
        assertEquals(longToken, authPayload.getToken());
    }
}

