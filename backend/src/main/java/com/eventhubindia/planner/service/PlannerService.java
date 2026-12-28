package com.eventhubindia.planner.service;

import com.eventhubindia.catalog.entity.City;
import com.eventhubindia.catalog.entity.EventCategory;
import com.eventhubindia.catalog.repository.CityRepository;
import com.eventhubindia.catalog.repository.EventCategoryRepository;
import com.eventhubindia.common.exception.BusinessRuleException;
import com.eventhubindia.common.exception.ResourceNotFoundException;
import com.eventhubindia.planner.dto.PlanDtos;
import com.eventhubindia.planner.entity.EventPlan;
import com.eventhubindia.planner.repository.EventPlanRepository;
import com.eventhubindia.user.entity.User;
import com.eventhubindia.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PlannerService {

    private final EventPlanRepository eventPlanRepository;
    private final UserRepository userRepository;
    private final EventCategoryRepository eventCategoryRepository;
    private final CityRepository cityRepository;

    @Transactional
    public PlanDtos.Response create(UUID customerUserId, PlanDtos.CreateRequest request) {
        User customer = userRepository.findById(customerUserId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        EventCategory category = eventCategoryRepository.findById(request.getEventCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Event category not found"));

        City city = null;
        if (request.getCityId() != null) {
            city = cityRepository.findById(request.getCityId())
                    .orElseThrow(() -> new ResourceNotFoundException("City not found"));
        }

        EventPlan plan = EventPlan.builder()
                .customer(customer)
                .eventCategory(category)
                .city(city)
                .title(request.getTitle())
                .eventDate(request.getEventDate())
                .budgetTotal(request.getBudgetTotal())
                .guestCountEstimate(request.getGuestCountEstimate())
                .build();

        return toDto(eventPlanRepository.save(plan));
    }

    @Transactional(readOnly = true)
    public PlanDtos.Response getById(UUID customerUserId, UUID planId) {
        return toDto(loadOwnedPlan(customerUserId, planId));
    }

    @Transactional(readOnly = true)
    public List<PlanDtos.Response> listMine(UUID customerUserId) {
        return eventPlanRepository.findByCustomerIdOrderByEventDateAsc(customerUserId).stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional
    public PlanDtos.Response update(UUID customerUserId, UUID planId, PlanDtos.UpdateRequest request) {
        EventPlan plan = loadOwnedPlan(customerUserId, planId);

        if (request.getTitle() != null) plan.setTitle(request.getTitle());
        if (request.getEventDate() != null) plan.setEventDate(request.getEventDate());
        if (request.getBudgetTotal() != null) plan.setBudgetTotal(request.getBudgetTotal());
        if (request.getGuestCountEstimate() != null) plan.setGuestCountEstimate(request.getGuestCountEstimate());
        if (request.getCityId() != null) {
            City city = cityRepository.findById(request.getCityId())
                    .orElseThrow(() -> new ResourceNotFoundException("City not found"));
            plan.setCity(city);
        }

        return toDto(eventPlanRepository.save(plan));
    }

    @Transactional
    public void delete(UUID customerUserId, UUID planId) {
        EventPlan plan = loadOwnedPlan(customerUserId, planId);
        plan.markDeleted();
        eventPlanRepository.save(plan);
    }

    /**
     * Loads a plan and enforces ownership. Package-private-ish helper reused
     * by GuestService/BudgetItemService/ExpenseItemService via
     * {@link #loadOwnedPlanEntity} so every sub-resource gets the same
     * "not your plan" check without duplicating the query.
     */
    EventPlan loadOwnedPlan(UUID customerUserId, UUID planId) {
        EventPlan plan = eventPlanRepository.findById(planId)
                .orElseThrow(() -> new ResourceNotFoundException("Event plan not found"));

        if (!plan.getCustomer().getId().equals(customerUserId)) {
            throw new BusinessRuleException("This event plan does not belong to you");
        }
        return plan;
    }

    public EventPlan loadOwnedPlanEntity(UUID customerUserId, UUID planId) {
        return loadOwnedPlan(customerUserId, planId);
    }

    private PlanDtos.Response toDto(EventPlan plan) {
        return PlanDtos.Response.builder()
                .id(plan.getId())
                .title(plan.getTitle())
                .eventCategoryId(plan.getEventCategory().getId())
                .eventCategoryName(plan.getEventCategory().getName())
                .cityId(plan.getCity() != null ? plan.getCity().getId() : null)
                .cityName(plan.getCity() != null ? plan.getCity().getName() : null)
                .eventDate(plan.getEventDate())
                .budgetTotal(plan.getBudgetTotal())
                .guestCountEstimate(plan.getGuestCountEstimate())
                .daysUntilEvent(ChronoUnit.DAYS.between(LocalDate.now(), plan.getEventDate()))
                .build();
    }
}
