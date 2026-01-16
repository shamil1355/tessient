package com.example.cardapi.config;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * Filter to log the execution time of every HTTP request.
 */
@Component
public class RequestTimingFilter implements Filter {

    private static final Logger logger = LoggerFactory.getLogger(RequestTimingFilter.class);

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        long startTime = System.currentTimeMillis();

        try {
            // Proceed with the request
            chain.doFilter(request, response);
        } finally {
            // Calculate duration after request is processed
            long duration = System.currentTimeMillis() - startTime;

            if (request instanceof HttpServletRequest) {
                HttpServletRequest httpRequest = (HttpServletRequest) request;
                logger.info("API Call: {} {} took {} ms",
                        httpRequest.getMethod(),
                        httpRequest.getRequestURI(),
                        duration);
            }
        }
    }
}