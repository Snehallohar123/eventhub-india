package com.eventhubindia.common.security;

import com.eventhubindia.common.response.ApiResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Duration;
import java.util.List;

/**
 * Fixed-window rate limiting for the handful of endpoints that are cheap to
 * abuse and expensive to recover from: login (credential stuffing), OTP
 * request (SMS cost + spam), OTP verify (brute-forcing a 6-digit code),
 * register, refresh, and the Razorpay webhook.
 *
 * Uses Redis (already a dependency + already configured — see SRS section 2,
 * which names "rate-limiting counters" as one of Redis's planned uses) so
 * counters are shared correctly if this app ever runs as more than one
 * instance, unlike an in-memory counter.
 *
 * This is app-level, defense-in-depth throttling. It does not replace the
 * Nginx-level rate limiting called out in the Phase 1 architecture diagram
 * (SRS 5.1) — that's still worth configuring in Phase 5 for cheaper,
 * earlier rejection of abusive traffic (it never even reaches the JVM).
 * The two are complementary, not redundant.
 *
 * Runs as a plain servlet filter (registered before JwtAuthFilter in
 * SecurityConfig) rather than inside AuthController, so it protects the
 * endpoint even before request body parsing / controller logic runs.
 */
@Component
@RequiredArgsConstructor
public class RateLimitFilter extends OncePerRequestFilter {

    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;
    private final AntPathMatcher pathMatcher = new AntPathMatcher();

    @Value("${app.rate-limit.enabled:true}")
    private boolean enabled;

    @Value("${app.rate-limit.login.max-requests:5}")
    private int loginMax;
    @Value("${app.rate-limit.login.window-seconds:60}")
    private int loginWindow;

    @Value("${app.rate-limit.register.max-requests:5}")
    private int registerMax;
    @Value("${app.rate-limit.register.window-seconds:600}")
    private int registerWindow;

    @Value("${app.rate-limit.otp-request.max-requests:3}")
    private int otpRequestMax;
    @Value("${app.rate-limit.otp-request.window-seconds:300}")
    private int otpRequestWindow;

    @Value("${app.rate-limit.otp-verify.max-requests:5}")
    private int otpVerifyMax;
    @Value("${app.rate-limit.otp-verify.window-seconds:300}")
    private int otpVerifyWindow;

    @Value("${app.rate-limit.refresh.max-requests:10}")
    private int refreshMax;
    @Value("${app.rate-limit.refresh.window-seconds:60}")
    private int refreshWindow;

    @Value("${app.rate-limit.webhook.max-requests:60}")
    private int webhookMax;
    @Value("${app.rate-limit.webhook.window-seconds:60}")
    private int webhookWindow;

    private List<RateLimitRule> rules() {
        return List.of(
                new RateLimitRule("/api/v1/auth/login", "POST", loginMax, loginWindow),
                new RateLimitRule("/api/v1/auth/register", "POST", registerMax, registerWindow),
                new RateLimitRule("/api/v1/auth/otp/request", "POST", otpRequestMax, otpRequestWindow),
                new RateLimitRule("/api/v1/auth/otp/verify", "POST", otpVerifyMax, otpVerifyWindow),
                new RateLimitRule("/api/v1/auth/refresh", "POST", refreshMax, refreshWindow),
                new RateLimitRule("/api/v1/payments/webhook", "POST", webhookMax, webhookWindow)
        );
    }

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain
    ) throws ServletException, IOException {

        if (!enabled) {
            filterChain.doFilter(request, response);
            return;
        }

        RateLimitRule matchedRule = rules().stream()
                .filter(r -> r.httpMethod().equalsIgnoreCase(request.getMethod())
                        && pathMatcher.match(r.pathPattern(), request.getRequestURI()))
                .findFirst()
                .orElse(null);

        if (matchedRule == null) {
            filterChain.doFilter(request, response);
            return;
        }

        String clientId = clientIdentifier(request);
        String redisKey = "ratelimit:%s:%s:%s".formatted(matchedRule.httpMethod(), matchedRule.pathPattern(), clientId);

        Long count = redisTemplate.opsForValue().increment(redisKey);
        if (count != null && count == 1L) {
            redisTemplate.expire(redisKey, Duration.ofSeconds(matchedRule.windowSeconds()));
        }

        if (count != null && count > matchedRule.maxRequests()) {
            Long ttl = redisTemplate.getExpire(redisKey);
            respondTooManyRequests(response, ttl != null ? ttl : matchedRule.windowSeconds());
            return;
        }

        filterChain.doFilter(request, response);
    }

    /**
     * IP-based identifier. Trusts X-Forwarded-For's first entry because the
     * architecture puts this app behind an Nginx reverse proxy (SRS 5.1) —
     * if this app is ever exposed directly to the internet without that
     * proxy in front of it, X-Forwarded-For becomes spoofable and this
     * should switch to request.getRemoteAddr() only, or be paired with
     * Spring's server.forward-headers-strategy=native trust configuration.
     */
    private String clientIdentifier(HttpServletRequest request) {
        String forwardedFor = request.getHeader("X-Forwarded-For");
        if (forwardedFor != null && !forwardedFor.isBlank()) {
            return forwardedFor.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }

    private void respondTooManyRequests(HttpServletResponse response, long retryAfterSeconds) throws IOException {
        response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setHeader("Retry-After", String.valueOf(retryAfterSeconds));

        ApiResponse<Void> body = ApiResponse.error(
                "Too many requests. Please try again in " + retryAfterSeconds + " seconds."
        );
        response.getWriter().write(objectMapper.writeValueAsString(body));
    }
}
