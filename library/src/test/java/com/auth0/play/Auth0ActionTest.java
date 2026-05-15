package com.auth0.play;

import com.auth0.models.AuthenticationContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import play.mvc.Action;
import play.mvc.Http;
import play.mvc.Result;
import play.mvc.Results;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class Auth0ActionTest {

    private Auth0Action action;

    @Mock
    private Action<?> delegate;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        action = new Auth0Action();
        action.delegate = (Action) delegate;
    }

    @Test
    void shouldReturn401WhenNoAuthContext() throws Exception {
        Http.Request request = mock(Http.Request.class);
        play.libs.typedmap.TypedMap attrs = mock(play.libs.typedmap.TypedMap.class);
        when(request.attrs()).thenReturn(attrs);
        when(attrs.getOptional(Auth0Attrs.AUTHENTICATION_CONTEXT)).thenReturn(Optional.empty());

        Auth0Action.RequireScope config = mock(Auth0Action.RequireScope.class);
        when(config.value()).thenReturn(new String[]{"read:messages"});
        when(config.matchAll()).thenReturn(false);
        action.configuration = config;

        CompletionStage<Result> resultStage = action.call(request);
        Result result = resultStage.toCompletableFuture().get();

        assertThat(result.status()).isEqualTo(401);
    }

    @Test
    void shouldReturn403WhenScopeMissing() throws Exception {
        AuthenticationContext ctx = mock(AuthenticationContext.class);
        when(ctx.getClaims()).thenReturn(Map.of("scope", "read:other"));

        Http.Request request = mock(Http.Request.class);
        play.libs.typedmap.TypedMap attrs = mock(play.libs.typedmap.TypedMap.class);
        when(request.attrs()).thenReturn(attrs);
        when(attrs.getOptional(Auth0Attrs.AUTHENTICATION_CONTEXT)).thenReturn(Optional.of(ctx));

        Auth0Action.RequireScope config = mock(Auth0Action.RequireScope.class);
        when(config.value()).thenReturn(new String[]{"read:messages"});
        when(config.matchAll()).thenReturn(true);
        action.configuration = config;

        CompletionStage<Result> resultStage = action.call(request);
        Result result = resultStage.toCompletableFuture().get();

        assertThat(result.status()).isEqualTo(403);
    }

    @Test
    void shouldPassWhenScopePresent() throws Exception {
        AuthenticationContext ctx = mock(AuthenticationContext.class);
        when(ctx.getClaims()).thenReturn(Map.of("scope", "read:messages write:messages"));

        Http.Request request = mock(Http.Request.class);
        play.libs.typedmap.TypedMap attrs = mock(play.libs.typedmap.TypedMap.class);
        when(request.attrs()).thenReturn(attrs);
        when(attrs.getOptional(Auth0Attrs.AUTHENTICATION_CONTEXT)).thenReturn(Optional.of(ctx));

        Auth0Action.RequireScope config = mock(Auth0Action.RequireScope.class);
        when(config.value()).thenReturn(new String[]{"read:messages"});
        when(config.matchAll()).thenReturn(false);
        action.configuration = config;

        Result expectedResult = Results.ok("success");
        when(delegate.call(request)).thenReturn(CompletableFuture.completedFuture(expectedResult));

        CompletionStage<Result> resultStage = action.call(request);
        Result result = resultStage.toCompletableFuture().get();

        assertThat(result.status()).isEqualTo(200);
        verify(delegate).call(request);
    }

    @Test
    void shouldPassWhenMatchAllScopesPresent() throws Exception {
        AuthenticationContext ctx = mock(AuthenticationContext.class);
        when(ctx.getClaims()).thenReturn(Map.of("scope", "read:messages write:messages admin"));

        Http.Request request = mock(Http.Request.class);
        play.libs.typedmap.TypedMap attrs = mock(play.libs.typedmap.TypedMap.class);
        when(request.attrs()).thenReturn(attrs);
        when(attrs.getOptional(Auth0Attrs.AUTHENTICATION_CONTEXT)).thenReturn(Optional.of(ctx));

        Auth0Action.RequireScope config = mock(Auth0Action.RequireScope.class);
        when(config.value()).thenReturn(new String[]{"read:messages", "admin"});
        when(config.matchAll()).thenReturn(true);
        action.configuration = config;

        Result expectedResult = Results.ok("success");
        when(delegate.call(request)).thenReturn(CompletableFuture.completedFuture(expectedResult));

        CompletionStage<Result> resultStage = action.call(request);
        Result result = resultStage.toCompletableFuture().get();

        assertThat(result.status()).isEqualTo(200);
    }
}
