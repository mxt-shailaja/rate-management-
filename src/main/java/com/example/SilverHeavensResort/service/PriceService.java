package com.example.SilverHeavensResort.service;

import com.example.SilverHeavensResort.entity.Rates;
import com.example.SilverHeavensResort.repo.RateRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class PriceService {

    @Autowired
    private RateRepo rateRepo;

    /**
     * Calculates total price for a given stay and booking date.
     *
     * For each night between arrival and departure:
     * - Finds a rate whose stay date range includes that night.
     * - Ensures the rate is valid for the given booking date.
     * - Adds its nightly value (rate.value / rate.nights) to total.
     *
     * If no rate matches for any date, an exception is thrown.
     */
    public double calculatePrice(Long bungalowId, LocalDate arrival, LocalDate departure, LocalDate bookingDate) {

        if (!arrival.isBefore(departure)) {
            throw new IllegalArgumentException("Arrival must be before departure date");
        }
        if (bungalowId == null || arrival == null || departure == null || bookingDate == null) {
            throw new IllegalArgumentException("Parameters cannot be null");
        }

        if (!arrival.isBefore(departure)) {
            throw new IllegalArgumentException("Arrival date must be before departure date");
        }

        LocalDate current = arrival;
        double totalPrice = 0.0;

        while (current.isBefore(departure)) {

            Rates rate = rateRepo.findApplicableRate(bungalowId, current, bookingDate);

            if (rate == null) {
                throw new RuntimeException("No rate found for date: " + current);
            }

            totalPrice += rate.getValue(); // ✅ value already normalized per night
            current = current.plusDays(1);
        }

        return totalPrice;
    }

}
