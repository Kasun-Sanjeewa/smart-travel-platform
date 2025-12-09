package com.microservice.hotel_service.Services;

import com.microservice.hotel_service.DTO.HotelDTO;
import com.microservice.hotel_service.Entity.Hotel;
import com.microservice.hotel_service.Exception.ResourceNotFoundException;
import com.microservice.hotel_service.Repository.HotelRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class HotelService {
    @Autowired
    private HotelRepository hotelRepository;

    public HotelDTO createHotel(HotelDTO hotelDTO) {
        Hotel hotel = mapToEntity(hotelDTO);
        Hotel savedHotel = hotelRepository.save(hotel);
        return mapToDTO(savedHotel);
    }

    public HotelDTO getHotelById(Long id) {
        Hotel hotel = hotelRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Hotel not found with id: " + id));
        return mapToDTO(hotel);
    }

    public List<HotelDTO> getAllHotels() {
        List<Hotel> hotels = hotelRepository.findAll();
        return hotels.stream().map(this::mapToDTO).collect(Collectors.toList());
    }

    public void deleteHotel(Long id) {
        if (!hotelRepository.existsById(id)) {
            throw new ResourceNotFoundException("Hotel not found with id: " + id);
        }
        hotelRepository.deleteById(id);
    }

    // Helper Methods

    private HotelDTO mapToDTO(Hotel hotel) {
        return new HotelDTO(
                hotel.getId(),
                hotel.getHotelName(),
                hotel.getLocation(),
                hotel.getPricePerNight(),
                hotel.getAvailable()
        );
    }

    private Hotel mapToEntity(HotelDTO dto) {
        Hotel hotel = new Hotel();
        hotel.setHotelName(dto.getHotelName());
        hotel.setLocation(dto.getLocation());
        hotel.setPricePerNight(dto.getPricePerNight());
        hotel.setAvailable(dto.getAvailable());
        return hotel;
    }
}
