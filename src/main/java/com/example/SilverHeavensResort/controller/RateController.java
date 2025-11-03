package com.example.SilverHeavensResort.controller;

import com.example.SilverHeavensResort.entity.Rates;
import com.example.SilverHeavensResort.service.RateService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

/**
 * REST Controller for managing Rates.
 * <p>
 * Provides endpoints for CRUD operations, import/export to Excel,
 * and dynamic price calculation.
 */
@RestController
@RequestMapping("/rates")
@CrossOrigin(origins = "*") // allow from frontend during development
public class RateController {

    @Autowired
    private RateService rateService;

    // ----------------------- GET ALL RATES -----------------------

    @GetMapping
    public List<Rates> getAllRates() {
        return rateService.getAllRates();
    }

    // ----------------------- GET RATE BY ID -----------------------

    @GetMapping("/{id}")
    public Rates getRateById(@PathVariable Long id) {
        return rateService.getRateById(id);
    }

    // ----------------------- GET BY BUNGALOW -----------------------

    @GetMapping("/bungalow/{bungalowId}")
    public List<Rates> getRatesByBungalow(@PathVariable Long bungalowId) {
        return rateService.getRatesByBungalowId(bungalowId);
    }

    // ----------------------- CREATE RATE -----------------------

    @PostMapping
    public Rates createRate(@RequestBody Rates rate) {
        return rateService.createRate(rate);
    }

    // ----------------------- UPDATE RATE -----------------------

    @PutMapping("/{id}")
    public Rates updateRate(@PathVariable Long id, @RequestBody Rates rate) {
        return rateService.updateRate(id, rate);
    }

    // ----------------------- CLOSE RATE -----------------------

    @PatchMapping("/{id}/close")
    public ResponseEntity<String> closeRate(@PathVariable Long id,
                                            @RequestParam("date") String date) {
        LocalDate closingDate = LocalDate.parse(date);
        rateService.closeRate(id, closingDate);
        return ResponseEntity.ok("Rate closed successfully on " + date);
    }

    // ----------------------- DELETE RATE -----------------------

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteRate(@PathVariable Long id) {
        rateService.deleteRate(id);
        return ResponseEntity.ok("Rate deleted successfully");
    }


}
