package com.example.SilverHeavensResort.controller;

import com.example.SilverHeavensResort.dto.PriceRequest;
import com.example.SilverHeavensResort.service.PriceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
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
    public ResponseEntity<?> calculatePrice(@RequestBody PriceRequest request) {
        try {
            double total = priceService.calculatePrice(
                    request.getBungalowId(),
                    request.getArrival(),
                    request.getDeparture(),
                    request.getBookingDate()
            );

            return ResponseEntity.ok(total);  // ✅ returns 200 with the result

        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(ex.getMessage()); // ✅ returns 400 error
        } catch (RuntimeException ex) {
            return ResponseEntity.status(404).body(ex.getMessage());  // ✅ returns 404 if no rate found
        } catch (Exception ex) {
            return ResponseEntity.internalServerError().body("Something went wrong!"); // ✅ returns 500
        }
    }
}
