package com.eventhubindia.common.security;

/**
 * One throttling rule: at most {@code maxRequests} calls to a given path
 * (matched with Spring's Ant-style patterns, e.g. "/api/v1/auth/login")
 * per {@code windowSeconds}, counted per client identifier (IP by default).
 */
public record RateLimitRule(String pathPattern, String httpMethod, int maxRequests, int windowSeconds) {
}
