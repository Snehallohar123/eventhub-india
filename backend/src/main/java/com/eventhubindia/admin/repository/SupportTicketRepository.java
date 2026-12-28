package com.eventhubindia.admin.repository;

import com.eventhubindia.admin.entity.SupportTicket;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface SupportTicketRepository extends JpaRepository<SupportTicket, UUID> {

    Page<SupportTicket> findByStatus(SupportTicket.TicketStatus status, Pageable pageable);

    Page<SupportTicket> findByRaisedById(UUID userId, Pageable pageable);
}
