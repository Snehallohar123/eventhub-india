package com.eventhubindia.planner.dto;

import com.eventhubindia.planner.entity.Guest;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

public class GuestDtos {

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CreateRequest {
        @NotBlank(message = "name is required")
        private String name;

        private String phone;

        @NotNull(message = "side is required")
        private Guest.Side side;

        @PositiveOrZero
        private Integer plusOnes;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UpdateRequest {
        private String name;
        private String phone;
        private Guest.Side side;
        private Guest.RsvpStatus rsvpStatus;
        private Integer plusOnes;
    }

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Response {
        private UUID id;
        private String name;
        private String phone;
        private Guest.Side side;
        private Guest.RsvpStatus rsvpStatus;
        private Integer plusOnes;
    }

    /** Backs the "Guest Calculator" AI feature: /planner/plans/{id}/guests/summary */
    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SummaryResponse {
        private int totalGuestsInvited;
        private int confirmedHeadcount;
        private int declinedHeadcount;
        private int pendingHeadcount;
        /**
         * Confirmed headcount + a conservative 70% turnout assumption applied
         * to still-pending invites — a simple, explainable projection rather
         * than a black-box guess, useful for catering/venue-capacity planning
         * before every RSVP is in.
         */
        private int projectedFinalHeadcount;
    }
}
