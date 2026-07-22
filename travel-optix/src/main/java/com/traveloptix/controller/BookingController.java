package com.traveloptix.controller;

import com.traveloptix.dto.BookingRequest;
import com.traveloptix.model.Booking;
import com.traveloptix.model.User;
import com.traveloptix.service.BookingService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/tourist/bookings")
@CrossOrigin(
    origins = "*",
    allowedHeaders = "*",
    methods = {
        RequestMethod.GET,
        RequestMethod.POST,
        RequestMethod.PUT,
        RequestMethod.DELETE,
        RequestMethod.OPTIONS,
        RequestMethod.PATCH
    }
)
public class BookingController {

    @Autowired
    private BookingService bookingService;

    @PostMapping("/attraction")
    public ResponseEntity<Map<String, Object>> bookAttraction(
            @Valid @RequestBody BookingRequest request,
            Authentication authentication) {
        Map<String, Object> response = new HashMap<>();
        try {
            User user = (User) authentication.getPrincipal();
            Booking booking = bookingService.bookAttraction(user.getUserId(), request);
            response.put("success", true);
            response.put("message", "Attraction booked successfully!");
            response.put("data", booking);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (RuntimeException e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }
    }

    @PostMapping("/guide")
    public ResponseEntity<Map<String, Object>> bookGuide(
            @Valid @RequestBody BookingRequest request,
            Authentication authentication) {
        Map<String, Object> response = new HashMap<>();
        try {
            User user = (User) authentication.getPrincipal();
            Booking booking = bookingService.bookTourGuide(user.getUserId(), request);
            response.put("success", true);
            response.put("message", "Tour guide booked successfully!");
            response.put("data", booking);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (RuntimeException e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }
    }

    @PostMapping("/event")
    public ResponseEntity<Map<String, Object>> bookEvent(
            @Valid @RequestBody BookingRequest request,
            Authentication authentication) {
        Map<String, Object> response = new HashMap<>();
        try {
            User user = (User) authentication.getPrincipal();
            Booking booking = bookingService.bookEvent(user.getUserId(), request);
            response.put("success", true);
            response.put("message", "Event booking submitted! Status is PENDING until your guardian is notified.");
            response.put("data", booking);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (RuntimeException e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }
    }

    @PostMapping("/family")
    public ResponseEntity<Map<String, Object>> bookHostFamily(
            @Valid @RequestBody BookingRequest request,
            Authentication authentication) {
        Map<String, Object> response = new HashMap<>();
        try {
            User user = (User) authentication.getPrincipal();
            Booking booking = bookingService.bookHostFamily(user.getUserId(), request);
            response.put("success", true);
            response.put("message", "Host family stay booked successfully!");
            response.put("data", booking);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (RuntimeException e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }
    }

    @PostMapping("/family-trip")
    public ResponseEntity<Map<String, Object>> bookFamilyTrip(
            @RequestBody Map<String, Object> body,
            Authentication authentication) {
        Map<String, Object> response = new HashMap<>();
        try {
            User user = (User) authentication.getPrincipal();

            String familyName = body.get("familyName") != null
                    ? body.get("familyName").toString().trim() : "";
            String scheduledDate = body.get("scheduledDate") != null
                    ? body.get("scheduledDate").toString().trim() : "";
            String notes = body.get("notes") != null
                    ? body.get("notes").toString() : null;
            int numberOfPeople = 0;
            Object p = body.get("numberOfPeople");
            if (p instanceof Number) {
                numberOfPeople = ((Number) p).intValue();
            } else if (p != null) {
                numberOfPeople = Integer.parseInt(p.toString().trim());
            }

            if (familyName.isBlank()) {
                throw new RuntimeException("Family name is required");
            }
            if (numberOfPeople < 1) {
                throw new RuntimeException("Number of people must be at least 1");
            }
            if (scheduledDate.isBlank()) {
                throw new RuntimeException("Trip date is required");
            }

            Booking booking = bookingService.bookFamilyTrip(
                    user.getUserId(), familyName, numberOfPeople,
                    scheduledDate, notes);

            response.put("success", true);
            response.put("message", "Family trip booked successfully!");
            response.put("data", booking);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (RuntimeException e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Invalid request: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> getMyBookings(
            Authentication authentication) {
        Map<String, Object> response = new HashMap<>();
        try {
            User user = (User) authentication.getPrincipal();
            List<Booking> bookings = bookingService.getMyBookings(user.getUserId());
            response.put("success", true);
            response.put("count", bookings.size());
            response.put("data", bookings);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getBooking(@PathVariable Integer id) {
        Map<String, Object> response = new HashMap<>();
        try {
            Booking booking = bookingService.getBookingById(id);
            response.put("success", true);
            response.put("data", booking);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }
    }

    @PostMapping("/{id}/cancel")
    public ResponseEntity<Map<String, Object>> cancelBooking(
            @PathVariable Integer id,
            Authentication authentication) {
        Map<String, Object> response = new HashMap<>();
        try {
            User user = (User) authentication.getPrincipal();
            Booking booking = bookingService.cancelBooking(id, user.getUserId());
            response.put("success", true);
            response.put("message", "Booking cancelled successfully!");
            response.put("data", booking);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }
    }
}