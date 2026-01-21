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

package app.krista.extensions.development.api.soap.api;

import app.krista.extension.executor.Invoker;
import app.krista.extensions.development.api.soap.SoapApiAttributes;
import app.krista.extensions.development.api.soap.auth.AuthPayload;
import app.krista.extensions.development.api.soap.auth.SaveCredentialsResponse;
import app.krista.extensions.development.api.soap.impl.ActionableImpl;
import app.krista.extensions.development.api.soap.auth.AuthHelper;
import app.krista.extensions.development.api.soap.impl.Constants;
import app.krista.extensions.development.api.soap.util.AuthUtils;
import app.krista.extensions.development.api.soap.auth.AttributeStore;
import app.krista.extensions.development.api.soap.util.KristaMediaClient;
import okhttp3.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.inject.Inject;
import javax.ws.rs.*;
import java.io.IOException;
import java.io.InputStream;
import java.util.Map;
import java.util.Objects;

import static app.krista.extensions.development.api.soap.impl.Constants.GSON_JSON_MAPPER;


@javax.ws.rs.Path("/auth")
public class AuthResource {
    private final Logger logger = LoggerFactory.getLogger(AuthResource.class);
    public static final String TEST_CONNECTION_FAILED_PLEASE_CHECK_EXTENSION_LOGS_FOR_MORE_DETAILS = "⚠ Connection Test Failed\n\n" +
            "Unable to connect to the SOAP service with the provided settings.\n\n" +
            "What to do:\n" +
            "1. Verify the service URL is correct and accessible\n" +
            "2. Check your authentication credentials:\n" +
            "   • Username and password are correct\n" +
            "   • Token is valid and not expired\n" +
            "   • Authentication type matches service requirements\n" +
            "3. Ensure the service is running and operational\n" +
            "4. Check network connectivity and firewall settings\n" +
            "5. Verify you have permission to access the service\n\n" +
            "For detailed error information:\n" +
            "• Check the system logs\n" +
            "• Review the technical details below\n" +
            "• Contact your system administrator if needed";
    public static final String TEST_CONNECTION_FAILED_WITH_ERROR_CODE = "⚠ Connection Test Failed (HTTP Error ";
    public static final String AND_WITH_MESSAGE = ")\n\nServer response: ";
    private final AttributeStore attributeStore;
    private final Invoker invoker;
    private final AuthHelper authHelper;
    private final KristaMediaClient kristaMediaClient;


    @Inject
    public AuthResource(AttributeStore attributeStore, AuthHelper authHelper, Invoker invoker, KristaMediaClient kristaMediaClient) {
        this.attributeStore = attributeStore;
        this.authHelper = authHelper;
        this.invoker = invoker;
        this.kristaMediaClient = kristaMediaClient;
    }

    @GET
    @javax.ws.rs.Path("/docs/{subPath:.*}")
    public InputStream customTabs(@PathParam("subPath") String subPath) {
        String filePath = "ui/soapapiauth/" + (subPath.isEmpty() ? "index.html" : subPath);
        return getClass().getClassLoader().getResourceAsStream(filePath);
    }

    @POST
    @javax.ws.rs.Path("/saveCredentials")
    @Produces("text/plain")
    public String saveCredentials(AuthPayload authPayload) throws IOException {
        SoapApiAttributes soapApiAttributes = SoapApiAttributes.create(authPayload);
        Map<String, Object> previousCred = authHelper.payloadHandle(authPayload, soapApiAttributes);
        Map.Entry<String, Object> next = previousCred.entrySet().iterator().next();
        ActionableImpl actionable = new ActionableImpl(soapApiAttributes, invoker, attributeStore, null);
        SaveCredentialsResponse saveCredentialsResponse;
        try (Response response = actionable.testConnection()) {
            if (response.isSuccessful()) {
                saveCredentialsResponse = new SaveCredentialsResponse(true, false);
            } else {
                saveCredentialsResponse = new SaveCredentialsResponse(false, true);
                authHelper.updateAttributeStore(authPayload.getAuthType().name(), next);
            }
        } catch (IllegalArgumentException cause) {
            saveCredentialsResponse = new SaveCredentialsResponse(false, true);
            authHelper.updateAttributeStore(authPayload.getAuthType().name(), next);
            logger.debug(cause.getMessage());
        }
        return GSON_JSON_MAPPER.toString(saveCredentialsResponse);
    }

    @GET
    @javax.ws.rs.Path("/getCredentials")
    @Produces("text/plain")
    public String getCredentials(@QueryParam("authType") String authType) throws IOException {
        String key = AuthUtils.getAuthTypeKey(attributeStore);
        if (key == null) {
            return "";
        }
        SoapApiAttributes soapApiAttributes = AuthUtils.getSoapApiAttributes(attributeStore, key);
        if (soapApiAttributes.getAuthType().name().equals(authType)) {
            return GSON_JSON_MAPPER.toString(soapApiAttributes);
        }
        return "";
    }

    @GET
    @javax.ws.rs.Path("/getAuthKey")
    @Produces("text/plain")
    public String getAuthKey() throws IOException {
        String key = AuthUtils.getAuthTypeKey(attributeStore);
        return GSON_JSON_MAPPER.toString(Objects.requireNonNullElse(key, Constants.BASIC));
    }

    @POST
    @javax.ws.rs.Path("/testConnection")
    @Produces("text/plain")
    public String testConnection(AuthPayload authPayload) throws IOException {
        ActionableImpl actionable;
        SoapApiAttributes soapApiAttributes = SoapApiAttributes.create(authPayload);
        Map<String, Object> previousCred = authHelper.payloadHandle(authPayload, soapApiAttributes);
        actionable = new ActionableImpl(soapApiAttributes, invoker, attributeStore, kristaMediaClient);
        return authHelper.testConnection(actionable, authPayload.getAuthType().name(), previousCred);
    }

}
