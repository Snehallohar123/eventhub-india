package com.eventhubindia.catalog.service;

import com.eventhubindia.catalog.dto.CityDto;
import com.eventhubindia.catalog.dto.EventCategoryDto;
import com.eventhubindia.catalog.dto.EventCategoryUpsertRequest;
import com.eventhubindia.catalog.dto.ServiceDto;
import com.eventhubindia.catalog.dto.ServiceUpsertRequest;
import com.eventhubindia.catalog.dto.StateDto;
import com.eventhubindia.catalog.entity.City;
import com.eventhubindia.catalog.entity.EventCategory;
import com.eventhubindia.catalog.entity.ServiceEntity;
import com.eventhubindia.catalog.entity.State;
import com.eventhubindia.catalog.repository.CityRepository;
import com.eventhubindia.catalog.repository.EventCategoryRepository;
import com.eventhubindia.catalog.repository.ServiceRepository;
import com.eventhubindia.catalog.repository.StateRepository;
import com.eventhubindia.common.exception.BusinessRuleException;
import com.eventhubindia.common.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CatalogService {

    private final EventCategoryRepository eventCategoryRepository;
    private final ServiceRepository serviceRepository;
    private final StateRepository stateRepository;
    private final CityRepository cityRepository;

    // ---------- Event Categories ----------

    public List<EventCategoryDto> getActiveEventCategories() {
        return eventCategoryRepository.findByActiveTrue().stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional
    public EventCategoryDto createEventCategory(EventCategoryUpsertRequest request) {
        if (eventCategoryRepository.findBySlug(request.getSlug()).isPresent()) {
            throw new BusinessRuleException("An event category with slug '" + request.getSlug() + "' already exists");
        }
        EventCategory category = EventCategory.builder()
                .name(request.getName())
                .slug(request.getSlug())
                .iconUrl(request.getIconUrl())
                .active(true)
                .build();
        return toDto(eventCategoryRepository.save(category));
    }

    @Transactional
    public EventCategoryDto updateEventCategory(UUID id, EventCategoryUpsertRequest request) {
        EventCategory category = eventCategoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Event category not found: " + id));
        category.setName(request.getName());
        category.setSlug(request.getSlug());
        category.setIconUrl(request.getIconUrl());
        return toDto(eventCategoryRepository.save(category));
    }

    @Transactional
    public void deactivateEventCategory(UUID id) {
        EventCategory category = eventCategoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Event category not found: " + id));
        category.setActive(false);
        eventCategoryRepository.save(category);
    }

    // ---------- Services ----------
@Transactional(readOnly = true)
    public List<ServiceDto> getActiveServices() {
        return serviceRepository.findByActiveTrue().stream()
                .map(this::toDto)
                .toList();
    }
@Transactional(readOnly = true)
    public List<ServiceDto> getServicesForEventCategory(UUID eventCategoryId) {
        return serviceRepository.findByEventCategories_Id(eventCategoryId).stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional
    public ServiceDto createService(ServiceUpsertRequest request) {
        if (serviceRepository.findBySlug(request.getSlug()).isPresent()) {
            throw new BusinessRuleException("A service with slug '" + request.getSlug() + "' already exists");
        }

        Set<EventCategory> categories = resolveCategories(request.getEventCategoryIds());

        ServiceEntity service = ServiceEntity.builder()
                .name(request.getName())
                .slug(request.getSlug())
                .active(true)
                .eventCategories(categories)
                .build();
        return toDto(serviceRepository.save(service));
    }

    @Transactional
    public ServiceDto updateService(UUID id, ServiceUpsertRequest request) {
        ServiceEntity service = serviceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Service not found: " + id));
        service.setName(request.getName());
        service.setSlug(request.getSlug());
        service.setEventCategories(resolveCategories(request.getEventCategoryIds()));
        return toDto(serviceRepository.save(service));
    }

    private Set<EventCategory> resolveCategories(List<UUID> ids) {
        if (ids == null || ids.isEmpty()) {
            return Set.of();
        }
        List<EventCategory> found = eventCategoryRepository.findAllById(ids);
        if (found.size() != ids.size()) {
            throw new BusinessRuleException("One or more event category IDs are invalid");
        }
        return Set.copyOf(found);
    }

    // ---------- States & Cities ----------

    @Transactional(readOnly = true)
    public List<StateDto> getAllStates() {
        return stateRepository.findAll().stream()
                .map(s -> StateDto.builder().id(s.getId()).name(s.getName()).build())
                .toList();
    }

    @Transactional(readOnly = true)
    public List<CityDto> getCitiesByState(UUID stateId) {
        List<City> cities = stateId != null ? cityRepository.findByStateId(stateId) : cityRepository.findAll();
        return cities.stream().map(this::toDto).toList();
    }

    // ---------- Mapping helpers ----------

    private EventCategoryDto toDto(EventCategory entity) {
        return EventCategoryDto.builder()
                .id(entity.getId())
                .name(entity.getName())
                .slug(entity.getSlug())
                .iconUrl(entity.getIconUrl())
                .active(entity.isActive())
                .build();
    }

    private ServiceDto toDto(ServiceEntity entity) {
        return ServiceDto.builder()
                .id(entity.getId())
                .name(entity.getName())
                .slug(entity.getSlug())
                .active(entity.isActive())
                .eventCategoryIds(entity.getEventCategories().stream().map(EventCategory::getId).collect(Collectors.toList()))
                .build();
    }

    private CityDto toDto(City entity) {
        return CityDto.builder()
                .id(entity.getId())
                .name(entity.getName())
                .stateId(entity.getState().getId())
                .stateName(entity.getState().getName())
                .isVillage(entity.isVillage())
                .build();
    }
}
