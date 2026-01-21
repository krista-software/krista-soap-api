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

/**
 * Class responsible for PUT SOAP API calls.
 * The HTTP PUT request method creates a new resource or replaces
 * a representation of the target resource with the request payload.
 */
@Service
public class ModifyAction {
    private final ActionableImpl actionable;
    private final Invoker invoker;
    private final AttributeStore attributeStore;
    private final KristaMediaClient kristaMediaClient;

    @Inject
    public ModifyAction(AttributeStore attributeStore, Invoker invoker, KristaMediaClient kristaMediaClient) {
        this.invoker = invoker;
        this.attributeStore = attributeStore;
        this.kristaMediaClient = kristaMediaClient;
        this.actionable = (!attributeStore.listValues().iterator().hasNext()) ? new ActionableImpl(null, invoker, attributeStore, kristaMediaClient) : new ActionableImpl(Constants.GSON_JSON_MAPPER.fromString(attributeStore.listValues().iterator().next().toString(),
                SoapApiAttributes.class), invoker, attributeStore, kristaMediaClient); // setting RestApiAttributes null when Authentication Tab is Empty and user trying to execute API calls through authentication header
    }

    public Invoker getInvoker() {
        return invoker;
    }

    public AttributeStore getAttributeStore() {
        return attributeStore;
    }

    public Map<String, Object> put(String url, String requestType) {
        return put(url, requestType, Collections.emptyList());
    }

    public Map<String, Object> put(String url, String requestType, List<Map<String, Object>> queryParameters) {
        return put(url, requestType, queryParameters, Collections.emptyList());
    }

    public Map<String, Object> put(String url, String requestType, List<Map<String, Object>> queryParameters, List<Map<String, Object>> headers) {
        return put(url, requestType, queryParameters, headers, Map.of());
    }

    public Map<String, Object> put(String url, String requestType, List<Map<String, Object>> queryParameters, List<Map<String, Object>> headers, Map<String, Object> payload) {
        if (requestType.equalsIgnoreCase(Constants.HTTP_PATCH)) {
            return actionable.executeApiRequest(url, Constants.HTTP_PATCH, queryParameters, headers, payload);
        } else {
            return actionable.executeApiRequest(url, Constants.HTTP_PUT, queryParameters, headers, payload);
        }
    }
}
