package com.traveloptix.service;

import com.traveloptix.dto.BookingRequest;
import com.traveloptix.model.Attraction;
import com.traveloptix.model.Booking;
import com.traveloptix.model.Event;
import com.traveloptix.model.HostFamily;
import com.traveloptix.model.Tourist;
import com.traveloptix.model.TourGuide;
import com.traveloptix.repository.AttractionRepository;
import com.traveloptix.repository.BookingRepository;
import com.traveloptix.repository.EventRepository;
import com.traveloptix.repository.HostFamilyRepository;
import com.traveloptix.repository.TouristRepository;
import com.traveloptix.repository.TourGuideRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
public class BookingService {

    private static final BigDecimal FAMILY_TRIP_RATE = new BigDecimal("150.00");

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private TouristRepository touristRepository;

    @Autowired
    private AttractionRepository attractionRepository;

    @Autowired
    private TourGuideRepository tourGuideRepository;

    @Autowired
    private EventRepository eventRepository;

    @Autowired
    private HostFamilyRepository hostFamilyRepository;

    @Autowired
    private NotificationService notificationService;

    @Transactional
    public Booking bookAttraction(Integer userId, BookingRequest request) {
        Tourist tourist = touristRepository.findByUser_UserId(userId)
                .orElseThrow(() -> new RuntimeException("Tourist profile not found"));
        Attraction attraction = attractionRepository.findById(request.getReferenceId())
                .orElseThrow(() -> new RuntimeException("Attraction not found"));
        if (!attraction.getIsActive()) {
            throw new RuntimeException("This attraction is not available");
        }
        Booking booking = new Booking();
        booking.setTourist(tourist);
        booking.setBookingType("ATTRACTION");
        booking.setReferenceId(attraction.getAttractionId());
        booking.setScheduledDate(LocalDate.parse(request.getScheduledDate()));
        booking.setStatus("CONFIRMED");
        booking.setTotalAmount(attraction.getEntryFee());
        booking.setNotes(request.getNotes());
        Booking saved = bookingRepository.save(booking);
        notificationService.sendBookingConfirmation(tourist.getUser(), saved, attraction.getName());
        return saved;
    }

    @Transactional
    public Booking bookTourGuide(Integer userId, BookingRequest request) {
        Tourist tourist = touristRepository.findByUser_UserId(userId)
                .orElseThrow(() -> new RuntimeException("Tourist profile not found"));
        TourGuide guide = tourGuideRepository.findById(request.getReferenceId())
                .orElseThrow(() -> new RuntimeException("Tour guide not found"));
        if (!"APPROVED".equals(guide.getVerificationStatus())) {
            throw new RuntimeException("This tour guide is not yet approved");
        }
        Booking booking = new Booking();
        booking.setTourist(tourist);
        booking.setBookingType("TOUR_GUIDE");
        booking.setReferenceId(guide.getGuideId());
        booking.setScheduledDate(LocalDate.parse(request.getScheduledDate()));
        booking.setStatus("CONFIRMED");
        booking.setTotalAmount(guide.getHourlyRate());
        booking.setNotes(request.getNotes());
        Booking saved = bookingRepository.save(booking);
        notificationService.sendBookingConfirmation(tourist.getUser(), saved, guide.getUser().getFullName());
        return saved;
    }

    @Transactional
    public Booking bookEvent(Integer userId, BookingRequest request) {
        Tourist tourist = touristRepository.findByUser_UserId(userId)
                .orElseThrow(() -> new RuntimeException("Tourist profile not found"));
        Event event = eventRepository.findById(request.getReferenceId())
                .orElseThrow(() -> new RuntimeException("Event not found"));
        if (!event.getIsActive()) {
            throw new RuntimeException("This event is not available");
        }

        int people = request.getNumberOfPeople() != null && request.getNumberOfPeople() > 0
                ? request.getNumberOfPeople()
                : 1;

        BigDecimal unit = event.getPricePerPerson() != null
                ? event.getPricePerPerson()
                : BigDecimal.ZERO;
        BigDecimal total = unit.multiply(BigDecimal.valueOf(people));

        String notes = request.getNotes();
        if (request.getFamilyName() != null && !request.getFamilyName().isBlank()) {
            String prefix = "Family: " + request.getFamilyName().trim()
                    + " | Group size: " + people;
            notes = (notes == null || notes.isBlank()) ? prefix : prefix + " | " + notes;
        }

        Booking booking = new Booking();
        booking.setTourist(tourist);
        booking.setBookingType("EVENT");
        booking.setReferenceId(event.getEventId());
        booking.setScheduledDate(LocalDate.parse(request.getScheduledDate()));
        booking.setStatus("PENDING");
        booking.setTotalAmount(total);
        booking.setNotes(notes);

        Booking saved = bookingRepository.save(booking);
        notificationService.sendGuardianAlert(tourist.getTouristId(), saved, event.getName());
        return saved;
    }

    @Transactional
    public Booking bookHostFamily(Integer userId, BookingRequest request) {
        Tourist tourist = touristRepository.findByUser_UserId(userId)
                .orElseThrow(() -> new RuntimeException("Tourist profile not found"));
        HostFamily family = hostFamilyRepository.findById(request.getReferenceId())
                .orElseThrow(() -> new RuntimeException("Host family not found"));
        if (!"APPROVED".equals(family.getVerificationStatus())) {
            throw new RuntimeException("This host family is not yet approved");
        }
        Booking booking = new Booking();
        booking.setTourist(tourist);
        booking.setBookingType("HOST_FAMILY");
        booking.setReferenceId(family.getFamilyId());
        booking.setScheduledDate(LocalDate.parse(request.getScheduledDate()));
        booking.setStatus("CONFIRMED");
        booking.setTotalAmount(null);
        booking.setNotes(request.getNotes());
        Booking saved = bookingRepository.save(booking);
        String familyName = family.getFamilyName();
        if (familyName == null || familyName.isBlank()) {
            familyName = family.getUser().getFullName();
        }
        notificationService.sendBookingConfirmation(tourist.getUser(), saved, familyName);
        return saved;
    }

    @Transactional
    public Booking bookFamilyTrip(
            Integer userId,
            String familyName,
            int numberOfPeople,
            String scheduledDate,
            String notes) {
        Tourist tourist = touristRepository.findByUser_UserId(userId)
                .orElseThrow(() -> new RuntimeException("Tourist profile not found"));
        BigDecimal total = FAMILY_TRIP_RATE.multiply(BigDecimal.valueOf(numberOfPeople));
        String composedNotes = "Family: " + familyName + " | Group size: " + numberOfPeople;
        if (notes != null && !notes.isBlank()) {
            composedNotes = composedNotes + " | " + notes;
        }
        Booking booking = new Booking();
        booking.setTourist(tourist);
        booking.setBookingType("FAMILY_TRIP");
        booking.setReferenceId(0);
        booking.setScheduledDate(LocalDate.parse(scheduledDate));
        booking.setStatus("CONFIRMED");
        booking.setTotalAmount(total);
        booking.setNotes(composedNotes);
        Booking saved = bookingRepository.save(booking);
        notificationService.sendBookingConfirmation(tourist.getUser(), saved, familyName);
        return saved;
    }

    public List<Booking> getMyBookings(Integer userId) {
        Tourist tourist = touristRepository.findByUser_UserId(userId)
                .orElseThrow(() -> new RuntimeException("Tourist profile not found"));
        return bookingRepository.findByTourist_TouristId(tourist.getTouristId());
    }

    public Booking getBookingById(Integer bookingId) {
        return bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking not found"));
    }

    @Transactional
    public Booking cancelBooking(Integer bookingId, Integer userId) {
        Tourist tourist = touristRepository.findByUser_UserId(userId)
                .orElseThrow(() -> new RuntimeException("Tourist profile not found"));

        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking not found"));

        if (booking.getTourist() == null
                || booking.getTourist().getTouristId() == null
                || !booking.getTourist().getTouristId().equals(tourist.getTouristId())) {
            throw new RuntimeException("You can only cancel your own bookings");
        }

        // Allow cancelling anything that is not already finished/cancelled.
        // A null status (shown as PENDING on screen) is also cancellable.
        String status = booking.getStatus();
        if (status != null) {
            String s = status.trim().toUpperCase();
            if (s.equals("CANCELLED") || s.equals("COMPLETED")) {
                throw new RuntimeException(
                        "This booking is already " + s + " and cannot be cancelled");
            }
        }

        System.out.println(">>> CANCELLING booking " + bookingId
                + " oldStatus=" + status);

        booking.setStatus("CANCELLED");
        Booking saved = bookingRepository.save(booking);

        System.out.println(">>> CANCELLED booking " + bookingId + " saved.");
        return saved;
    }
}