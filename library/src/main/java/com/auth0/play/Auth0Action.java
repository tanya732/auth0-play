package com.auth0.play;

import com.auth0.models.AuthenticationContext;
import play.mvc.Action;
import play.mvc.Http;
import play.mvc.Result;
import play.mvc.Results;
import play.mvc.With;

import javax.inject.Inject;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;

/**
 * Action composition annotation for scope-based authorization on Play controller methods.
 *
 * <p>Usage:
 * <pre>
 * &#64;Auth0Action.RequireScope("read:messages")
 * public Result getMessages(Http.Request request) {
 *     // Only reached if token has "read:messages" scope
 * }
 *
 * &#64;Auth0Action.RequireScope(value = {"read:users", "admin"}, matchAll = true)
 * public Result adminEndpoint(Http.Request request) {
 *     // Requires ALL listed scopes
 * }
 * </pre>
 */
public class Auth0Action extends Action<Auth0Action.RequireScope> {

    @Inject
    public Auth0Action() {}

    @Override
    public CompletionStage<Result> call(Http.Request request) {
        AuthenticationContext ctx = request.attrs().getOptional(Auth0Attrs.AUTHENTICATION_CONTEXT)
                .orElse(null);

        if (ctx == null) {
            return CompletableFuture.completedFuture(
                    Results.unauthorized("{\"error\":\"unauthorized\",\"error_description\":\"No authentication context\"}")
                            .as("application/json"));
        }

        String[] requiredScopes = configuration.value();
        boolean matchAll = configuration.matchAll();

        if (requiredScopes.length > 0) {
            Map<String, Object> claims = ctx.getClaims();
            String scopeClaim = (String) claims.get("scope");

            if (scopeClaim == null || scopeClaim.isEmpty()) {
                return CompletableFuture.completedFuture(
                        Results.forbidden("{\"error\":\"insufficient_scope\",\"error_description\":\"Token has no scopes\"}")
                                .as("application/json"));
            }

            java.util.Set<String> tokenScopes = new java.util.HashSet<>(
                    java.util.Arrays.asList(scopeClaim.split("\\s+")));

            if (matchAll) {
                for (String scope : requiredScopes) {
                    if (!tokenScopes.contains(scope)) {
                        return CompletableFuture.completedFuture(
                                Results.forbidden("{\"error\":\"insufficient_scope\",\"error_description\":\"Missing required scope: " + scope + "\"}")
                                        .as("application/json"));
                    }
                }
            } else {
                boolean hasAny = false;
                for (String scope : requiredScopes) {
                    if (tokenScopes.contains(scope)) {
                        hasAny = true;
                        break;
                    }
                }
                if (!hasAny) {
                    return CompletableFuture.completedFuture(
                            Results.forbidden("{\"error\":\"insufficient_scope\",\"error_description\":\"None of the required scopes present\"}")
                                    .as("application/json"));
                }
            }
        }

        return delegate.call(request);
    }

    /**
     * Annotation to require specific scopes on a controller action.
     */
    @With(Auth0Action.class)
    @Target({ElementType.METHOD, ElementType.TYPE})
    @Retention(RetentionPolicy.RUNTIME)
    public @interface RequireScope {
        /**
         * Required scope(s). If multiple, behavior depends on {@link #matchAll()}.
         */
        String[] value();

        /**
         * If true, ALL scopes must be present. If false (default), ANY one scope suffices.
         */
        boolean matchAll() default false;
    }
}
