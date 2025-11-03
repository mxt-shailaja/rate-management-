package com.example.SilverHeavensResort.controller;

import com.example.SilverHeavensResort.dto.PriceRequest;
import com.example.SilverHeavensResort.service.PriceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/price")
public class PriceController {

    @Autowired
    private PriceService priceService;

    /**
     * Calculates total price for a stay based on bungalow ID, stay dates, and booking date.
     *
     * Example JSON body:
     * {
     *   "bungalowId": 101,
     *   "arrival": "2025-01-01",
     *   "departure": "2025-01-05",
     *   "bookingDate": "2024-12-20"
     * }
     */
    @PostMapping("/calculate")
    public double calculatePrice(@RequestBody PriceRequest request) {
        return priceService.calculatePrice(
                request.getBungalowId(),
                request.getArrival(),
                request.getDeparture(),
                request.getBookingDate()
        );
    }
}
