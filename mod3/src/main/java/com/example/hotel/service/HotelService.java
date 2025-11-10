package com.example.hotel.service;

import com.example.hotel.model.Hotel;
import com.example.hotel.repository.HotelRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class HotelService {
    private final HotelRepository hotelRepository;
    
    public HotelService(HotelRepository hotelRepository) {
        this.hotelRepository = hotelRepository;
    }
    
    public List<Hotel> findAll() {
        return hotelRepository.findAll();
    }
    
    public Optional<Hotel> findById(Long id) {
        return hotelRepository.findById(id);
    }
    
    public Hotel save(Hotel hotel) {
        return hotelRepository.save(hotel);
    }
    
    public void deleteById(Long id) {
        hotelRepository.deleteById(id);
    }
    
    public Hotel update(Long id, Hotel hotelDetails) {
        Hotel hotel = hotelRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Отель с id " + id + " не найден"));
        
        hotel.setName(hotelDetails.getName());
        hotel.setDescription(hotelDetails.getDescription());
        hotel.setStars(hotelDetails.getStars());
        
        return hotelRepository.save(hotel);
    }
}