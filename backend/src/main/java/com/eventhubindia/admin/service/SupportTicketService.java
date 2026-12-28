package com.eventhubindia.admin.service;

import com.eventhubindia.admin.dto.AdminDtos;
import com.eventhubindia.admin.entity.SupportTicket;
import com.eventhubindia.admin.entity.TicketMessage;
import com.eventhubindia.admin.repository.SupportTicketRepository;
import com.eventhubindia.admin.repository.TicketMessageRepository;
import com.eventhubindia.common.exception.BusinessRuleException;
import com.eventhubindia.common.exception.ResourceNotFoundException;
import com.eventhubindia.user.entity.User;
import com.eventhubindia.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SupportTicketService {

    private final SupportTicketRepository ticketRepository;
    private final TicketMessageRepository ticketMessageRepository;
    private final UserRepository userRepository;

    @Transactional
    public AdminDtos.TicketDto create(UUID userId, AdminDtos.CreateTicketRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        SupportTicket ticket = SupportTicket.builder()
                .raisedBy(user)
                .subject(request.getSubject())
                .description(request.getDescription())
                .status(SupportTicket.TicketStatus.OPEN)
                .build();
        ticket = ticketRepository.save(ticket);
        return toDto(ticket);
    }

    @Transactional(readOnly = true)
    public Page<AdminDtos.TicketDto> getAllTickets(Pageable pageable) {
        return ticketRepository.findAll(pageable).map(this::toDto);
    }

    @Transactional(readOnly = true)
    public Page<AdminDtos.TicketDto> getMyTickets(UUID userId, Pageable pageable) {
        return ticketRepository.findByRaisedById(userId, pageable).map(this::toDto);
    }

    @Transactional
    public AdminDtos.TicketDto updateStatus(UUID ticketId, String statusStr) {
        SupportTicket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket not found"));

        SupportTicket.TicketStatus status;
        try {
            status = SupportTicket.TicketStatus.valueOf(statusStr.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new BusinessRuleException("Invalid status: " + statusStr
                    + ". Must be one of OPEN, IN_PROGRESS, RESOLVED, CLOSED");
        }

        ticket.setStatus(status);
        ticket = ticketRepository.save(ticket);
        return toDto(ticket);
    }

    @Transactional
    public AdminDtos.TicketMessageDto addMessage(UUID ticketId, UUID senderId, String messageText) {
        SupportTicket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket not found"));
        User sender = userRepository.findById(senderId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        TicketMessage message = TicketMessage.builder()
                .ticket(ticket)
                .sender(sender)
                .message(messageText)
                .build();
        message = ticketMessageRepository.save(message);

        return AdminDtos.TicketMessageDto.builder()
                .id(message.getId())
                .senderName(sender.getFullName())
                .message(message.getMessage())
                .sentAt(message.getCreatedAt())
                .build();
    }

    @Transactional(readOnly = true)
    public List<AdminDtos.TicketMessageDto> getMessages(UUID ticketId) {
        return ticketMessageRepository.findByTicketIdOrderByCreatedAtAsc(ticketId).stream()
                .map(m -> AdminDtos.TicketMessageDto.builder()
                        .id(m.getId())
                        .senderName(m.getSender().getFullName())
                        .message(m.getMessage())
                        .sentAt(m.getCreatedAt())
                        .build())
                .toList();
    }

    private AdminDtos.TicketDto toDto(SupportTicket ticket) {
        return AdminDtos.TicketDto.builder()
                .id(ticket.getId())
                .subject(ticket.getSubject())
                .description(ticket.getDescription())
                .status(ticket.getStatus().name())
                .raisedByName(ticket.getRaisedBy().getFullName())
                .assignedAdminName(ticket.getAssignedAdmin() != null ? ticket.getAssignedAdmin().getFullName() : null)
                .build();
    }
}
