package com.eventhubindia.chat.repository;

import com.eventhubindia.chat.entity.ChatThread;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ChatThreadRepository extends JpaRepository<ChatThread, UUID> {

    Optional<ChatThread> findByCustomerIdAndVendorId(UUID customerId, UUID vendorId);

    List<ChatThread> findByCustomerId(UUID customerId);

    List<ChatThread> findByVendorId(UUID vendorId);
}
