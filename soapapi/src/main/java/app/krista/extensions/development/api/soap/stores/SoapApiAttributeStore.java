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

package app.krista.extensions.development.api.soap.stores;

import app.krista.extension.util.InvokerAttributes;
import app.krista.extensions.development.api.soap.SoapApiAttributes;
import app.krista.extensions.development.api.soap.auth.AuthPayload;
import app.krista.extensions.development.api.soap.impl.Constants;
import app.krista.extensions.util.KeyValueStore;
import app.krista.model.field.util.JavaTypes;
import org.jvnet.hk2.annotations.Service;

import javax.inject.Inject;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import static app.krista.extensions.development.api.soap.impl.Constants.GSON_JSON_MAPPER;

@Service
public class SoapApiAttributeStore {
    private final KeyValueStore store;

    @Inject
    public SoapApiAttributeStore(KeyValueStore store) {
        this.store = store;
    }

    public SoapApiAttributes load(String authContextId) {
        Map<String, Object> attributes = GSON_JSON_MAPPER.fromString((String) store.get(authContextId), JavaTypes.getTypedClass(Map.class, String.class, Object.class));
        return new SoapApiAttributes(InvokerAttributes.getStringOrNull(attributes, Constants.USERNAME),
                InvokerAttributes.getStringOrNull(attributes, Constants.PASSWORD),
                InvokerAttributes.getStringOrNull(attributes, Constants.TOKEN),
                InvokerAttributes.getStringOrNull(attributes, Constants.TOKEN_TYPE),
                AuthPayload.AuthType.valueOf(InvokerAttributes.getStringOrEmpty(attributes, Constants.AUTH_TYPE)),
                InvokerAttributes.getStringOrNull(attributes, Constants.API_URL));
    }

    public String save(SoapApiAttributes soapApiAttributes) {
        String authContextId = UUID.randomUUID().toString();
        return getKey(soapApiAttributes, authContextId);
    }


    /**
     * Removes given authContext id from KeyValueStore
     *
     * @param authContextId authContext id
     */
    public void remove(String authContextId) {
        store.remove(authContextId);
    }

    public String saveCred(SoapApiAttributes soapApiAttributes, String key) {
        return getKey(soapApiAttributes, key);
    }

    private String getKey(SoapApiAttributes soapApiAttributes, String key) {
        HashMap<String, Object> map = new HashMap<>();

        addAttributeIfNotNull(map, Constants.USERNAME, soapApiAttributes.getUserName());
        addAttributeIfNotNull(map, Constants.TOKEN, soapApiAttributes.getToken());
        addAttributeIfNotNull(map, Constants.TOKEN_TYPE, soapApiAttributes.getTokenType());
        addAttributeIfNotNull(map, Constants.PASSWORD, soapApiAttributes.getPassWord());
        addAttributeIfNotNull(map, Constants.AUTH_TYPE, soapApiAttributes.getAuthType());
        addAttributeIfNotNull(map, Constants.API_URL, soapApiAttributes.getApiUrl());
        store.put(key, GSON_JSON_MAPPER.toString(map));
        return key;
    }

    private void addAttributeIfNotNull(HashMap<String, Object> map, String attributeName, Object attributeValue) {
        if (attributeValue != null) {
            map.put(attributeName, attributeValue);
        }
    }
}
