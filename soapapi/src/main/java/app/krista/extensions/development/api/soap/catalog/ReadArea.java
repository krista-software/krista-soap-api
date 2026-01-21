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
import app.krista.extensions.development.api.soap.actions.ReadAction;

import javax.inject.Inject;
import java.util.Collections;
import java.util.List;
import java.util.Map;

@Domain(id = "catEntryDomain_d71d6d2e-f830-46bb-aa3d-9453b3de9efa",
        name = "API Integrations",
        ecosystemId = "catEntryEcosystem_954d3331-9431-48e5-bcf2-a51a5453b74f",
        ecosystemName = "Development",
        ecosystemVersion = "2a196e0e-a8d8-4d4e-b545-dce57865dc20")
public class ReadArea {

    private final ReadAction readable;

    @Inject
    public ReadArea(ReadAction readable) {
        this.readable = readable;
    }

    @CatalogRequest(
            id = "localDomainRequest_8d176519-04c5-4c18-9b3b-3b7e4b76221f",
            name = "GetWithFilters",
            description = "The request that reads data from the specified resource with given filter parameters",
            area = "Read",
            type = CatalogRequest.Type.QUERY_SYSTEM)
    @Field(name = "Response Info", type = "FreeForm", required = false, attributes = {}, options = {})
    @Field.Desc(name = "Response", type = "[ Composite ]", required = false)
    public Map<String, Object> getWithFilters(
            @Field(name = "URL", type = "Text", required = true, attributes = {}, options = {}) String uRL,
            @Field.Desc(name = "QueryParameters", type = "[ { key: Text, value: Text } ]", required = true) List<Map<String, Object>> queryParameters) {
        try {
            return readable.get(uRL, queryParameters, Collections.emptyList());
        } catch (Exception cause) {
            return Response.create(cause);
        }
    }

    @CatalogRequest(
            id = "localDomainRequest_5bac6ba1-e63a-4f9b-9b56-451cdf7ae93c",
            name = "Get With Headers",
            description = "The request read data from specified resources with given headers",
            area = "Read",
            type = CatalogRequest.Type.QUERY_SYSTEM)
    @Field(name = "Response Info", type = "FreeForm", required = false, attributes = {}, options = {})
    @Field.Desc(name = "Response", type = "[ Composite ]", required = false)
    public Map<String, Object> getWithHeaders(
            @Field(name = "URL", type = "Text", required = true, attributes = {}, options = {}) String uRL,
            @Field.Desc(name = "Headers", type = "[ { key: Text, value: Text } ]", required = true) List<Map<String, Object>> headers) {
        try {
            return readable.get(uRL, Collections.emptyList(), headers);
        } catch (Exception cause) {
            return Response.create(cause);
        }
    }

    @CatalogRequest(
            id = "localDomainRequest_6c4a4c66-df41-4d0a-8764-00c36e5a8a53",
            name = "Get",
            description = "The request is responsible for reading data from the specified resource",
            area = "Read",
            type = CatalogRequest.Type.QUERY_SYSTEM)
    @Field(name = "Response Info", type = "FreeForm", required = false, attributes = {}, options = {})
    @Field.Desc(name = "Response", type = "[ Composite ]", required = false)
    public Map<String, Object> get(
            @Field(name = "URL", type = "Text", required = true, attributes = {}, options = {}) String uRL) {
        try {
            return readable.get(uRL, Collections.emptyList(), Collections.emptyList());
        } catch (Exception cause) {
            return Response.create(cause);
        }
    }

    @CatalogRequest(
            id = "localDomainRequest_d41e1993-8f65-4d0a-ae27-2f98c43654f9",
            name = "Get With Filters and Headers",
            description = "The request reads data from the specified resource with given filters and headers",
            area = "Read",
            type = CatalogRequest.Type.QUERY_SYSTEM)
    @Field(name = "Response Info", type = "FreeForm", required = false, attributes = {}, options = {})
    @Field.Desc(name = "Response", type = "[ Composite ]", required = false)
    public Map<String, Object> getWithFiltersAndHeaders(
            @Field(name = "URL", type = "Text", required = true, attributes = {}, options = {}) String uRL,
            @Field.Desc(name = "Filters", type = "[ { key: Text, value: Text } ]", required = true) List<Map<String, Object>> filters,
            @Field.Desc(name = "Headers", type = "[ { key: Text, value: Text } ]", required = true) List<Map<String, Object>> headers) {
        try {
            return readable.get(uRL, filters, headers);
        } catch (Exception cause) {
            return Response.create(cause);
        }
    }

    @CatalogRequest(
            id = "localDomainRequest_57376c36-39a9-4bf1-a157-3daa61b2c602",
            name = "Get Response as a file",
            description = "Get Response as a file",
            area = "Read",
            type = CatalogRequest.Type.CHANGE_SYSTEM)
    @Field(name = "Response Info", type = "FreeForm", required = false, attributes = {}, options = {})
    @Field.File(name = "Response File" , multipleFileUpload = false, required = false, attributes = {@Attribute(name = "visualWidth", value = "S")}, options = {})
    public Map<String, Object> getResponseAsAFile(
            @Field.Text(name = "Url", required = true, attributes = {@Attribute(name = "visualWidth", value = "S")}, options = {}) String url,
            @Field.Desc(name = "Filters", type = "[ { key: Text, value: Text } ]",required = false) List<Map<String, Object>> filters,
            @Field.Desc(name = "Headers", type = "[ { key: Text, value: Text } ]",required = false) List<Map<String, Object>> headers) {
        try {
            return readable.getPostResponseAsFile(url, filters, headers);
        } catch (Exception cause) {
            return Response.create(cause);
        }
    }
}
