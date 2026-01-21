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

import app.krista.extension.impl.anno.Extension;
import app.krista.extension.impl.anno.InvokerRequest;
import app.krista.extension.impl.anno.Java;
import app.krista.extension.impl.anno.StaticResource;

import java.util.Map;

/**
 * Main entry point for the SOAP API Extension.
 * <p>
 * This extension provides comprehensive HTTP operations (GET, POST, PUT, PATCH, DELETE) for
 * interacting with SOAP and REST services. It supports multiple authentication methods,
 * flexible parameter handling, and file operations.
 * </p>
 * <p>
 * <b>Key Features:</b>
 * <ul>
 *   <li>Multiple authentication methods (Basic Auth, Token-Based Auth, No Auth)</li>
 *   <li>Full HTTP method support (GET, POST, PUT, PATCH, DELETE)</li>
 *   <li>Query parameters and custom headers support</li>
 *   <li>XML payload handling with security features (XXE prevention)</li>
 *   <li>File upload and download capabilities</li>
 *   <li>User-friendly error messages with actionable resolutions</li>
 * </ul>
 * </p>
 * <p>
 * <b>Extension Configuration:</b>
 * <ul>
 *   <li><b>Version:</b> 2.0.2</li>
 *   <li><b>Name:</b> Soap API</li>
 *   <li><b>Java Version:</b> Java 21</li>
 *   <li><b>Krista Platform:</b> 3.3.1+</li>
 * </ul>
 * </p>
 * <p>
 * <b>Custom Tabs:</b> This extension provides two custom tabs in the Krista UI:
 * <ul>
 *   <li><b>Authentication:</b> Configure authentication credentials and test connections</li>
 *   <li><b>Documentation:</b> Access comprehensive documentation and usage guides</li>
 * </ul>
 * </p>
 * <p>
 * <b>Architecture:</b> The extension follows a layered architecture:
 * <ul>
 *   <li><b>Extension Layer:</b> Entry point and configuration (this class)</li>
 *   <li><b>Presentation Layer:</b> React UI and REST endpoints for authentication</li>
 *   <li><b>Catalog Layer:</b> Domain areas with catalog requests (Read, Write, Update, Delete, Download)</li>
 *   <li><b>Business Logic Layer:</b> Action classes for HTTP operations</li>
 *   <li><b>Execution Layer:</b> HTTP request execution and XML processing</li>
 * </ul>
 * </p>
 *
 * @see app.krista.extensions.development.api.soap.actions.ReadAction for GET operations
 * @see app.krista.extensions.development.api.soap.actions.WriteAction for POST operations
 * @see app.krista.extensions.development.api.soap.actions.ModifyAction for PUT/PATCH operations
 * @see app.krista.extensions.development.api.soap.actions.RemoveAction for DELETE operations
 * @since 2.0.2
 */
@Extension(version = "2.0.3", name = "Soap API",jaxrsId = SoapApiExtension.JAXRS_ID)
@StaticResource(path = "docs", file = "docs")
@Java(version = Java.Version.JAVA_21)
public class SoapApiExtension {
    /**
     * The JAX-RS application ID used for REST endpoint registration.
     * This ID is used to identify the extension's REST resources in the Krista platform.
     */
    protected static final String JAXRS_ID = "soap";

    /**
     * Provides custom tabs for the extension UI.
     * <p>
     * This method is called by the Krista platform to register custom tabs that appear
     * in the extension's interface. The tabs provide access to authentication configuration
     * and comprehensive documentation.
     * </p>
     *
     * @return a map of tab names to their corresponding URLs:
     *         <ul>
     *           <li><b>Authentication:</b> {@code soap/auth/docs/} - Configure credentials and test connections</li>
     *           <li><b>Documentation:</b> {@code static/docs} - Access user guides and API reference</li>
     *         </ul>
     */
    @InvokerRequest(InvokerRequest.Type.CUSTOM_TABS)
    public Map<String, String> getCustomTabs() {
        return Map.of("Authentication", "soap/auth/docs/", "Documentation", "static/docs");
    }

}
