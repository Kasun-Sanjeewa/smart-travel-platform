package com.microservice.hotel_service.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class HotelDTO {
    private Long id;
    private String hotelName;
    private String location;
    private Double pricePerNight;
    private Boolean available;
}
