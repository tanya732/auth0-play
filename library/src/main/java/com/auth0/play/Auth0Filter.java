package com.auth0.play;

import com.auth0.AuthClient;
import com.auth0.exception.BaseAuthException;
import com.auth0.models.AuthenticationContext;
import com.auth0.models.HttpRequestInfo;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.apache.pekko.stream.Materializer;
import play.mvc.Filter;
import play.mvc.Http;
import play.mvc.Result;
import play.mvc.Results;

import javax.inject.Inject;
import javax.inject.Singleton;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.function.Function;

/**
 * Play Framework filter that authenticates incoming HTTP requests using Auth0.
 *
 * <p>This filter extracts the Authorization header, validates the token via the core SDK,
 * and either attaches the {@link AuthenticationContext} to the request attributes or
 * returns an appropriate error response.
 *
 * <p>Requests to paths listed in {@code auth0.excluded-paths} bypass authentication.
 *
 * <p>On success, the authenticated context is available via:
 * <pre>
 * AuthenticationContext ctx = request.attrs().get(Auth0Attrs.AUTHENTICATION_CONTEXT);
 * </pre>
 */
@Singleton
public class Auth0Filter extends Filter {

    private final AuthClient authClient;
    private final Set<String> excludedPaths;
    private final ObjectMapper objectMapper;

    @Inject
    public Auth0Filter(Materializer materializer, AuthClient authClient, Auth0Config config,
                       play.api.Configuration configuration) {
        super(materializer);
        this.authClient = authClient;
        this.objectMapper = new ObjectMapper();

        // Load excluded paths from configuration
        if (configuration.underlying().hasPath("auth0.excluded-paths")) {
            this.excludedPaths = new HashSet<>(
                    configuration.underlying().getStringList("auth0.excluded-paths"));
        } else {
            this.excludedPaths = Collections.emptySet();
        }
    }

    @Override
    public CompletionStage<Result> apply(
            Function<Http.RequestHeader, CompletionStage<Result>> next,
            Http.RequestHeader requestHeader) {

        // Skip authentication for excluded paths
        if (excludedPaths.contains(requestHeader.path())) {
            return next.apply(requestHeader);
        }

        try {
            // Build HttpRequestInfo from Play request
            HttpRequestInfo requestInfo = buildRequestInfo(requestHeader);

            // Verify the request
            AuthenticationContext authContext = authClient.verifyRequest(requestInfo);

            // Attach authentication context to request attributes
            Http.RequestHeader enrichedRequest = requestHeader.addAttr(
                    Auth0Attrs.AUTHENTICATION_CONTEXT, authContext);

            return next.apply(enrichedRequest);

        } catch (BaseAuthException e) {
            System.out.println("Auth0 authentication error: code=" + e.getErrorCode()
                    + ", description=" + e.getErrorDescription()
                    + ", status=" + e.getStatusCode());
            e.printStackTrace();
            return CompletableFuture.completedFuture(buildErrorResult(e));
        } catch (Exception e) {
            System.out.println("Unexpected error during Auth0 authentication: " + e.getMessage());
            e.printStackTrace();
            return CompletableFuture.completedFuture(buildErrorResult(e));
        }
    }

    private HttpRequestInfo buildRequestInfo(Http.RequestHeader request) throws com.auth0.exception.InvalidRequestException {
        Map<String, String> headers = new HashMap<>();
        request.getHeaders().toMap().forEach((key, values) -> {
            if (!values.isEmpty()) {
                headers.put(key.toLowerCase(), values.get(0));
            }
        });

        String fullUrl = request.uri();
        String method = request.method();

        return new HttpRequestInfo(method, fullUrl, headers);
    }

    private Result buildErrorResult(BaseAuthException e) {
        ObjectNode errorBody = objectMapper.createObjectNode();
        errorBody.put("error", e.getErrorCode());
        errorBody.put("error_description", e.getErrorDescription());

        // Build response with appropriate status and headers
        Result result;
        int status = e.getStatusCode();
        switch (status) {
            case 401:
                result = Results.unauthorized(errorBody);
                break;
            case 403:
                result = Results.forbidden(errorBody);
                break;
            default:
                result = Results.badRequest(errorBody);
                break;
        }

        // Add WWW-Authenticate and other error headers
        Map<String, String> errorHeaders = e.getHeaders();
        if (errorHeaders != null) {
            for (Map.Entry<String, String> header : errorHeaders.entrySet()) {
                result = result.withHeader(header.getKey(), header.getValue());
            }
        }

        return result.as("application/json");
    }

    private Result buildErrorResult(Exception e) {
        ObjectNode errorBody = objectMapper.createObjectNode();
        errorBody.put("error", "server_error");
        errorBody.put("error_description", e.getMessage());
        return Results.internalServerError(errorBody).as("application/json");
    }
}
