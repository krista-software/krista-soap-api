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

package app.krista.extensions.development.api.soap.actions;

import app.krista.extension.executor.Invoker;
import app.krista.extensions.development.api.soap.SoapApiAttributes;
import app.krista.extensions.development.api.soap.auth.AttributeStore;
import app.krista.extensions.development.api.soap.impl.ActionableImpl;
import app.krista.extensions.development.api.soap.impl.Constants;
import app.krista.extensions.development.api.soap.util.KristaMediaClient;
import org.jvnet.hk2.annotations.Service;

import javax.inject.Inject;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import static app.krista.extensions.development.api.soap.impl.Constants.GSON_JSON_MAPPER;

/**
 * Class responsible for SOAP REST API calls.
 * The HTTP POST method sends data to the server.
 * The type of the body of the request is indicated by the Content-Type header.
 */
@Service
public class WriteAction {
    private final ActionableImpl actionable;
    private final Invoker invoker;
    private final AttributeStore attributeStore;
    private final KristaMediaClient kristaMediaClient;


    @Inject
    public WriteAction(AttributeStore attributeStore, Invoker invoker, KristaMediaClient kristaMediaClient) {
        this.invoker = invoker;
        this.attributeStore = attributeStore;
        this.kristaMediaClient = kristaMediaClient;
        this.actionable = (!attributeStore.listValues().iterator().hasNext()) ? new ActionableImpl(null, invoker, attributeStore, kristaMediaClient) : new ActionableImpl(GSON_JSON_MAPPER.fromString(attributeStore.listValues().iterator().next().toString(),
                SoapApiAttributes.class), invoker, attributeStore, kristaMediaClient); // setting SoapApiAttributes null when Authentication Tab is Empty and user trying to execute API calls through authentication header
    }

    public Invoker getInvoker() {
        return invoker;
    }

    public AttributeStore getAttributeStore() {
        return attributeStore;
    }

    public Map<String, Object> post(String url) {
        return post(url, Collections.emptyList());
    }

    public Map<String, Object> post(String url, List<Map<String, Object>> queryParameters) {
        return post(url, queryParameters, Collections.emptyList());
    }

    public Map<String, Object> post(String url, List<Map<String, Object>> queryParameters, List<Map<String, Object>> headers) {
        return post(url, queryParameters, headers, Map.of());
    }

    public Map<String, Object> post(String url, List<Map<String, Object>> queryParameters, List<Map<String, Object>> headers, Map<String, Object> payload) {
        return actionable.executeApiRequest(url, Constants.HTTP_POST, queryParameters, headers, payload);
    }

    public Map<String, Object> getPostResponseAsFile(String url, List<Map<String, Object>> filters, List<Map<String, Object>> headers, Map<String, Object> payload) {
        return actionable.fetchApiResponseFile(url, Constants.HTTP_POST, filters, headers, payload);
    }
}
