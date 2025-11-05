package com.example.SilverHeavensResort.controller;

import com.example.SilverHeavensResort.entity.Rates;
import com.example.SilverHeavensResort.service.RateService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/rates")
@CrossOrigin(origins = "*")
public class RateController {

    @Autowired
    private RateService rateService;

    // ----------------------- GET ALL RATES -----------------------
    @GetMapping
    public ResponseEntity<?> getAllRates() {
        List<Rates> list = rateService.getAllRates();
        return ResponseEntity.ok(list);
    }

    // ----------------------- GET RATE BY ID -----------------------
    @GetMapping("/{id}")
    public ResponseEntity<?> getRateById(@PathVariable Long id) {
        try {
            Rates rate = rateService.getRateById(id);
            return ResponseEntity.ok(rate);
        } catch (RuntimeException ex) {
            return ResponseEntity.status(404).body(ex.getMessage());
        }
    }

    // ----------------------- GET BY BUNGALOW -----------------------
    @GetMapping("/bungalow/{bungalowId}")
    public ResponseEntity<?> getRatesByBungalow(@PathVariable Long bungalowId) {
        List<Rates> list = rateService.getRatesByBungalowId(bungalowId);
        return ResponseEntity.ok(list);
    }

    // ----------------------- CREATE RATE -----------------------
    @PostMapping
    public ResponseEntity<?> createRate(@RequestBody Rates rate) {
        try {
            Rates created = rateService.createRate(rate);
            return ResponseEntity.status(201).body(created); // 201 CREATED
        } catch (RuntimeException ex) {
            return ResponseEntity.badRequest().body(ex.getMessage());
        }
    }

    // ----------------------- UPDATE RATE -----------------------
    @PutMapping("/{id}")
    public ResponseEntity<?> updateRate(@PathVariable Long id, @RequestBody Rates rate) {
        try {
            Rates updated = rateService.updateRate(id, rate);
            return ResponseEntity.ok(updated);
        } catch (RuntimeException ex) {
            return ResponseEntity.status(404).body(ex.getMessage());
        }
    }

    // ----------------------- CLOSE RATE -----------------------
    @PatchMapping("/{id}/close")
    public ResponseEntity<?> closeRate(@PathVariable Long id,
                                       @RequestParam("date") String date) {
        try {
            LocalDate closingDate = LocalDate.parse(date);
            rateService.closeRate(id, closingDate);
            return ResponseEntity.ok("Rate closed successfully on " + date);
        } catch (RuntimeException ex) {
            return ResponseEntity.status(404).body(ex.getMessage());
        }
    }

    // ----------------------- DELETE RATE -----------------------
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteRate(@PathVariable Long id) {
        try {
            rateService.deleteRate(id);
            return ResponseEntity.ok("Rate deleted successfully");
        } catch (RuntimeException ex) {
            return ResponseEntity.status(404).body(ex.getMessage());
        }
    }

}
