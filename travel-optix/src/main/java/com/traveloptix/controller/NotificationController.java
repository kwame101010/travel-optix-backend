package com.traveloptix.controller;

import com.traveloptix.model.EmergencyContact;
import com.traveloptix.model.Notification;
import com.traveloptix.model.User;
import com.traveloptix.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/tourist")
@CrossOrigin(origins = "*")
public class NotificationController {

    @Autowired
    private NotificationService notificationService;

    // ==========================================
    // GET /api/tourist/notifications
    // (Tourist — view my notifications)
    // ==========================================
    @GetMapping("/notifications")
    public ResponseEntity<Map<String, Object>>
            getMyNotifications(
                Authentication authentication) {

        Map<String, Object> response = new HashMap<>();

        try {
            User user = (User) authentication
                    .getPrincipal();

            List<Notification> notifications =
                    notificationService
                        .getMyNotifications(
                            user.getUserId());

            response.put("success", true);
            response.put("count", notifications.size());
            response.put("data", notifications);
            return ResponseEntity.ok(response);

        } catch (RuntimeException e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(response);
        }
    }

    // ==========================================
    // GET /api/tourist/notifications/unread
    // ==========================================
    @GetMapping("/notifications/unread")
    public ResponseEntity<Map<String, Object>>
            getUnreadNotifications(
                Authentication authentication) {

        Map<String, Object> response = new HashMap<>();

        try {
            User user = (User) authentication
                    .getPrincipal();

            List<Notification> notifications =
                    notificationService
                        .getUnreadNotifications(
                            user.getUserId());

            response.put("success", true);
            response.put("unreadCount",
                notifications.size());
            response.put("data", notifications);
            return ResponseEntity.ok(response);

        } catch (RuntimeException e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(response);
        }
    }

    // ==========================================
    // PUT /api/tourist/notifications/{id}/read
    // ==========================================
    @PutMapping("/notifications/{id}/read")
    public ResponseEntity<Map<String, Object>>
            markAsRead(
                @PathVariable Integer id) {

        Map<String, Object> response = new HashMap<>();

        try {
            Notification notification =
                    notificationService.markAsRead(id);

            response.put("success", true);
            response.put("message",
                "Notification marked as read");
            response.put("data", notification);
            return ResponseEntity.ok(response);

        } catch (RuntimeException e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(response);
        }
    }

    // ==========================================
    // PUT /api/tourist/notifications/read-all
    // ==========================================
    @PutMapping("/notifications/read-all")
    public ResponseEntity<Map<String, Object>>
            markAllAsRead(
                Authentication authentication) {

        Map<String, Object> response = new HashMap<>();

        try {
            User user = (User) authentication
                    .getPrincipal();

            String message = notificationService
                    .markAllAsRead(user.getUserId());

            response.put("success", true);
            response.put("message", message);
            return ResponseEntity.ok(response);

        } catch (RuntimeException e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(response);
        }
    }

    // ==========================================
    // POST /api/tourist/emergency-contacts
    // (Tourist — add emergency contact)
    // ==========================================
    @PostMapping("/emergency-contacts")
    public ResponseEntity<Map<String, Object>>
            addEmergencyContact(
                @RequestBody Map<String, Object> request,
                Authentication authentication) {

        Map<String, Object> response = new HashMap<>();

        try {
            User user = (User) authentication
                    .getPrincipal();

            EmergencyContact contact =
                    notificationService
                        .addEmergencyContact(
                            user.getUserId(),
                            (String) request.get("fullName"),
                            (String) request.get("relationship"),
                            (String) request.get("phone"),
                            (String) request.get("email"),
                            (Boolean) request.get("isPrimary")
                        );

            response.put("success", true);
            response.put("message",
                "Emergency contact added successfully!");
            response.put("data", contact);
            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body(response);

        } catch (RuntimeException e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(response);
        }
    }

    // ==========================================
    // GET /api/tourist/emergency-contacts
    // ==========================================
    @GetMapping("/emergency-contacts")
    public ResponseEntity<Map<String, Object>>
            getEmergencyContacts(
                Authentication authentication) {

        Map<String, Object> response = new HashMap<>();

        try {
            User user = (User) authentication
                    .getPrincipal();

            List<EmergencyContact> contacts =
                    notificationService
                        .getMyEmergencyContacts(
                            user.getUserId());

            response.put("success", true);
            response.put("count", contacts.size());
            response.put("data", contacts);
            return ResponseEntity.ok(response);

        } catch (RuntimeException e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(response);
        }
    }
}
