package com.eventhubindia.chat.controller;

import com.eventhubindia.chat.dto.ChatDtos;
import com.eventhubindia.chat.service.ChatService;
import com.eventhubindia.common.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

/**
 * REST endpoints for chat - works standalone (no WebSocket needed) so the
 * frontend can list threads/messages and send messages via plain HTTP.
 * The WebSocket/STOMP endpoint (see WebSocketConfig + ChatWebSocketController)
 * is an additive real-time layer on top of the same data: messages sent via
 * either path land in the same chat_messages table.
 */
@RestController
@RequestMapping("/api/v1/chat")
@RequiredArgsConstructor
@Tag(name = "Chat", description = "Customer <-> vendor messaging")
public class ChatController {

    private final ChatService chatService;

    @PostMapping("/threads")
    @Operation(summary = "Start (or get existing) chat thread with a vendor")
    public ResponseEntity<ApiResponse<ChatDtos.ThreadResponse>> startThread(
            Authentication authentication,
            @Valid @RequestBody ChatDtos.StartThreadRequest request
    ) {
        var thread = chatService.startOrGetThread(currentUserId(authentication), request.getVendorId());
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(thread));
    }

    @GetMapping("/threads")
    @Operation(summary = "List the current user's chat threads (as customer or as vendor owner)")
    public ResponseEntity<ApiResponse<List<ChatDtos.ThreadResponse>>> getThreads(Authentication authentication) {
        return ResponseEntity.ok(ApiResponse.success(chatService.getMyThreads(currentUserId(authentication))));
    }

    @GetMapping("/threads/{id}/messages")
    @Operation(summary = "Get all messages in a thread")
    public ResponseEntity<ApiResponse<List<ChatDtos.MessageResponse>>> getMessages(
            Authentication authentication,
            @PathVariable UUID id
    ) {
        return ResponseEntity.ok(ApiResponse.success(chatService.getMessages(currentUserId(authentication), id)));
    }

    @PostMapping("/threads/{id}/messages")
    @Operation(summary = "Send a message in a thread (REST fallback - see also the WebSocket endpoint for real-time)")
    public ResponseEntity<ApiResponse<ChatDtos.MessageResponse>> sendMessage(
            Authentication authentication,
            @PathVariable UUID id,
            @Valid @RequestBody ChatDtos.SendMessageRequest request
    ) {
        var message = chatService.sendMessage(currentUserId(authentication), id, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(message));
    }

    private UUID currentUserId(Authentication authentication) {
        return UUID.fromString(authentication.getName());
    }
}
