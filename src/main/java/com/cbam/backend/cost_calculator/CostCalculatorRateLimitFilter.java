package com.cbam.backend.cost_calculator;

import com.cbam.backend.common.ratelimit.IpRateLimiter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Limits public cost-calculator compare calls to reduce bot / abuse traffic.
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 20)
public class CostCalculatorRateLimitFilter extends OncePerRequestFilter {

    private final IpRateLimiter rateLimiter;
    private final long windowSeconds;

    public CostCalculatorRateLimitFilter(
            IpRateLimiter rateLimiter,
            @Value("${cbam.cost-calculator.rate-limit-window-seconds:60}") long windowSeconds
    ) {
        this.rateLimiter = rateLimiter;
        this.windowSeconds = windowSeconds;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();
        return !(HttpMethod.POST.matches(request.getMethod())
                && path != null
                && path.equals("/cost-calculator/compare"));
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {
        String clientIp = resolveClientIp(request);
        String key = "cost-calculator:compare:" + clientIp;

        if (!rateLimiter.tryAcquire(key, windowSeconds)) {
            long retryAfter = rateLimiter.retryAfterSeconds(key, windowSeconds);
            response.setStatus(429);
            response.setHeader("Retry-After", String.valueOf(retryAfter));
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            response.getWriter().write(
                    "{\"success\":false,\"message\":\"Too many requests. Please wait "
                            + retryAfter + " seconds before trying again.\"}"
            );
            return;
        }

        filterChain.doFilter(request, response);
    }

    static String resolveClientIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            return forwarded.split(",")[0].trim();
        }
        String realIp = request.getHeader("X-Real-IP");
        if (realIp != null && !realIp.isBlank()) {
            return realIp.trim();
        }
        return request.getRemoteAddr() != null ? request.getRemoteAddr() : "unknown";
    }
}
