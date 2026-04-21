package com.smartcampus.filters;

import javax.ws.rs.container.ContainerRequestContext;
import javax.ws.rs.container.ContainerRequestFilter;
import javax.ws.rs.container.ContainerResponseContext;
import javax.ws.rs.container.ContainerResponseFilter;
import javax.ws.rs.ext.Provider;
import java.io.IOException;
import java.util.logging.Logger;

/**
 * API observability filter.
 * Logs every incoming request (method + URI) and every outgoing response (status code).
 *
 * Implements BOTH ContainerRequestFilter and ContainerResponseFilter in one class
 * to keep cross-cutting concerns in a single place rather than scattered across resource methods.
 */
@Provider
public class LoggingFilter implements ContainerRequestFilter, ContainerResponseFilter {

    private static final Logger LOGGER = Logger.getLogger(LoggingFilter.class.getName());

    /**
     * Called BEFORE the request reaches the resource method.
     * Logs: HTTP method and the full request URI.
     */
    @Override
    public void filter(ContainerRequestContext requestContext) throws IOException {
        LOGGER.info("[REQUEST]  " +
                requestContext.getMethod() + " " +
                requestContext.getUriInfo().getRequestUri());
    }

    /**
     * Called AFTER the resource method has produced a response.
     * Logs: the HTTP status code being returned to the client.
     */
    @Override
    public void filter(ContainerRequestContext requestContext,
                       ContainerResponseContext responseContext) throws IOException {
        LOGGER.info("[RESPONSE] " +
                requestContext.getMethod() + " " +
                requestContext.getUriInfo().getRequestUri() +
                " -> Status: " + responseContext.getStatus());
    }
}
