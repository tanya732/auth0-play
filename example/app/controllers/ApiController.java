package controllers;

import com.auth0.models.AuthenticationContext;
import com.auth0.play.Auth0Action;
import com.auth0.play.Auth0Attrs;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import play.libs.Json;
import play.mvc.Controller;
import play.mvc.Http;
import play.mvc.Result;
import play.mvc.With;

import javax.inject.Singleton;
import java.util.Map;

/**
 * Protected API controller — all endpoints require a valid access token.
 * The Auth0Filter validates the token before requests reach these methods.
 */
@Singleton
public class ApiController extends Controller {

    /**
     * GET /api/messages
     * Requires a valid access token (enforced by Auth0Filter).
     */
    public Result getMessages(Http.Request request) {
        AuthenticationContext ctx = request.attrs().get(Auth0Attrs.AUTHENTICATION_CONTEXT);
        Map<String, Object> claims = ctx.getClaims();

        ObjectNode response = Json.newObject();
        response.put("message", "Hello from a protected endpoint!");
        response.put("sub", (String) claims.get("sub"));

        ArrayNode messages = response.putArray("messages");
        messages.add("Message 1: Welcome to the Auth0 Play SDK");
        messages.add("Message 2: Your token was validated successfully");
        messages.add("Message 3: DPoP support is built-in");

        return ok(response).as("application/json");
    }

    /**
     * GET /api/messages/admin
     * Requires "read:admin-messages" scope in addition to a valid token.
     */
    @Auth0Action.RequireScope("read:admin-messages")
    public Result getAdminMessages(Http.Request request) {
        AuthenticationContext ctx = request.attrs().get(Auth0Attrs.AUTHENTICATION_CONTEXT);

        ObjectNode response = Json.newObject();
        response.put("message", "Hello from the admin endpoint!");
        response.put("sub", (String) ctx.getClaims().get("sub"));

        ArrayNode messages = response.putArray("messages");
        messages.add("Admin Message 1: You have elevated permissions");
        messages.add("Admin Message 2: This requires read:admin-messages scope");

        return ok(response).as("application/json");
    }

    /**
     * GET /api/profile
     * Returns the authenticated user's token claims.
     */
    public Result getProfile(Http.Request request) {
        AuthenticationContext ctx = request.attrs().get(Auth0Attrs.AUTHENTICATION_CONTEXT);
        Map<String, Object> claims = ctx.getClaims();

        ObjectNode response = Json.newObject();
        response.put("sub", (String) claims.get("sub"));
        response.put("iss", (String) claims.get("iss"));
        response.put("scope", (String) claims.get("scope"));

        if (claims.containsKey("exp")) {
            response.put("exp", ((Number) claims.get("exp")).longValue());
        }
        if (claims.containsKey("iat")) {
            response.put("iat", ((Number) claims.get("iat")).longValue());
        }

        return ok(response).as("application/json");
    }
}
