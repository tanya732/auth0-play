package com.auth0.play;

import com.auth0.models.AuthenticationContext;
import play.libs.typedmap.TypedKey;

/**
 * Typed attribute keys for storing Auth0 authentication data in Play request attributes.
 *
 * <p>Usage in controllers:
 * <pre>
 * public Result securedEndpoint(Http.Request request) {
 *     AuthenticationContext ctx = request.attrs().get(Auth0Attrs.AUTHENTICATION_CONTEXT);
 *     Map&lt;String, Object&gt; claims = ctx.getClaims();
 *     String sub = (String) claims.get("sub");
 *     // ...
 * }
 * </pre>
 */
public final class Auth0Attrs {

    private Auth0Attrs() {}

    /**
     * Request attribute key for the authenticated context.
     * Present only after successful token validation by {@link Auth0Filter}.
     */
    public static final TypedKey<AuthenticationContext> AUTHENTICATION_CONTEXT =
            TypedKey.create("auth0.authenticationContext");
}
