package com.microservice.booking_service.DTOs;

import lombok.Data;

@Data
public class FlightDTO {
    private Long id;
    private Double price;
    private Boolean available;
}
