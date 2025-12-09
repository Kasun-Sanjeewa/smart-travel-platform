package com.microservice.flight_service.Services;

import com.microservice.flight_service.DTO.FlightDTO;
import com.microservice.flight_service.Entity.Flight;
import com.microservice.flight_service.Exception.ResourceNotFoundException;
import com.microservice.flight_service.Repository.FlightRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class FlightService {
    @Autowired
    private FlightRepository flightRepository;

    public FlightDTO createFlight(FlightDTO flightDTO) {
        Flight flight = mapToEntity(flightDTO);
        Flight savedFlight = flightRepository.save(flight);
        return mapToDTO(savedFlight);
    }

    public FlightDTO getFlightById(Long id) {
        Flight flight = flightRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Flight not found with id: " + id));
        return mapToDTO(flight);
    }

    public List<FlightDTO> getAllFlights() {
        List<Flight> flights = flightRepository.findAll();
        return flights.stream().map(this::mapToDTO).collect(Collectors.toList());
    }

    public void deleteFlight(Long id) {
        if (!flightRepository.existsById(id)) {
            throw new ResourceNotFoundException("Flight not found with id: " + id);
        }
        flightRepository.deleteById(id);
    }

    // Helper Methods

    private FlightDTO mapToDTO(Flight flight) {
        return new FlightDTO(
                flight.getId(),
                flight.getFlightNumber(),
                flight.getOrigin(),
                flight.getDestination(),
                flight.getPrice(),
                flight.getAvailable()
        );
    }

    private Flight mapToEntity(FlightDTO dto) {
        Flight flight = new Flight();
        flight.setFlightNumber(dto.getFlightNumber());
        flight.setOrigin(dto.getOrigin());
        flight.setDestination(dto.getDestination());
        flight.setPrice(dto.getPrice());
        flight.setAvailable(dto.getAvailable());
        return flight;
    }
}
