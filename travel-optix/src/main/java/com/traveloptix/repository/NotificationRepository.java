package com.traveloptix.repository;

import com.traveloptix.model.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface NotificationRepository
    extends JpaRepository<Notification, Integer> {

    // Get all notifications for a user
    List<Notification> findByUser_UserIdOrderBySentAtDesc(
            Integer userId);

    // Get unread notifications for a user
    List<Notification> findByUser_UserIdAndIsReadFalse(
            Integer userId);

    // Get notifications by type
    List<Notification> findByType(String type);

    // Get notifications for a booking
    List<Notification> findByBooking_BookingId(
            Integer bookingId);
}
