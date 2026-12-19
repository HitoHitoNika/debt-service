package de.hitohitonika.debt;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Optional;
import java.util.UUID;

import org.jboss.resteasy.reactive.server.ServerRequestFilter;

import io.quarkus.logging.Log;
import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.core.Response;

@ApplicationScoped
public class HeaderFilter {
    private final String headerName = "X-Gate-Token";

    private String secret;

    @PostConstruct
    void init() {
        this.secret = UUID.randomUUID().toString();
        Log.info("Secret is: " + secret);
    }

    @ServerRequestFilter(preMatching = true)
    public Optional<Response> check(ContainerRequestContext ctx) {
        String path = ctx.getUriInfo().getPath();

        if (!path.startsWith("/")) {
            path = "/" + path;
        }

        if (path.equals("/debts") || path.startsWith("/debts/")) {
            return Optional.empty();
        }

        String actual = ctx.getHeaderString(headerName);
        boolean ok = actual != null && MessageDigest.isEqual(
                actual.getBytes(StandardCharsets.UTF_8),
                secret.getBytes(StandardCharsets.UTF_8));
        return ok ? Optional.empty() : Optional.of(Response.status(Response.Status.FORBIDDEN).build());
    }
}
