package com.eventhubindia.planner.service;

import com.eventhubindia.catalog.entity.EventCategory;
import com.eventhubindia.catalog.repository.EventCategoryRepository;
import com.eventhubindia.common.exception.ResourceNotFoundException;
import com.eventhubindia.planner.dto.AiDtos;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * "Timeline Generator" AI feature: counts backward from the event date
 * using a fixed prep-milestone template per event type. Template-driven,
 * not model-generated — see AiDtos note.
 */
@Service
@RequiredArgsConstructor
public class TimelineGeneratorService {

    private final EventCategoryRepository eventCategoryRepository;

    /** Map of "days before the event" -> task, largest lead time first. */
    private static final Map<Integer, String> WEDDING = orderedMap(
            180, "Book venue and lock the date",
            150, "Shortlist and book caterer",
            120, "Book photographer/videographer and decorator",
            90, "Send save-the-dates, finalize guest list",
            60, "Order attire, finalize menu tasting",
            30, "Send formal invitations, confirm final guest count",
            14, "Confirm all vendor payments and logistics",
            7, "Final walkthrough with venue and vendors",
            1, "Final headcount to caterer, day-of coordination check"
    );

    private static final Map<Integer, String> BIRTHDAY = orderedMap(
            30, "Book venue and decide theme",
            21, "Book caterer and entertainment",
            14, "Send invitations",
            7, "Confirm final guest count and menu",
            2, "Confirm decoration setup timing",
            1, "Final vendor confirmation"
    );

    private static final Map<Integer, String> CORPORATE = orderedMap(
            60, "Book venue and confirm budget approval",
            45, "Finalize agenda and speaker/vendor list",
            30, "Book catering and AV/technology vendor",
            14, "Send formal invites to attendees",
            7, "Confirm final headcount and logistics",
            1, "Final run-through with venue and AV team"
    );

    private static final Map<Integer, String> GENERIC = orderedMap(
            60, "Book venue",
            45, "Book caterer and key vendors",
            21, "Send invitations",
            7, "Confirm final guest count",
            1, "Final vendor confirmation"
    );

    @Transactional(readOnly = true)
    public AiDtos.TimelineResponse generate(AiDtos.TimelineRequest request) {
        EventCategory category = eventCategoryRepository.findById(request.getEventCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Event category not found"));

        String profileKey = resolveProfileKey(category.getSlug());
        Map<Integer, String> template = switch (profileKey) {
            case "WEDDING" -> WEDDING;
            case "BIRTHDAY" -> BIRTHDAY;
            case "CORPORATE" -> CORPORATE;
            default -> GENERIC;
        };

        LocalDate today = LocalDate.now();
        List<AiDtos.TimelineMilestone> milestones = template.entrySet().stream()
                .map(e -> {
                    LocalDate target = request.getEventDate().minusDays(e.getKey());
                    return AiDtos.TimelineMilestone.builder()
                            .task(e.getValue())
                            .targetDate(target)
                            .overdue(target.isBefore(today))
                            .build();
                })
                .toList();

        return AiDtos.TimelineResponse.builder()
                .profileUsed(profileKey)
                .milestones(milestones)
                .build();
    }

    private String resolveProfileKey(String slug) {
        if (slug == null) return "GENERIC";
        String s = slug.toLowerCase();
        if (s.contains("wedding") || s.contains("engagement") || s.contains("sangeet")) return "WEDDING";
        if (s.contains("birthday") || s.contains("anniversary")) return "BIRTHDAY";
        if (s.contains("corporate") || s.contains("conference") || s.contains("business")) return "CORPORATE";
        return "GENERIC";
    }

    private static Map<Integer, String> orderedMap(Object... kv) {
        Map<Integer, String> map = new LinkedHashMap<>();
        for (int i = 0; i < kv.length; i += 2) {
            map.put((Integer) kv[i], (String) kv[i + 1]);
        }
        return map;
    }
}
