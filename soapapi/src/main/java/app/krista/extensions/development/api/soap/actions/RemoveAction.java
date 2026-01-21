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
 * Class responsible for delete SOAP API calls.
 * The HTTP DELETE request method deletes the specified resource.
 */
@Service
public class RemoveAction {
    private final ActionableImpl actionable;
    private final Invoker invoker;
    private final AttributeStore attributeStore;
    private final KristaMediaClient kristaMediaClient;


    @Inject
    public RemoveAction(AttributeStore attributeStore, Invoker invoker, KristaMediaClient kristaMediaClient) {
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

    public Map<String, Object> delete(String url) {
        return delete(url, Collections.emptyList());
    }

    public Map<String, Object> delete(String url, List<Map<String, Object>> queryParameters) {
        return delete(url, queryParameters, Collections.emptyList());
    }

    public Map<String, Object> delete(String url, List<Map<String, Object>> queryParameters, List<Map<String, Object>> headers) {
        return actionable.executeApiRequest(url, Constants.HTTP_DELETE, queryParameters, headers, Map.of());
    }
}
