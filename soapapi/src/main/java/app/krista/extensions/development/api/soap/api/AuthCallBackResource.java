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
import app.krista.ksdk.authentication.AuthorizationListener;
import app.krista.ksdk.context.AuthorizationContext;
import javax.inject.Inject;
import javax.ws.rs.Path;


@Path("/")
public class AuthCallBackResource {
    private final AuthorizationContext context;
    private final AuthorizationListener authorizationListener;
    private final Invoker invoker;

    @Inject
    public AuthCallBackResource(AuthorizationContext context, AuthorizationListener authorizationListener,
                                Invoker invoker) {
        this.context = context;
        this.authorizationListener = authorizationListener;
        this.invoker = invoker;
    }

    public AuthorizationContext getContext() {
        return context;
    }

    public AuthorizationListener getAuthorizationListener() {
        return authorizationListener;
    }

    public Invoker getInvoker() {
        return invoker;
    }

}
