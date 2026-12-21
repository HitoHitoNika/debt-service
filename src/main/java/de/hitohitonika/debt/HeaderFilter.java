package de.hitohitonika.debt;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.UUID;

import org.jboss.resteasy.reactive.RestResponse;
import org.jboss.resteasy.reactive.server.ServerRequestFilter;

import io.quarkus.logging.Log;
import io.quarkus.runtime.Startup;
import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.core.HttpHeaders;

/**
 * Only applies to resources annotated with {@link GateProtected}; no path checks at runtime.
 */
@Startup
@ApplicationScoped
public class HeaderFilter {
    private static final String HEADER_NAME = "X-Gate-Token";

    private String secret;
    private byte[] secretBytes;

    @PostConstruct
    void init() {
        this.secret = UUID.randomUUID().toString();
        this.secretBytes = secret.getBytes(StandardCharsets.UTF_8);
        Log.info("Secret is: " + secret);
    }

    @GateProtected
    @ServerRequestFilter
    public RestResponse<Void> check(HttpHeaders headers) {
        String actual = headers.getHeaderString(HEADER_NAME);
        boolean ok = actual != null
                && MessageDigest.isEqual(actual.getBytes(StandardCharsets.UTF_8), secretBytes);
        return ok ? null : RestResponse.status(RestResponse.Status.FORBIDDEN);
    }
}
