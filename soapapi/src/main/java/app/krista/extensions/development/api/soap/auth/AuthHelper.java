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

import app.krista.extension.executor.Invoker;
import app.krista.extensions.development.api.soap.SoapApiAttributes;
import app.krista.extensions.development.api.soap.api.AuthResource;
import app.krista.extensions.development.api.soap.impl.ActionableImpl;
import okhttp3.Response;
import org.jetbrains.annotations.NotNull;
import org.jvnet.hk2.annotations.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.inject.Inject;
import java.util.HashMap;
import java.util.Map;

import static app.krista.extensions.development.api.soap.impl.Constants.GSON_JSON_MAPPER;

/**
 * Helper class for managing authentication operations and credential storage.
 * <p>
 * This class handles the authentication workflow including credential validation,
 * storage management, and connection testing. It ensures that only one authentication
 * type is active at a time and provides rollback capabilities if connection tests fail.
 * </p>
 * <p>
 * <b>Key Responsibilities:</b>
 * <ul>
 *   <li>Processing authentication payloads from the UI</li>
 *   <li>Managing credential storage with single-auth-type enforcement</li>
 *   <li>Testing connections with new credentials</li>
 *   <li>Rolling back to previous credentials if connection tests fail</li>
 *   <li>Cleaning up old credentials when switching authentication types</li>
 * </ul>
 * </p>
 * <p>
 * <b>Authentication Type Management:</b> The extension supports three authentication types
 * (Basic, Token, None), but only one can be active at a time. When a new authentication
 * type is configured, this class automatically removes credentials for other types.
 * </p>
 * <p>
 * <b>Rollback Mechanism:</b> Before saving new credentials, the previous credentials are
 * preserved. If the connection test fails, the previous credentials are restored to ensure
 * the extension remains functional.
 * </p>
 *
 * @see AuthPayload for the authentication payload structure
 * @see AttributeStore for credential storage
 * @see ActionableImpl#testConnection() for connection testing
 * @since 2.0.2
 */
@Service
public class AuthHelper {

    private final Logger logger = LoggerFactory.getLogger(AuthHelper.class);
    private final AttributeStore attributeStore;
    private final Invoker invoker;

    /**
     * Constructs a new AuthHelper with the required dependencies.
     *
     * @param attributeStore the store for managing authentication credentials
     * @param invoker the Krista platform invoker for executing operations
     */
    @Inject
    public AuthHelper(AttributeStore attributeStore, Invoker invoker) {
        this.attributeStore = attributeStore;
        this.invoker = invoker;
    }

    /**
     * Returns the Krista platform invoker.
     *
     * @return the invoker instance
     */
    public Invoker getInvoker() {
        return invoker;
    }

    /**
     * Processes an authentication payload and manages credential storage.
     * <p>
     * This method performs the following operations:
     * <ol>
     *   <li>Identifies the current authentication type from the payload</li>
     *   <li>Saves the previous credentials (if any) for potential rollback</li>
     *   <li>Removes credentials for all other authentication types</li>
     *   <li>Stores the new credentials for the current authentication type</li>
     *   <li>Returns the previous credentials for rollback purposes</li>
     * </ol>
     * </p>
     * <p>
     * <b>Single Authentication Type Enforcement:</b> Only one authentication type can be
     * active at a time. When switching from Basic Auth to Token Auth (or vice versa),
     * the old credentials are automatically removed.
     * </p>
     *
     * @param authPayload the authentication payload containing new credentials from the UI
     * @param soapApiAttributes the processed authentication attributes to store
     * @return a map containing the previous credentials (key: auth type name, value: credentials)
     *         for potential rollback if connection test fails
     */
    public Map<String, Object> payloadHandle(AuthPayload authPayload, SoapApiAttributes soapApiAttributes) {
        AuthPayload.AuthType currentAuthType = authPayload.getAuthType();
        Object previousCred = null;
        String previousCredType = null;
        for (AuthPayload.AuthType authType : AuthPayload.AuthType.values()) {
            if (!authType.equals(currentAuthType)) {
                String authTypeName = authType.name();
                if (attributeStore.get(authTypeName) != null) {
                    previousCredType = authTypeName;
                    previousCred = attributeStore.get(previousCredType);
                }
                attributeStore.remove(authTypeName);
            }
        }
        attributeStore.put(currentAuthType.name(), GSON_JSON_MAPPER.toString(soapApiAttributes));
        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put(previousCredType, previousCred);
        return resultMap;
    }

    /**
     * Updates the attribute store based on connection test results.
     * <p>
     * This method is called after a connection test to either keep the new credentials
     * (if test succeeded) or restore the previous credentials (if test failed).
     * </p>
     * <p>
     * <b>Rollback Behavior:</b> If the entry contains previous credentials (key is not null),
     * they are restored to the attribute store. If the entry is empty (key is null), the
     * current authentication type is removed, effectively clearing all credentials.
     * </p>
     *
     * @param authType the authentication type that was being tested
     * @param entry a map entry containing the previous credentials (key: auth type, value: credentials)
     *              or an empty entry if there were no previous credentials
     */
    public void updateAttributeStore(String authType, Map.Entry<String, Object> entry) {
        attributeStore.remove(authType);
        if (entry.getKey() != null) {
            attributeStore.put(entry.getKey(), GSON_JSON_MAPPER.toString(entry.getValue()));
        }
    }

    /**
     * Tests the connection with new credentials and handles rollback if needed.
     * <p>
     * This method performs the following operations:
     * <ol>
     *   <li>Executes a test connection using the new credentials</li>
     *   <li>If successful: keeps the new credentials and returns success response</li>
     *   <li>If failed: restores previous credentials and returns error response</li>
     *   <li>Logs detailed error information for troubleshooting</li>
     * </ol>
     * </p>
     * <p>
     * <b>Automatic Rollback:</b> Regardless of whether the connection test succeeds or fails,
     * this method always calls {@link #updateAttributeStore} to either keep the new credentials
     * or restore the previous ones. This ensures the extension remains in a consistent state.
     * </p>
     * <p>
     * <b>Error Handling:</b> If the connection test throws an exception or returns a non-success
     * status code, the error is logged and a user-friendly error message is returned. The previous
     * credentials are automatically restored.
     * </p>
     *
     * @param actionable the actionable instance configured with the new credentials for testing
     * @param authType the authentication type being tested
     * @param previousCred a map containing the previous credentials for rollback
     * @return a JSON string containing the test connection response with:
     *         <ul>
     *           <li><b>success:</b> true if connection succeeded, false otherwise</li>
     *           <li><b>message:</b> error message if connection failed, null if succeeded</li>
     *         </ul>
     */
    @NotNull
    public String testConnection(ActionableImpl actionable, String authType, Map<String, Object> previousCred) {
        TestConnectionResponse testConnectionResponse;
        Map.Entry<String, Object> next = previousCred.entrySet().iterator().next();
        try (Response response = actionable.testConnection()) {
            if (response.isSuccessful()) {
                testConnectionResponse = new TestConnectionResponse(true, null, null);
                updateAttributeStore(authType, next);
            } else {
                String errorMessage = AuthResource.TEST_CONNECTION_FAILED_WITH_ERROR_CODE + response.code() + AuthResource.AND_WITH_MESSAGE + response.message();
                logger.debug(errorMessage);
                testConnectionResponse = new TestConnectionResponse(false,
                        AuthResource.TEST_CONNECTION_FAILED_PLEASE_CHECK_EXTENSION_LOGS_FOR_MORE_DETAILS, null);
                updateAttributeStore(authType, next);
            }
        } catch (Exception cause) {
            logger.debug(cause.getMessage());
            testConnectionResponse = new TestConnectionResponse(false, AuthResource.TEST_CONNECTION_FAILED_PLEASE_CHECK_EXTENSION_LOGS_FOR_MORE_DETAILS, null);
            updateAttributeStore(authType, next);
        }
        return GSON_JSON_MAPPER.toString(testConnectionResponse);
    }
}
