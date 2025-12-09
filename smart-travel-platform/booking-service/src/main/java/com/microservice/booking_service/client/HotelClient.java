package com.microservice.booking_service.client;

import com.microservice.booking_service.DTOs.HotelDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "hotel-service", url = "http://localhost:8083")
public interface HotelClient {
    @GetMapping("/hotels/{id}")
    HotelDTO getHotelById(@PathVariable("id") Long id);
}
