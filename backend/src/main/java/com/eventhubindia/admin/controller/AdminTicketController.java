package com.eventhubindia.admin.controller;

import com.eventhubindia.admin.dto.AdminDtos;
import com.eventhubindia.admin.service.SupportTicketService;
import com.eventhubindia.common.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
public class AdminTicketController {

    private final SupportTicketService supportTicketService;

    // ---------- Any authenticated user: raise + view own tickets ----------

    @PostMapping("/api/v1/support/tickets")
    @Operation(summary = "Raise a support ticket")
    @io.swagger.v3.oas.annotations.tags.Tag(name = "Support", description = "Raise and track support tickets")
    public ResponseEntity<ApiResponse<AdminDtos.TicketDto>> create(
            Authentication authentication,
            @Valid @RequestBody AdminDtos.CreateTicketRequest request
    ) {
        var ticket = supportTicketService.create(currentUserId(authentication), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(ticket));
    }

    @GetMapping("/api/v1/support/tickets/mine")
    @Operation(summary = "List the current user's own support tickets")
    @io.swagger.v3.oas.annotations.tags.Tag(name = "Support", description = "Raise and track support tickets")
    public ResponseEntity<ApiResponse<Page<AdminDtos.TicketDto>>> getMine(
            Authentication authentication,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        var tickets = supportTicketService.getMyTickets(currentUserId(authentication), PageRequest.of(page, size));
        return ResponseEntity.ok(ApiResponse.success(tickets));
    }

    @PostMapping("/api/v1/support/tickets/{id}/messages")
    @Operation(summary = "Add a message to a support ticket")
    @io.swagger.v3.oas.annotations.tags.Tag(name = "Support", description = "Raise and track support tickets")
    public ResponseEntity<ApiResponse<AdminDtos.TicketMessageDto>> addMessage(
            Authentication authentication,
            @PathVariable UUID id,
            @Valid @RequestBody AdminDtos.TicketMessageRequest request
    ) {
        var message = supportTicketService.addMessage(id, currentUserId(authentication), request.getMessage());
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(message));
    }

    @GetMapping("/api/v1/support/tickets/{id}/messages")
    @Operation(summary = "Get all messages on a support ticket")
    @io.swagger.v3.oas.annotations.tags.Tag(name = "Support", description = "Raise and track support tickets")
    public ResponseEntity<ApiResponse<List<AdminDtos.TicketMessageDto>>> getMessages(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success(supportTicketService.getMessages(id)));
    }

    // ---------- Admin: view all + manage status ----------

    @GetMapping("/api/v1/admin/tickets")
    @Operation(summary = "List all support tickets (admin)")
    @io.swagger.v3.oas.annotations.tags.Tag(name = "Admin - Tickets", description = "Support ticket administration")
    public ResponseEntity<ApiResponse<Page<AdminDtos.TicketDto>>> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return ResponseEntity.ok(ApiResponse.success(supportTicketService.getAllTickets(PageRequest.of(page, size))));
    }

    @PatchMapping("/api/v1/admin/tickets/{id}")
    @Operation(summary = "Update a support ticket's status (admin)")
    @io.swagger.v3.oas.annotations.tags.Tag(name = "Admin - Tickets", description = "Support ticket administration")
    public ResponseEntity<ApiResponse<AdminDtos.TicketDto>> updateStatus(
            @PathVariable UUID id,
            @Valid @RequestBody AdminDtos.TicketStatusUpdateRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.success(supportTicketService.updateStatus(id, request.getStatus())));
    }

    private UUID currentUserId(Authentication authentication) {
        return UUID.fromString(authentication.getName());
    }
}
