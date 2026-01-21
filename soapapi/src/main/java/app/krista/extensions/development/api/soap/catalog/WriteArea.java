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

import app.krista.extension.impl.anno.Attribute;
import app.krista.extension.impl.anno.CatalogRequest;
import app.krista.extension.impl.anno.Domain;
import app.krista.extension.impl.anno.Field;
import app.krista.extensions.development.api.soap.actions.WriteAction;

import javax.inject.Inject;
import java.util.Collections;
import java.util.List;
import java.util.Map;

@Domain(id = "catEntryDomain_d71d6d2e-f830-46bb-aa3d-9453b3de9efa",
        name = "API Integrations",
        ecosystemId = "catEntryEcosystem_954d3331-9431-48e5-bcf2-a51a5453b74f",
        ecosystemName = "Development",
        ecosystemVersion = "2a196e0e-a8d8-4d4e-b545-dce57865dc20")
public class WriteArea {

    private final WriteAction writeable;

    @Inject
    public WriteArea(WriteAction writeable) {
        this.writeable = writeable;
    }

    @CatalogRequest(
            id = "localDomainRequest_4b7f4c35-4632-428c-8337-5505676f08ca",
            name = "Post With Filter",
            description = "The request sends data to the server with specified filters.",
            area = "Write",
            type = CatalogRequest.Type.CHANGE_SYSTEM)
    @Field(name = "Response Info", type = "FreeForm", required = false, attributes = {}, options = {})
    @Field.Desc(name = "Response", type = "[ Composite ]", required = false)
    public Map<String, Object> postWithFilter(
            @Field(name = "URL", type = "Text", required = true, attributes = {}, options = {}) String uRL,
            @Field.Desc(name = "Payload", type = "{ key: Text, value: Text, file: File }", required = false) Map<String, Object> payload,
            @Field.Desc(name = "Query Parameters", type = "[ { key: Text, value: Text } ]", required = true) List<Map<String, Object>> queryParameters) {
        try {
            return writeable.post(uRL, queryParameters, Collections.emptyList(), payload);
        } catch (Exception cause) {
            return Response.create(cause);
        }
    }

    @CatalogRequest(
            id = "localDomainRequest_fb8c4760-a743-4b4a-9367-7c6baaea654e",
            name = "Post With Filter and Header",
            description = "The request sends data to the server with specified filters and headers",
            area = "Write",
            type = CatalogRequest.Type.CHANGE_SYSTEM)
    @Field(name = "Response Info", type = "FreeForm", required = false, attributes = {}, options = {})
    @Field.Desc(name = "Response", type = "[ Composite ]", required = false)
    public Map<String, Object> postWithFilterAndHeader(
            @Field(name = "URL", type = "Text", required = true, attributes = {}, options = {}) String uRL,
            @Field.Desc(name = "Payload", type = "{ key: Text, value: Text, file: File}", required = false) Map<String, Object> payload,
            @Field.Desc(name = "Query Parameters", type = "[ { key: Text, value: Text } ]", required = true) List<Map<String, Object>> queryParameters,
            @Field.Desc(name = "Headers", type = "[ { key: Text, value: Text } ]", required = true) List<Map<String, Object>> headers) {
        try {
            return writeable.post(uRL, queryParameters, headers, payload);
        } catch (Exception cause) {
            return Response.create(cause);
        }
    }

    @CatalogRequest(
            id = "localDomainRequest_c5b23f21-8df6-45a0-9659-ada675643efb",
            name = "Post",
            description = "The request sends data to the server.",
            area = "Write",
            type = CatalogRequest.Type.CHANGE_SYSTEM)
    @Field(name = "Response Info", type = "FreeForm", required = false, attributes = {}, options = {})
    @Field.Desc(name = "Response", type = "[ Composite ]", required = false)
    public Map<String, Object> post(
            @Field(name = "URL", type = "Text", required = true, attributes = {}, options = {}) String uRL,
            @Field.Desc(name = "Payload", type = "{ key: Text, value: Text, file: File }", required = false) Map<String, Object> payload) {
        try {
            return writeable.post(uRL, Collections.emptyList(), Collections.emptyList(), payload);
        } catch (Exception cause) {
            return Response.create(cause);
        }
    }

    @CatalogRequest(
            id = "localDomainRequest_ab390be1-263e-4110-8bd0-1f28123c48e9",
            name = "Post With Headers",
            description = "The request sends data to the server with specified headers.",
            area = "Write",
            type = CatalogRequest.Type.CHANGE_SYSTEM)
    @Field(name = "Response Info", type = "FreeForm", required = false, attributes = {}, options = {})
    @Field.Desc(name = "Response", type = "[ Composite ]", required = false)
    public Map<String, Object> postWithHeaders(
            @Field(name = "URL", type = "Text", required = true, attributes = {}, options = {}) String uRL,
            @Field.Desc(name = "Payload", type = "{ key: Text, value: Text, file: File}", required = false) Map<String, Object> payload,
            @Field.Desc(name = "Headers", type = "[ { key: Text, value: Text } ]", required = true) List<Map<String, Object>> headers) {
        try {
            return writeable.post(uRL, Collections.emptyList(), headers, payload);
        } catch (Exception cause) {
            return Response.create(cause);
        }
    }

    @CatalogRequest(
            id = "localDomainRequest_a6962ac2-aa4a-4e99-afe3-a6975ec212fe",
            name = "Get Post Request Response as File",
            description = "This request sends data to the server with specified filters and headers and give you the response as a file.",
            area = "Write",
            type = CatalogRequest.Type.CHANGE_SYSTEM)
    @Field(name = "Response Info", type = "FreeForm", required = false, attributes = {}, options = {})
    @Field.File(name = "Response File" , multipleFileUpload = false, required = false, attributes = {@Attribute(name = "visualWidth", value = "S")}, options = {})
    public Map<String, Object> getPostRequestResponseAsFile(
            @Field.Text(name = "URL", required = true, attributes = {@Attribute(name = "visualWidth", value = "S")}, options = {}) String uRL,
            @Field.Desc(name = "Payload", type = "{ key: Text, value: Text, file: File }",required = false) Map<String, Object> payload,
            @Field.Desc(name = "Headers", type = "[ { key: Text, value: Text } ]",required = false) List<Map<String, Object>> headers,
            @Field.Desc(name = "Filters", type = "[ { key: Text, value: Text } ]",required = false) List<Map<String, Object>> filters) {
        try {
            return writeable.getPostResponseAsFile(uRL, filters, headers, payload);
        } catch (Exception cause) {
            return Response.create(cause);
        }
    }

}
