package de.hitohitonika.debt;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Optional;

import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.jboss.resteasy.reactive.server.ServerRequestFilter;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.core.Response;

@ApplicationScoped
public class HeaderFilter {
    @ConfigProperty(name = "app.gate.header", defaultValue = "X-Gate-Token")
    String headerName;

    @ConfigProperty(name = "app.gate.secret")
    String secret;

    @ServerRequestFilter(preMatching = true)
    public Optional<Response> check(ContainerRequestContext ctx) {
        String actual = ctx.getHeaderString(headerName);
        boolean ok = actual != null && MessageDigest.isEqual(
                actual.getBytes(StandardCharsets.UTF_8),
                secret.getBytes(StandardCharsets.UTF_8));
        return ok ? Optional.empty() : Optional.of(Response.status(Response.Status.FORBIDDEN).build());
    }
}
