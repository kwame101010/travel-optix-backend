package com.traveloptix.repository;

import com.traveloptix.model.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface BookingRepository 
    extends JpaRepository<Booking, Integer> {

    List<Booking> findByTourist_TouristId(Integer touristId);

    List<Booking> findByBookingType(String bookingType);

    List<Booking> findByStatus(String status);
}