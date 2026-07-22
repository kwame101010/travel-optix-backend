package com.traveloptix.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class BookingRequest {

    @NotNull(message = "Reference ID is required")
    private Integer referenceId;

    @NotBlank(message = "Scheduled date is required")
    private String scheduledDate;

    private String notes;

    // Optional fields used when an event is booked for a family/group.
    // Individual event bookings leave these empty and default to one person.
    private Integer numberOfPeople;

    private String familyName;
}