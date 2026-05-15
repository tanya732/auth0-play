package controllers;

import com.fasterxml.jackson.databind.node.ObjectNode;
import play.libs.Json;
import play.mvc.Controller;
import play.mvc.Http;
import play.mvc.Result;

import javax.inject.Singleton;

/**
 * Public controller — endpoints here are in the excluded-paths list
 * and do not require authentication.
 */
@Singleton
public class HomeController extends Controller {

    public Result index(Http.Request request) {
        ObjectNode response = Json.newObject();
        response.put("message", "Auth0 Play Framework SDK Example");
        response.put("docs", "See /health for health check, /api/messages for protected endpoint");
        return ok(response).as("application/json");
    }

    public Result health() {
        ObjectNode response = Json.newObject();
        response.put("status", "ok");
        return ok(response).as("application/json");
    }

    public Result publicEndpoint() {
        ObjectNode response = Json.newObject();
        response.put("message", "This is a public endpoint — no authentication required");
        return ok(response).as("application/json");
    }
}
