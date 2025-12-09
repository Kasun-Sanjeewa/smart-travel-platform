package com.microservice.booking_service.client;

import com.microservice.booking_service.DTOs.FlightDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "flight-service", url = "http://localhost:8082")
public interface FlightClient {
    @GetMapping("/flights/{id}")
    FlightDTO getFlightById(@PathVariable("id") Long id);
}
