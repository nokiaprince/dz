package com.example.hotel.controller;

import com.example.hotel.model.Hotel;
import com.example.hotel.service.HotelService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/")
public class HotelViewController {
    private final HotelService hotelService;
    
    public HotelViewController(HotelService hotelService) {
        this.hotelService = hotelService;
    }
    
    @GetMapping
    public String getAllHotels(Model model) {
        model.addAttribute("hotels", hotelService.findAll());
        model.addAttribute("newHotel", new Hotel());
        return "hotels";
    }
    
    @GetMapping("/api/v1/hotel/{id}")
    public String getHotelById(@PathVariable Long id, Model model) {
        return hotelService.findById(id)
            .map(hotel -> {
                model.addAttribute("hotel", hotel);
                return "hotel-details";
            })
            .orElse("error");
    }
    
    @PostMapping("/api/v1/hotel")
    public String createHotel(@ModelAttribute Hotel hotel) {
        hotelService.save(hotel);
        return "redirect:/";
    }
}