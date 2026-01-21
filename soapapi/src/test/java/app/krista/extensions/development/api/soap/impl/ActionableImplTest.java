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

package app.krista.extensions.development.api.soap.impl;

import app.krista.extension.executor.Invoker;
import app.krista.extensions.development.api.soap.SoapApiAttributes;
import app.krista.extensions.development.api.soap.auth.AttributeStore;
import app.krista.extensions.development.api.soap.auth.AuthPayload;
import app.krista.extensions.development.api.soap.util.AuthUtils;
import app.krista.extensions.development.api.soap.util.KristaMediaClient;
import okhttp3.*;
import org.junit.Before;
import org.junit.Test;
import org.mockito.*;
import org.xml.sax.SAXException;

import javax.xml.parsers.ParserConfigurationException;
import java.io.IOException;
import java.net.ConnectException;
import java.net.SocketTimeoutException;
import java.util.*;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ActionableImplTest {

    public String listResponse = "<?xml version=\"1.0\" encoding=\"utf-8\"?>\n" +
            "<soap:Envelope xmlns:soap=\"http://schemas.xmlsoap.org/soap/envelope/\">\n" +
            "    <soap:Body>\n" +
            "        <m:ListOfCountryNamesByNameResponse xmlns:m=\"http://www.oorsprong.org/websamples.countryinfo\">\n" +
            "            <m:ListOfCountryNamesByNameResult>\n" +
            "                <m:tCountryCodeAndName>\n" +
            "                    <m:sISOCode>AX</m:sISOCode>\n" +
            "                    <m:sName>Åland Islands</m:sName>\n" +
            "                </m:tCountryCodeAndName>\n" +
            "                <m:tCountryCodeAndName>\n" +
            "                    <m:sISOCode>AF</m:sISOCode>\n" +
            "                    <m:sName>Afghanistan</m:sName>\n" +
            "                </m:tCountryCodeAndName>\n" +
            "                <m:tCountryCodeAndName>\n" +
            "                    <m:sISOCode>AL</m:sISOCode>\n" +
            "                    <m:sName>Albania</m:sName>\n" +
            "                </m:tCountryCodeAndName>\n" +
            "            </m:ListOfCountryNamesByNameResult>\n" +
            "        </m:ListOfCountryNamesByNameResponse>\n" +
            "    </soap:Body>\n" +
            "</soap:Envelope>";
    @Mock
    private SoapApiAttributes soapApiAttributes;

    @Mock
    private Invoker invoker;

    @Mock
    private KristaMediaClient kristaMediaClient;

    @Mock
    private AttributeStore attributeStore;

    @Mock
    private OkHttpClient mockClient;

    @InjectMocks
    private ActionableImpl actionable;

    private String url;
    private String methodType;
    private List<Map<String, Object>> queryParameters;
    private List<Map<String, Object>> headers;
    private Map<String, Object> payload;

    private AuthPayload authPayload;

    @Before
    public void setUp() {

        MockitoAnnotations.openMocks(this);
        actionable = Mockito.spy(new ActionableImpl(soapApiAttributes, invoker, attributeStore, kristaMediaClient));

        attributeStore = mock(AttributeStore.class);
        actionable = new ActionableImpl(soapApiAttributes, invoker, attributeStore, kristaMediaClient);

        url = "http://example.com";
        methodType = "GET";
        queryParameters = new ArrayList<>();
        Map<String, Object> queryParam1 = new HashMap<>();
        queryParam1.put("key", "param1");
        queryParam1.put("value", "value1");

        Map<String, Object> queryParam2 = new HashMap<>();
        queryParam2.put("key", "param2");
        queryParam2.put("value", "value2");

        queryParameters.add(queryParam1);
        queryParameters.add(queryParam2);

        headers = new ArrayList<>();
        Map<String, Object> header1 = new HashMap<>();
        header1.put("key", "Content-Type");
        header1.put("value", "application/json");

        Map<String, Object> header2 = new HashMap<>();
        header2.put("key", "Accept");
        header2.put("value", "application/xml");

        headers.add(header1);
        headers.add(header2);
        payload = new HashMap<>();

        authPayload = new AuthPayload();
        authPayload.setApiUrl("http://example.com");
        authPayload.setAuthType(AuthPayload.AuthType.Token);
        authPayload.setTokenType("Bearer");
        authPayload.setToken("token6969");
        soapApiAttributes = SoapApiAttributes.create(authPayload);
    }

    // Returns a Response object when given valid input parameters
    @Test
    public void test_returns_response_object() throws IOException {
        try (MockedStatic<AuthUtils> mockedAuthUtils = Mockito.mockStatic(AuthUtils.class)) {
            mockedAuthUtils.when(() -> AuthUtils.getSoapApiAttributes(attributeStore, "Token")).thenReturn(soapApiAttributes);
            mockedAuthUtils.when(() -> AuthUtils.getAuthTypeKey(attributeStore)).thenReturn("Token");
            // Act
            Response response = actionable.getResponse(url, methodType, queryParameters, headers, payload);
            // Assert
            assertNotNull(response);
            assertEquals(200, response.code());
            assertEquals(response.getClass(), Response.class);
        }
    }

    @Test
    public void test_returns_response_object_for_basicAuth() throws IOException {
        authPayload.setAuthType(AuthPayload.AuthType.Basic);
        authPayload.setUserName("pulkit.jareda@kritasoft.com");
        authPayload.setPassword("ABcD123");
        soapApiAttributes = SoapApiAttributes.create(authPayload);
        try (MockedStatic<AuthUtils> mockedAuthUtils = Mockito.mockStatic(AuthUtils.class)) {
            mockedAuthUtils.when(() -> AuthUtils.getSoapApiAttributes(attributeStore, "Basic")).thenReturn(soapApiAttributes);
            mockedAuthUtils.when(() -> AuthUtils.getAuthTypeKey(attributeStore)).thenReturn("Basic");
            // Act
            Response response = actionable.getResponse(url, methodType, queryParameters, headers, payload);
            // Assert
            assertNotNull(response);
            assertEquals(200, response.code());
            assertEquals(response.getClass(), Response.class);
        }
    }

    @Test
    public void testConvertXmlResponseToMappedList() throws IOException, ParserConfigurationException, SAXException {
        // More complex XML string
        String xmlString = "<root>"
                + "<element key='value1'>Text1</element>"
                + "<element key='value2'>"
                + "<subelement subkey='subvalue'>SubText</subelement>"
                + "</element>"
                + "<emptyElement/>"
                + "</root>";

        // Mocking ResponseBody to return the sample XML string
        ResponseBody mockBody = mock(ResponseBody.class);
        when(mockBody.string()).thenReturn(xmlString);

        // Act
        ArrayList<LinkedHashMap<Object, Object>> result = (ArrayList<LinkedHashMap<Object, Object>>) actionable.convertXmlResponseToMappedList(mockBody);

        // Assert
        assertNotNull(result);
        assertFalse(result.isEmpty());
        assertEquals(3, result.size());

    }

    @Test
    public void testExecuteApiRequest_Successful() throws IOException, ParserConfigurationException, SAXException {
        // Mock the getResponse method to return a preconfigured Response
        Response mockResponse = mock(Response.class);
        ResponseBody mockBody = mock(ResponseBody.class);
        when(mockResponse.body()).thenReturn(mockBody);
        when(mockResponse.code()).thenReturn(200); // Example status code
        when(mockResponse.message()).thenReturn("OK"); // Example status message
        when(mockBody.string()).thenReturn("<root><message>Success</message></root>"); // Example XML content

        // Spy on the ActionableImpl to mock the getResponse method
        ActionableImpl actionableSpy = Mockito.spy(actionable);
        doReturn(mockResponse).when(actionableSpy).getResponse(anyString(), anyString(), anyList(), anyList(), anyMap());

        // Call the executeApiRequest method
        Map<String, Object> responseMap = actionableSpy.executeApiRequest(url, methodType, queryParameters, headers, payload);

        // Assert the response map contains expected data
        assertNotNull(responseMap);
        assertTrue(responseMap.containsKey("Response"));
        assertTrue(responseMap.containsKey("Response Info"));

        // Additional assertions can be added to validate the contents of the response map
    }

    @Test
    public void testExecuteApiRequest_SuccessfulListResponse() throws IOException, ParserConfigurationException, SAXException {
        // Mock the getResponse method to return a preconfigured Response
        Response mockResponse = mock(Response.class);
        ResponseBody mockBody = mock(ResponseBody.class);
        when(mockResponse.body()).thenReturn(mockBody);
        when(mockResponse.code()).thenReturn(200); // Example status code
        when(mockResponse.message()).thenReturn("OK"); // Example status message
        when(mockBody.string()).thenReturn(listResponse); // Example XML content

        // Spy on the ActionableImpl to mock the getResponse method
        ActionableImpl actionableSpy = Mockito.spy(actionable);
        doReturn(mockResponse).when(actionableSpy).getResponse(anyString(), anyString(), anyList(), anyList(), anyMap());

        // Call the executeApiRequest method
        Map<String, Object> responseMap = actionableSpy.executeApiRequest(url, methodType, queryParameters, headers, payload);

        // Assert the response map contains expected data
        assertNotNull(responseMap);
        assertTrue(responseMap.containsKey("Response"));
        assertTrue(responseMap.containsKey("Response Info"));

        // Additional assertions can be added to validate the contents of the response map
    }

    @Test
    public void testExecuteApiRequest_IOException() throws IOException {
        // Arrange
        String testUrl = "http://example.com/api";
        ActionableImpl actionableSpy = Mockito.spy(actionable);

        // Stub the getResponse method to throw IOException
        doThrow(new IOException("Network Error")).when(actionableSpy).getResponse(anyString(), anyString(), anyList(), anyList(), anyMap());

        // Act
        Map<String, Object> responseMap = actionableSpy.executeApiRequest(testUrl, methodType, queryParameters, headers, payload);

        // Assert
        assertNotNull(responseMap);
        assertTrue(responseMap.containsKey("Response Info"));
        // ... Additional assertions to check the content of the error response ...
    }


    @Test(expected = RuntimeException.class)
    public void testExecuteApiRequest_ParserConfigurationException() throws IOException, ParserConfigurationException, SAXException {
        // Arrange
        String testUrl = "http://example.com/api";
        doThrow(new ParserConfigurationException("Parser Error")).when(actionable).getResponse(anyString(), anyString(), anyList(), anyList(), anyMap());

        // Act
        actionable.executeApiRequest(testUrl, methodType, queryParameters, headers, payload);
        // This should throw a RuntimeException
    }

    @Test(expected = RuntimeException.class)
    public void testExecuteApiRequest_SAXException() throws IOException, ParserConfigurationException, SAXException {
        // Arrange
        String testUrl = "http://example.com/api";
        doThrow(new SAXException("SAX Error")).when(actionable).getResponse(anyString(), anyString(), anyList(), anyList(), anyMap());

        // Act
        actionable.executeApiRequest(testUrl, methodType, queryParameters, headers, payload);
        // This should throw a RuntimeException
    }

    @Test
    public void testExecuteApiRequest_ConnectException() throws IOException {
        // Arrange
        String testUrl = "http://example.com/api";
        ActionableImpl actionableSpy = Mockito.spy(actionable);

        // Stub the getResponse method to throw ConnectException
        doThrow(new ConnectException("Connection Error")).when(actionableSpy).getResponse(anyString(), anyString(), anyList(), anyList(), anyMap());

        // Act
        Map<String, Object> responseMap = actionableSpy.executeApiRequest(testUrl, methodType, queryParameters, headers, payload);

        // Assert
        assertNotNull(responseMap);
        assertTrue(responseMap.containsKey("Response Info"));
        // ... Additional assertions to check the content of the error response ...
    }


    @Test
    public void testExecuteApiRequest_SocketTimeoutException() throws IOException {
        // Arrange
        String testUrl = "http://example.com/api";
        ActionableImpl actionableSpy = Mockito.spy(actionable);

        // Stub the getResponse method to throw SocketTimeoutException
        doThrow(new SocketTimeoutException("Request timed out")).when(actionableSpy).getResponse(anyString(), anyString(), anyList(), anyList(), anyMap());

        // Act
        Map<String, Object> responseMap = actionableSpy.executeApiRequest(testUrl, methodType, queryParameters, headers, payload);

        // Assert
        assertNotNull(responseMap);
        assertTrue(responseMap.containsKey("Response Info"));
        // ... Additional assertions to check the content of the error response ...
    }

}
