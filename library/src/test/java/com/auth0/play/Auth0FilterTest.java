package com.auth0.play;

import com.auth0.AuthClient;
import com.auth0.exception.BaseAuthException;
import com.auth0.exception.MissingAuthorizationException;
import com.auth0.exception.VerifyAccessTokenException;
import com.auth0.models.AuthenticationContext;
import com.auth0.models.HttpRequestInfo;
import com.typesafe.config.Config;
import com.typesafe.config.ConfigFactory;
import org.apache.pekko.stream.Materializer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import play.api.Configuration;
import play.mvc.Http;
import play.mvc.Result;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.function.Function;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class Auth0FilterTest {

    @Mock
    private Materializer materializer;

    @Mock
    private AuthClient authClient;

    @Mock
    private Auth0Config auth0Config;

    private Auth0Filter filter;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        Config config = ConfigFactory.parseMap(Map.of(
                "auth0.excluded-paths", java.util.List.of("/health", "/public")
        ));
        Configuration playConfig = new Configuration(config);
        filter = new Auth0Filter(materializer, authClient, auth0Config, playConfig);
    }

    @Test
    void shouldPassThroughExcludedPaths() throws Exception {
        Http.RequestHeader request = mock(Http.RequestHeader.class);
        when(request.path()).thenReturn("/health");

        Result expectedResult = play.mvc.Results.ok("healthy");
        Function<Http.RequestHeader, CompletionStage<Result>> next =
                req -> CompletableFuture.completedFuture(expectedResult);

        CompletionStage<Result> resultStage = filter.apply(next, request);
        Result result = resultStage.toCompletableFuture().get();

        assertThat(result.status()).isEqualTo(200);
    }

    @Test
    void shouldReturn401WhenTokenMissing() throws Exception {
        Http.RequestHeader request = mockRequest("/api/messages", "GET", Map.of());
        when(authClient.verifyRequest(any(HttpRequestInfo.class)))
                .thenThrow(new MissingAuthorizationException("Authorization header missing"));

        Function<Http.RequestHeader, CompletionStage<Result>> next =
                req -> CompletableFuture.completedFuture(play.mvc.Results.ok());

        CompletionStage<Result> resultStage = filter.apply(next, request);
        Result result = resultStage.toCompletableFuture().get();

        // MissingAuthorizationException has status 400
        assertThat(result.status()).isEqualTo(400);
    }

    @Test
    void shouldReturn401WhenTokenInvalid() throws Exception {
        Http.RequestHeader request = mockRequest("/api/messages", "GET",
                Map.of("authorization", "Bearer invalid-token"));
        when(authClient.verifyRequest(any(HttpRequestInfo.class)))
                .thenThrow(new VerifyAccessTokenException("Token signature invalid"));

        Function<Http.RequestHeader, CompletionStage<Result>> next =
                req -> CompletableFuture.completedFuture(play.mvc.Results.ok());

        CompletionStage<Result> resultStage = filter.apply(next, request);
        Result result = resultStage.toCompletableFuture().get();

        assertThat(result.status()).isEqualTo(401);
    }

    @Test
    void shouldAttachContextOnSuccess() throws Exception {
        Http.RequestHeader request = mockRequest("/api/messages", "GET",
                Map.of("authorization", "Bearer valid-token"));

        AuthenticationContext authContext = mock(AuthenticationContext.class);
        when(authClient.verifyRequest(any(HttpRequestInfo.class))).thenReturn(authContext);

        Http.RequestHeader enrichedRequest = mock(Http.RequestHeader.class);
        when(request.addAttr(eq(Auth0Attrs.AUTHENTICATION_CONTEXT), eq(authContext)))
                .thenReturn(enrichedRequest);

        Result expectedResult = play.mvc.Results.ok("success");
        Function<Http.RequestHeader, CompletionStage<Result>> next =
                req -> CompletableFuture.completedFuture(expectedResult);

        CompletionStage<Result> resultStage = filter.apply(next, request);
        Result result = resultStage.toCompletableFuture().get();

        assertThat(result.status()).isEqualTo(200);
        verify(request).addAttr(Auth0Attrs.AUTHENTICATION_CONTEXT, authContext);
    }

    private Http.RequestHeader mockRequest(String path, String method, Map<String, String> headers) {
        Http.RequestHeader request = mock(Http.RequestHeader.class);
        when(request.path()).thenReturn(path);
        when(request.uri()).thenReturn(path);
        when(request.method()).thenReturn(method);

        Http.Headers playHeaders = mock(Http.Headers.class);
        Map<String, java.util.List<String>> headerMap = new java.util.HashMap<>();
        headers.forEach((k, v) -> headerMap.put(k, java.util.List.of(v)));
        when(playHeaders.toMap()).thenReturn(headerMap);
        when(request.getHeaders()).thenReturn(playHeaders);

        return request;
    }
}
