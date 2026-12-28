package com.eventhubindia.planner.service;

import com.eventhubindia.common.exception.ResourceNotFoundException;
import com.eventhubindia.planner.dto.GuestDtos;
import com.eventhubindia.planner.entity.EventPlan;
import com.eventhubindia.planner.entity.Guest;
import com.eventhubindia.planner.repository.GuestRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class GuestService {

    private final GuestRepository guestRepository;
    private final PlannerService plannerService;

    @Transactional
    public GuestDtos.Response add(UUID customerUserId, UUID planId, GuestDtos.CreateRequest request) {
        EventPlan plan = plannerService.loadOwnedPlanEntity(customerUserId, planId);

        Guest guest = Guest.builder()
                .plan(plan)
                .name(request.getName())
                .phone(request.getPhone())
                .side(request.getSide())
                .plusOnes(request.getPlusOnes() != null ? request.getPlusOnes() : 0)
                .build();

        return toDto(guestRepository.save(guest));
    }

    @Transactional(readOnly = true)
    public List<GuestDtos.Response> list(UUID customerUserId, UUID planId) {
        plannerService.loadOwnedPlanEntity(customerUserId, planId);
        return guestRepository.findByPlanId(planId).stream().map(this::toDto).toList();
    }

    @Transactional
    public GuestDtos.Response update(UUID customerUserId, UUID planId, UUID guestId, GuestDtos.UpdateRequest request) {
        plannerService.loadOwnedPlanEntity(customerUserId, planId);
        Guest guest = loadGuestInPlan(planId, guestId);

        if (request.getName() != null) guest.setName(request.getName());
        if (request.getPhone() != null) guest.setPhone(request.getPhone());
        if (request.getSide() != null) guest.setSide(request.getSide());
        if (request.getRsvpStatus() != null) guest.setRsvpStatus(request.getRsvpStatus());
        if (request.getPlusOnes() != null) guest.setPlusOnes(request.getPlusOnes());

        return toDto(guestRepository.save(guest));
    }

    @Transactional
    public void delete(UUID customerUserId, UUID planId, UUID guestId) {
        plannerService.loadOwnedPlanEntity(customerUserId, planId);
        Guest guest = loadGuestInPlan(planId, guestId);
        guest.markDeleted();
        guestRepository.save(guest);
    }

    /** Powers the "Guest Calculator" AI feature. */
    @Transactional(readOnly = true)
    public GuestDtos.SummaryResponse summary(UUID customerUserId, UUID planId) {
        plannerService.loadOwnedPlanEntity(customerUserId, planId);
        List<Guest> guests = guestRepository.findByPlanId(planId);

        int totalInvited = guests.size();
        int confirmedHeadcount = guests.stream()
                .filter(g -> g.getRsvpStatus() == Guest.RsvpStatus.CONFIRMED)
                .mapToInt(g -> 1 + safePlusOnes(g))
                .sum();
        int declinedHeadcount = (int) guests.stream()
                .filter(g -> g.getRsvpStatus() == Guest.RsvpStatus.DECLINED)
                .count();
        int pendingCount = (int) guests.stream()
                .filter(g -> g.getRsvpStatus() == Guest.RsvpStatus.PENDING)
                .count();
        int pendingHeadPotential = guests.stream()
                .filter(g -> g.getRsvpStatus() == Guest.RsvpStatus.PENDING)
                .mapToInt(g -> 1 + safePlusOnes(g))
                .sum();

        // 70% turnout assumption for still-pending invites, rounded up so
        // catering/venue-capacity planning stays on the safe side.
        int projected = confirmedHeadcount + (int) Math.ceil(pendingHeadPotential * 0.7);

        return GuestDtos.SummaryResponse.builder()
                .totalGuestsInvited(totalInvited)
                .confirmedHeadcount(confirmedHeadcount)
                .declinedHeadcount(declinedHeadcount)
                .pendingHeadcount(pendingCount)
                .projectedFinalHeadcount(projected)
                .build();
    }

    private int safePlusOnes(Guest g) {
        return g.getPlusOnes() != null ? g.getPlusOnes() : 0;
    }

    private Guest loadGuestInPlan(UUID planId, UUID guestId) {
        Guest guest = guestRepository.findById(guestId)
                .orElseThrow(() -> new ResourceNotFoundException("Guest not found"));
        if (!guest.getPlan().getId().equals(planId)) {
            throw new ResourceNotFoundException("Guest not found on this plan");
        }
        return guest;
    }

    private GuestDtos.Response toDto(Guest guest) {
        return GuestDtos.Response.builder()
                .id(guest.getId())
                .name(guest.getName())
                .phone(guest.getPhone())
                .side(guest.getSide())
                .rsvpStatus(guest.getRsvpStatus())
                .plusOnes(guest.getPlusOnes())
                .build();
    }
}
