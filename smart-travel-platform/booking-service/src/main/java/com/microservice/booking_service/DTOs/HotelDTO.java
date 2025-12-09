package com.microservice.booking_service.DTOs;

import lombok.Data;

@Data
public class HotelDTO {
    private Long id;
    private Double pricePerNight;
    private Boolean available;
}
