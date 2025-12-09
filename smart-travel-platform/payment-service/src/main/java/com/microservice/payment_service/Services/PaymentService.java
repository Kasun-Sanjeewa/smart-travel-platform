package com.microservice.payment_service.Services;

import com.microservice.payment_service.DTO.PaymentDTO;
import com.microservice.payment_service.Entity.Payment;
import com.microservice.payment_service.Exception.ResourceNotFoundException;
import com.microservice.payment_service.Repository.PaymentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class PaymentService {
    @Autowired
    private PaymentRepository paymentRepository;

    public PaymentDTO processPayment(PaymentDTO paymentDTO) {
        Payment payment = mapToEntity(paymentDTO);

        // Simulate payment logic
        payment.setPaymentStatus("SUCCESS");
        payment.setTransactionDate(LocalDateTime.now());

        Payment savedPayment = paymentRepository.save(payment);
        return mapToDTO(savedPayment);
    }

    public PaymentDTO getPaymentById(Long id) {
        Payment payment = paymentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found with id: " + id));
        return mapToDTO(payment);
    }

    public PaymentDTO getPaymentByBookingId(Long bookingId) {
        Payment payment = paymentRepository.findByBookingId(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found for booking id: " + bookingId));
        return mapToDTO(payment);
    }

    // Helper Methods

    private PaymentDTO mapToDTO(Payment payment) {
        return new PaymentDTO(
                payment.getId(),
                payment.getBookingId(),
                payment.getAmount(),
                payment.getPaymentStatus(),
                payment.getTransactionDate()
        );
    }

    private Payment mapToEntity(PaymentDTO dto) {
        Payment payment = new Payment();
        payment.setBookingId(dto.getBookingId());
        payment.setAmount(dto.getAmount());
        // Status and Date are set during processing
        return payment;
    }
}
