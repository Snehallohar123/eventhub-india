package com.eventhubindia.chat.service;

import com.eventhubindia.chat.dto.ChatDtos;
import com.eventhubindia.chat.entity.ChatMessage;
import com.eventhubindia.chat.entity.ChatThread;
import com.eventhubindia.chat.repository.ChatMessageRepository;
import com.eventhubindia.chat.repository.ChatThreadRepository;
import com.eventhubindia.common.exception.BusinessRuleException;
import com.eventhubindia.common.exception.ResourceNotFoundException;
import com.eventhubindia.user.entity.User;
import com.eventhubindia.user.repository.UserRepository;
import com.eventhubindia.vendor.entity.VendorProfile;
import com.eventhubindia.vendor.repository.VendorProfileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ChatService {

    private final ChatThreadRepository chatThreadRepository;
    private final ChatMessageRepository chatMessageRepository;
    private final UserRepository userRepository;
    private final VendorProfileRepository vendorProfileRepository;

    @Transactional
    public ChatDtos.ThreadResponse startOrGetThread(UUID customerUserId, UUID vendorId) {
        User customer = userRepository.findById(customerUserId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        VendorProfile vendor = vendorProfileRepository.findById(vendorId)
                .orElseThrow(() -> new ResourceNotFoundException("Vendor not found"));

        ChatThread thread = chatThreadRepository.findByCustomerIdAndVendorId(customerUserId, vendorId)
                .orElseGet(() -> chatThreadRepository.save(
                        ChatThread.builder().customer(customer).vendor(vendor).build()
                ));

        return toThreadDto(thread, null);
    }

    @Transactional(readOnly = true)
    public List<ChatDtos.ThreadResponse> getMyThreads(UUID userId) {
        // A user may appear as a customer in some threads and, separately, as the
        // vendor-side participant in others (if their account also has a vendor
        // profile) - so we check both and merge, since roles aren't mutually
        // exclusive on this platform.
        List<ChatThread> asCustomer = chatThreadRepository.findByCustomerId(userId);

        List<ChatThread> asVendor = vendorProfileRepository.findByUserId(userId)
                .map(vendor -> chatThreadRepository.findByVendorId(vendor.getId()))
                .orElse(List.of());

        return java.util.stream.Stream.concat(asCustomer.stream(), asVendor.stream())
                .distinct()
                .map(t -> toThreadDto(t, lastMessage(t.getId())))
                .toList();
    }

    @Transactional
    public ChatDtos.MessageResponse sendMessage(UUID senderUserId, UUID threadId, ChatDtos.SendMessageRequest request) {
        ChatThread thread = chatThreadRepository.findById(threadId)
                .orElseThrow(() -> new ResourceNotFoundException("Chat thread not found"));

        requireParticipant(thread, senderUserId);

        User sender = userRepository.findById(senderUserId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        ChatMessage message = ChatMessage.builder()
                .thread(thread)
                .sender(sender)
                .message(request.getMessage())
                .attachmentUrl(request.getAttachmentUrl())
                .build();
        message = chatMessageRepository.save(message);

        return toMessageDto(message);
    }

    @Transactional(readOnly = true)
    public List<ChatDtos.MessageResponse> getMessages(UUID userId, UUID threadId) {
        ChatThread thread = chatThreadRepository.findById(threadId)
                .orElseThrow(() -> new ResourceNotFoundException("Chat thread not found"));

        requireParticipant(thread, userId);

        return chatMessageRepository.findByThreadIdOrderByCreatedAtAsc(threadId).stream()
                .map(this::toMessageDto)
                .toList();
    }

    private void requireParticipant(ChatThread thread, UUID userId) {
        boolean isCustomer = thread.getCustomer().getId().equals(userId);
        boolean isVendorOwner = thread.getVendor().getUser().getId().equals(userId);
        if (!isCustomer && !isVendorOwner) {
            throw new BusinessRuleException("You are not a participant in this chat thread");
        }
    }

    private ChatMessage lastMessage(UUID threadId) {
        List<ChatMessage> messages = chatMessageRepository.findByThreadIdOrderByCreatedAtAsc(threadId);
        return messages.isEmpty() ? null : messages.get(messages.size() - 1);
    }

    private ChatDtos.ThreadResponse toThreadDto(ChatThread thread, ChatMessage last) {
        return ChatDtos.ThreadResponse.builder()
                .id(thread.getId())
                .customerId(thread.getCustomer().getId())
                .customerName(thread.getCustomer().getFullName())
                .vendorId(thread.getVendor().getId())
                .vendorBusinessName(thread.getVendor().getBusinessName())
                .lastMessage(last != null ? last.getMessage() : null)
                .lastMessageAt(last != null ? last.getCreatedAt() : null)
                .build();
    }

    private ChatDtos.MessageResponse toMessageDto(ChatMessage message) {
        return ChatDtos.MessageResponse.builder()
                .id(message.getId())
                .threadId(message.getThread().getId())
                .senderId(message.getSender().getId())
                .senderName(message.getSender().getFullName())
                .message(message.getMessage())
                .attachmentUrl(message.getAttachmentUrl())
                .sentAt(message.getCreatedAt())
                .build();
    }
}
