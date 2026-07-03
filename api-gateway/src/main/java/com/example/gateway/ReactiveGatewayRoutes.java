package com.example.gateway;

import io.quarkus.vertx.web.Route;
import io.quarkus.vertx.web.RouteFilter;
import io.vertx.core.Vertx;
import io.vertx.core.buffer.Buffer;
import io.vertx.ext.web.RoutingContext;
import io.vertx.ext.web.client.HttpResponse;
import io.vertx.ext.web.client.WebClient;
import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.util.Set;
import java.util.UUID;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.eclipse.microprofile.jwt.JsonWebToken;
import org.slf4j.MDC;

@ApplicationScoped
public class ReactiveGatewayRoutes {

    private static final String CORRELATION_ID_HEADER = "X-Correlation-Id";

    @ConfigProperty(name = "gateway.identity-base-url")
    String identityBaseUrl;

    @ConfigProperty(name = "gateway.catalog-base-url")
    String catalogBaseUrl;

    @ConfigProperty(name = "gateway.order-base-url")
    String orderBaseUrl;

    @ConfigProperty(name = "gateway.frontend-base-url")
    String frontendBaseUrl;

    @Inject
    Vertx vertx;

    @Inject
    JsonWebToken jwt;

    private WebClient client;

    @PostConstruct
    void init() {
        this.client = WebClient.create(vertx);
    }

    @RouteFilter
    void correlationIdFilter(RoutingContext ctx) {
        String correlationId = ctx.request().getHeader(CORRELATION_ID_HEADER);
        if (correlationId == null || correlationId.isBlank()) {
            correlationId = UUID.randomUUID().toString();
        }
        ctx.put("correlationId", correlationId);
        MDC.put("correlationId", correlationId);
        ctx.addHeadersEndHandler(v -> MDC.remove("correlationId"));
        ctx.next();
    }

    @Route(path = "/api/v1/identity/*", methods = Route.HttpMethod.GET)
    @Route(path = "/api/v1/identity/*", methods = Route.HttpMethod.POST)
    void identity(RoutingContext ctx) {
        proxy(ctx, identityBaseUrl);
    }

    @Route(path = "/api/v1/catalog/*", methods = Route.HttpMethod.GET)
    void catalogGet(RoutingContext ctx) {
        if (requireRoles(ctx, "USER", "ADMIN")) return;
        proxy(ctx, catalogBaseUrl);
    }

    @Route(path = "/api/v1/catalog/*", methods = Route.HttpMethod.POST)
    @Route(path = "/api/v1/catalog/*", methods = Route.HttpMethod.DELETE)
    void catalogWrite(RoutingContext ctx) {
        if (requireRoles(ctx, "ADMIN")) return;
        proxy(ctx, catalogBaseUrl);
    }

    @Route(path = "/api/v1/orders", methods = Route.HttpMethod.GET)
    @Route(path = "/api/v1/orders/*", methods = Route.HttpMethod.GET)
    @Route(path = "/api/v1/orders", methods = Route.HttpMethod.POST)
    @Route(path = "/api/v1/orders/*", methods = Route.HttpMethod.POST)
    void ordersReadWrite(RoutingContext ctx) {
        if (requireRoles(ctx, "USER", "ADMIN")) return;
        proxy(ctx, orderBaseUrl);
    }

    @Route(path = "/api/v1/orders/*", methods = Route.HttpMethod.PUT)
    void ordersAdmin(RoutingContext ctx) {
        if (requireRoles(ctx, "ADMIN")) return;
        proxy(ctx, orderBaseUrl);
    }

    @Route(path = "/*", methods = Route.HttpMethod.GET, order = 1000)
    void frontend(RoutingContext ctx) {
        String path = ctx.normalizedPath();
        if (path != null && path.startsWith("/api/")) {
            ctx.response().setStatusCode(404).end();
            return;
        }
        proxyFrontend(ctx);
    }

    private boolean requireRoles(RoutingContext ctx, String... allowed) {
        if (jwt == null || jwt.getSubject() == null) {
            ctx.response().setStatusCode(401).end("{\"error\":\"Unauthorized\"}");
            return true;
        }
        Set<String> groups = jwt.getGroups();
        for (String role : allowed) {
            if (groups.contains(role)) return false;
        }
        ctx.response().setStatusCode(403).end("{\"error\":\"Forbidden\"}");
        return true;
    }

    private void proxy(RoutingContext ctx, String baseUrl) {
        io.vertx.core.http.HttpMethod method = io.vertx.core.http.HttpMethod.valueOf(ctx.request().method().name());
        String targetPath = ctx.normalizedPath();
        String query = ctx.request().query();
        if (query != null && !query.isBlank()) {
            targetPath += "?" + query;
        }
        String targetUrl = baseUrl + targetPath;

        var req = client.requestAbs(method, targetUrl);

        String auth = ctx.request().getHeader("Authorization");
        if (auth != null) req.putHeader("Authorization", auth);

        String correlationId = ctx.get("correlationId");
        if (correlationId != null) req.putHeader(CORRELATION_ID_HEADER, correlationId);

        String idempotencyKey = ctx.request().getHeader("Idempotency-Key");
        if (idempotencyKey != null) req.putHeader("Idempotency-Key", idempotencyKey);

        String contentType = ctx.request().getHeader("Content-Type");
        if (contentType != null) req.putHeader("Content-Type", contentType);

        if (method == io.vertx.core.http.HttpMethod.GET || method == io.vertx.core.http.HttpMethod.DELETE) {
            req.send().onSuccess(resp -> sendResponse(ctx, resp))
                    .onFailure(err -> sendError(ctx, err));
        } else {
            Buffer body = ctx.body() != null ? ctx.body().buffer() : null;
            req.sendBuffer(body != null ? body : Buffer.buffer())
                    .onSuccess(resp -> sendResponse(ctx, resp))
                    .onFailure(err -> sendError(ctx, err));
        }
    }

    private void proxyFrontend(RoutingContext ctx) {
        String targetPath = ctx.normalizedPath();
        if (targetPath == null || targetPath.isEmpty()) {
            targetPath = "/";
        }
        String query = ctx.request().query();
        String targetUrl = frontendBaseUrl + targetPath;
        if (query != null && !query.isBlank()) {
            targetUrl += "?" + query;
        }

        client.getAbs(targetUrl).send()
                .onSuccess(resp -> {
                    ctx.response().setStatusCode(resp.statusCode());
                    resp.headers().forEach(entry -> {
                        String name = entry.getKey();
                        if ("Content-Type".equalsIgnoreCase(name)
                                || "Cache-Control".equalsIgnoreCase(name)
                                || "ETag".equalsIgnoreCase(name)
                                || "Last-Modified".equalsIgnoreCase(name)) {
                            ctx.response().putHeader(name, entry.getValue());
                        }
                    });
                    ctx.response().end(resp.body());
                })
                .onFailure(err -> ctx.response().setStatusCode(502).end("Gateway frontend error"));
    }

    private void sendResponse(RoutingContext ctx, HttpResponse<Buffer> resp) {
        ctx.response().setStatusCode(resp.statusCode());
        resp.headers().forEach(entry -> ctx.response().putHeader(entry.getKey(), entry.getValue()));
        Buffer body = resp.body();
        if (body != null) {
            ctx.response().end(body);
        } else {
            ctx.response().end();
        }
    }

    private void sendError(RoutingContext ctx, Throwable err) {
        ctx.response().setStatusCode(502).end("Gateway error: " + err.getMessage());
    }
}
