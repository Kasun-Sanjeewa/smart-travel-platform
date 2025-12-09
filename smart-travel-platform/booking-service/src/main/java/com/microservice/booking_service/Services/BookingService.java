package com.microservice.booking_service.Services;

import com.microservice.booking_service.DTOs.*;
import com.microservice.booking_service.Entity.Booking;
import com.microservice.booking_service.Repository.BookingRepository;
import com.microservice.booking_service.DTOs.BookingRequestDTO;
import com.microservice.booking_service.DTOs.FlightDTO;
import com.microservice.booking_service.Entity.Booking;
import com.microservice.booking_service.Repository.BookingRepository;
import com.microservice.booking_service.client.FlightClient;
import com.microservice.booking_service.client.HotelClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class BookingService {
    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private FlightClient flightClient; // Feign

    @Autowired
    private HotelClient hotelClient;   // Feign

    @Autowired
    private WebClient.Builder webClientBuilder; // WebClient

    public Booking placeBooking(BookingRequestDTO request) {

        // 1. Validate User via WebClient
        // If user doesn't exist, this will throw an exception (404 Not Found)
        try {
            webClientBuilder.build()
                    .get()
                    .uri("http://localhost:8081/users/" + request.getUserId())
                    .retrieve()
                    .toBodilessEntity()
                    .block();
        } catch (WebClientResponseException e) {
            throw new RuntimeException("User not found with ID: " + request.getUserId());
        }

        // 2. Check Flight Availability via Feign
        FlightDTO flight = flightClient.getFlightById(request.getFlightId());
        if (flight == null || !flight.getAvailable()) {
            throw new RuntimeException("Flight not available or not found");
        }

        // 3. Check Hotel Availability via Feign
        HotelDTO hotel = hotelClient.getHotelById(request.getHotelId());
        if (hotel == null || !hotel.getAvailable()) {
            throw new RuntimeException("Hotel not available or not found");
        }

        // 4. Calculate Cost and Save as PENDING
        Booking booking = new Booking();
        booking.setUserId(request.getUserId());
        booking.setFlightId(request.getFlightId());
        booking.setHotelId(request.getHotelId());
        booking.setTravelDate(request.getTravelDate());
        booking.setTotalAmount(flight.getPrice() + hotel.getPricePerNight());
        booking.setStatus("PENDING");
        booking.setBookingDate(LocalDateTime.now());

        Booking savedBooking = bookingRepository.save(booking);

        // 5. Call Payment Service via WebClient
        PaymentDTO paymentRequest = new PaymentDTO(savedBooking.getBookingId(), savedBooking.getTotalAmount(), null);

        try {
            PaymentDTO paymentResponse = webClientBuilder.build()
                    .post()
                    .uri("http://localhost:8084/payments/process")
                    .bodyValue(paymentRequest)
                    .retrieve()
                    .bodyToMono(PaymentDTO.class)
                    .block();

            if (paymentResponse != null && "SUCCESS".equals(paymentResponse.getPaymentStatus())) {

                // 6. Update Booking to CONFIRMED
                savedBooking.setStatus("CONFIRMED");
                bookingRepository.save(savedBooking);

                // 7. Call Notification Service via WebClient
                NotificationDTO notificationRequest = new NotificationDTO(request.getUserId(), "Booking Confirmed! ID: " + savedBooking.getBookingId());

                // We use subscribe() here because we don't need to wait for the result (Fire and Forget)
                webClientBuilder.build()
                        .post()
                        .uri("http://localhost:8085/notifications/send")
                        .bodyValue(notificationRequest)
                        .retrieve()
                        .bodyToMono(NotificationDTO.class)
                        .subscribe();

            } else {
                throw new RuntimeException("Payment processing failed");
            }

        } catch (Exception e) {
            savedBooking.setStatus("FAILED");
            bookingRepository.save(savedBooking);
            throw new RuntimeException("Error during payment processing: " + e.getMessage());
        }

        return savedBooking;
    }

    public List<Booking> getAllBookings() {
        return bookingRepository.findAll();
    }
}
