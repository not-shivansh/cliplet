package com.cliplet.security;

import com.cliplet.dto.ApiResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class RateLimitingFilter implements Filter {

    private static final Logger logger = LoggerFactory.getLogger(RateLimitingFilter.class);

    private final RateLimiter generateLimiter = new RateLimiter(30, 60000); // 30 req/min
    private final RateLimiter retrieveLimiter = new RateLimiter(120, 60000); // 120 req/min
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        
        if (!(request instanceof HttpServletRequest httpRequest) || !(response instanceof HttpServletResponse httpResponse)) {
            chain.doFilter(request, response);
            return;
        }

        String path = httpRequest.getRequestURI();
        String method = httpRequest.getMethod();
        String ip = getClientIp(httpRequest);

        if ("POST".equalsIgnoreCase(method)) {
            if ("/api/v1/clipboards".equals(path)) {
                if (!generateLimiter.tryAcquire(ip)) {
                    logger.warn("Rate limit exceeded for generate endpoint by IP: {}", ip);
                    sendErrorResponse(httpResponse, "Rate limit exceeded (30 requests/min). Please try again later.");
                    return;
                }
            } else if ("/api/v1/clipboards/retrieve".equals(path)) {
                if (!retrieveLimiter.tryAcquire(ip)) {
                    logger.warn("Rate limit exceeded for retrieve endpoint by IP: {}", ip);
                    sendErrorResponse(httpResponse, "Rate limit exceeded (120 requests/min). Please try again later.");
                    return;
                }
            }
        }

        chain.doFilter(request, response);
    }

    private String getClientIp(HttpServletRequest request) {
        String xfHeader = request.getHeader("X-Forwarded-For");
        if (xfHeader != null && !xfHeader.isEmpty()) {
            return xfHeader.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }

    private void sendErrorResponse(HttpServletResponse response, String message) throws IOException {
        response.setStatus(429); // Too Many Requests
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        ApiResponse<Void> apiResponse = new ApiResponse<>(false, message);
        String json = objectMapper.writeValueAsString(apiResponse);

        response.getWriter().write(json);
    }
}
