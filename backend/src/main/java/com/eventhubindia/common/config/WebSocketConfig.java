package com.eventhubindia.common.config;

import com.eventhubindia.chat.websocket.JwtHandshakeInterceptor;
import com.eventhubindia.chat.websocket.StompPrincipalHandshakeHandler;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

/**
 * Enables STOMP-over-WebSocket chat.
 *
 * Endpoint: ws://localhost:8081/ws/chat?token=<accessToken>
 * Client sends messages to:    /app/chat/{threadId}/send
 * Client subscribes to:        /topic/chat/{threadId}
 *
 * (REST endpoints in ChatController work independently of this and don't
 * require a WebSocket connection at all - this is purely the real-time layer.)
 */
@Configuration
@EnableWebSocketMessageBroker
@RequiredArgsConstructor
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    private final JwtHandshakeInterceptor jwtHandshakeInterceptor;
    private final StompPrincipalHandshakeHandler stompPrincipalHandshakeHandler;

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        registry.addEndpoint("/ws/chat")
                .setAllowedOriginPatterns("*") // tightened via CORS config for real REST calls; WS origin check kept permissive for dev
                .addInterceptors(jwtHandshakeInterceptor)
                .setHandshakeHandler(stompPrincipalHandshakeHandler);
    }

    @Override
    public void configureMessageBroker(MessageBrokerRegistry registry) {
        registry.enableSimpleBroker("/topic");
        registry.setApplicationDestinationPrefixes("/app");
    }
}
