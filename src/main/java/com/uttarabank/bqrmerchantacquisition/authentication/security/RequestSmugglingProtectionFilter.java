package com.uttarabank.bqrmerchantacquisition.authentication.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;
import java.util.Enumeration;

/**
 * Defense-in-depth against HTTP request smuggling (CWE-444, RFC 9112 6.1): a request carrying both
 * Content-Length and Transfer-Encoding is inherently ambiguous about where its body ends, which is
 * exactly what smuggling attacks exploit when a front-end proxy and this backend disagree on which
 * header to trust.
 *
 * In practice, the embedded Tomcat connector already resolves this ambiguity itself, before any
 * servlet code runs at all: for the classic "both headers present" pattern it strips Content-Length
 * out of the request entirely at the connector layer (confirmed by direct testing - it never reaches
 * HttpServletRequest.getHeaders()) and closes the connection afterward, so there is no live connection
 * left for a smuggled second request to poison. That means this filter's check below cannot fire for
 * that specific pattern - it is intentionally kept anyway as a cheap backstop in case some other
 * malformed-header variant (duplicate Transfer-Encoding values, obscure whitespace/casing tricks,
 * chunked-encoding edge cases) is ever handled differently by a future Tomcat version or by whatever
 * sits in front of this app in production.
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class RequestSmugglingProtectionFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        if (hasHeader(request, "Content-Length") && hasHeader(request, "Transfer-Encoding")) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST,
                    "Request must not specify both Content-Length and Transfer-Encoding");
            return;
        }

        filterChain.doFilter(request, response);
    }

    private boolean hasHeader(HttpServletRequest request, String name) {
        Enumeration<String> values = request.getHeaders(name);
        return values != null && Collections.list(values).stream().anyMatch(v -> v != null && !v.isBlank());
    }
}
