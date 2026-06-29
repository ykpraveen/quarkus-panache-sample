package com.example.orders.client;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.client.ClientRequestContext;
import jakarta.ws.rs.client.ClientRequestFilter;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.ext.Provider;
import java.io.IOException;

import io.quarkus.security.credential.TokenCredential;
import io.quarkus.security.identity.SecurityIdentity;

@Provider
@ApplicationScoped
public class JwtPropagationFilter implements ClientRequestFilter {

    @Inject
    SecurityIdentity securityIdentity;

    @Override
    public void filter(ClientRequestContext requestContext) throws IOException {
        if (securityIdentity != null) {
            TokenCredential tokenCred = securityIdentity.getCredential(TokenCredential.class);
            if (tokenCred != null) {
                requestContext.getHeaders().add(HttpHeaders.AUTHORIZATION, "Bearer " + tokenCred.getToken());
            }
        }
    }
}
