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

package app.krista.extensions.development.api.soap;

import app.krista.extensions.development.api.soap.auth.AuthPayload;
import com.google.gson.annotations.SerializedName;
import org.jvnet.hk2.annotations.Service;

import javax.inject.Inject;

/**
 * Immutable container for SOAP API authentication credentials and configuration.
 * <p>
 * This class holds all authentication-related attributes required for making authenticated
 * requests to SOAP services. It supports multiple authentication methods including Basic
 * Authentication and Token-Based Authentication.
 * </p>
 * <p>
 * <b>Supported Authentication Types:</b>
 * <ul>
 *   <li><b>Basic Authentication:</b> Uses username and password</li>
 *   <li><b>Token-Based Authentication:</b> Uses token and token type (e.g., Bearer, API-KEY)</li>
 *   <li><b>No Authentication:</b> For public endpoints (all fields can be null)</li>
 * </ul>
 * </p>
 * <p>
 * <b>Immutability:</b> This class is immutable and thread-safe. All fields are final and
 * set during construction. Once created, the attributes cannot be modified.
 * </p>
 * <p>
 * <b>Serialization:</b> Fields are annotated with {@code @SerializedName} for JSON
 * serialization/deserialization using Gson. This allows the attributes to be stored
 * and retrieved from the KeyValueStore.
 * </p>
 *
 * @see AuthPayload for the mutable payload used during authentication configuration
 * @see app.krista.extensions.development.api.soap.auth.AttributeStore for credential storage
 * @since 2.0.2
 */
@Service
public final class SoapApiAttributes {
    /**
     * The username for Basic Authentication.
     * Null if using Token-Based Authentication or No Authentication.
     */
    @SerializedName("Username")
    private final String username;

    /**
     * The password for Basic Authentication.
     * Null if using Token-Based Authentication or No Authentication.
     */
    @SerializedName("password")
    private final String password;

    /**
     * The service URL used for connection testing.
     * This URL is used to verify that authentication credentials are valid.
     */
    @SerializedName("Api Url")
    private final String apiUrl;

    /**
     * The authentication token for Token-Based Authentication.
     * Null if using Basic Authentication or No Authentication.
     */
    @SerializedName("token")
    private final String token;

    /**
     * The type of token for Token-Based Authentication.
     * Common values include "Bearer", "API-KEY", or custom token types.
     * Null if using Basic Authentication or No Authentication.
     */
    @SerializedName("Token Type")
    private final String tokenType;

    /**
     * The authentication type being used.
     * Determines which credentials (username/password or token) will be used for requests.
     */
    @SerializedName("Auth Type")
    private final AuthPayload.AuthType authType;

    /**
     * Constructs a new SoapApiAttributes with the specified authentication credentials.
     * <p>
     * This constructor is typically called by the dependency injection framework or
     * when deserializing from JSON. For creating instances from an AuthPayload,
     * use the {@link #create(AuthPayload)} factory method instead.
     * </p>
     *
     * @param username the username for Basic Authentication (null for other auth types)
     * @param password the password for Basic Authentication (null for other auth types)
     * @param token the authentication token for Token-Based Authentication (null for other auth types)
     * @param tokenType the type of token (e.g., "Bearer", "API-KEY") (null for other auth types)
     * @param authType the authentication type (Basic, Token, or None)
     * @param apiUrl the service URL for connection testing
     */
    @Inject
    public SoapApiAttributes(String username, String password, String token, String tokenType, AuthPayload.AuthType authType, String apiUrl) {
        this.authType = authType;
        this.apiUrl = apiUrl;
        this.username = username;
        this.password = password;
        this.token = token;
        this.tokenType = tokenType;
    }

    /**
     * Creates a new SoapApiAttributes instance from an AuthPayload.
     * <p>
     * This is the preferred way to create SoapApiAttributes when processing authentication
     * configuration from the UI. It extracts all necessary fields from the payload and
     * creates an immutable attributes object.
     * </p>
     *
     * @param payload the authentication payload containing user-provided credentials
     * @return a new immutable SoapApiAttributes instance
     */
    public static SoapApiAttributes create(AuthPayload payload) {
        return new SoapApiAttributes(payload.getUserName(), payload.getPassword(), payload.getToken(), payload.getTokenType(), payload.getAuthType(), payload.getApiUrl());
    }

    public String getUserName() {
        return username;
    }

    public String getPassWord() {
        return password;
    }

    public String getApiUrl() {
        return apiUrl;
    }

    public String getToken() {
        return token;
    }

    public String getTokenType() {
        return tokenType;
    }

    public AuthPayload.AuthType getAuthType() {
        return authType;
    }

}
