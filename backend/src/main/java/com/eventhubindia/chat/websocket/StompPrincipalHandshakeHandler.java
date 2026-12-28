package com.eventhubindia.chat.websocket;

import org.springframework.http.server.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.server.support.DefaultHandshakeHandler;

import java.security.Principal;
import java.util.Map;

/**
 * Converts the userId stashed by JwtHandshakeInterceptor into a proper
 * java.security.Principal, so @MessageMapping methods can use
 * Principal.getName() to know who sent each STOMP message - mirroring how
 * REST controllers use Authentication.getName() for the same purpose.
 */
@Component
public class StompPrincipalHandshakeHandler extends DefaultHandshakeHandler {

    @Override
    protected Principal determineUser(ServerHttpRequest request, WebSocketHandler wsHandler, Map<String, Object> attributes) {
        Object userId = attributes.get("userId");
        String name = userId != null ? userId.toString() : "anonymous-" + System.nanoTime();
        return () -> name;
    }
}
