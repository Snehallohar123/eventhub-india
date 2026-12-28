package com.eventhubindia.chat.websocket;

import com.eventhubindia.chat.dto.ChatDtos;
import com.eventhubindia.chat.service.ChatService;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import java.security.Principal;
import java.util.UUID;

/**
 * Real-time counterpart to ChatController's REST send-message endpoint.
 * Client sends a STOMP frame to /app/chat/{threadId}/send; this persists
 * the message via the same ChatService used by REST (so both paths share
 * identical validation/business rules), then broadcasts it to everyone
 * subscribed to /topic/chat/{threadId}.
 */
@Controller
@RequiredArgsConstructor
public class ChatWebSocketController {

    private final ChatService chatService;
    private final SimpMessagingTemplate messagingTemplate;

    @MessageMapping("/chat/{threadId}/send")
    public void sendMessage(@DestinationVariable UUID threadId, ChatDtos.SendMessageRequest payload, Principal principal) {
        UUID senderId = UUID.fromString(principal.getName());

        ChatDtos.MessageResponse saved = chatService.sendMessage(senderId, threadId, payload);

        messagingTemplate.convertAndSend("/topic/chat/" + threadId, saved);
    }
}
