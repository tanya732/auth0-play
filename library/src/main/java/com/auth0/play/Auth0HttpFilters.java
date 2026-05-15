package com.auth0.play;

import play.http.DefaultHttpFilters;

import javax.inject.Inject;
import javax.inject.Singleton;

/**
 * Default HTTP filter chain that includes the Auth0 authentication filter.
 *
 * <p>Register in {@code application.conf}:
 * <pre>
 * play.http.filters = "com.auth0.play.Auth0HttpFilters"
 * </pre>
 *
 * <p>Or compose with other filters by extending {@link DefaultHttpFilters}
 * in your own filters class.
 */
@Singleton
public class Auth0HttpFilters extends DefaultHttpFilters {

    @Inject
    public Auth0HttpFilters(Auth0Filter auth0Filter) {
        super(auth0Filter);
    }
}
