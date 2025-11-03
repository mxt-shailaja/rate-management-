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
            throw new IllegalArgumentException("Arrival date must be before departure date");
        }

        // Fetch all rates for bungalow ordered by stay date
        List<Rates> allRates = rateRepo.findByBungalowIdOrderByStayDateFrom(bungalowId);

        // Separate active and closed rates
        List<Rates> closedRates = allRates.stream()
                .filter(r -> r.getBookDateTo() != null)
                .toList();

        List<Rates> activeRates = allRates.stream()
                .filter(r -> r.getBookDateTo() == null)
                .toList();

        LocalDate current = arrival;
        double totalPrice = 0.0;

        while (!current.isEqual(departure)) {
            Rates matchedRate = null;

            // Try closed (historical) rates first
            for (Rates r : closedRates) {
                if (!current.isBefore(r.getStayDateFrom())
                        && !current.isAfter(r.getStayDateTo())
                        && !bookingDate.isBefore(r.getBookDateFrom())
                        && !bookingDate.isAfter(r.getBookDateTo())) {
                    matchedRate = r;
                    break;
                }
            }

            // Try active rates if not found
            if (matchedRate == null) {
                for (Rates r : activeRates) {
                    if (!current.isBefore(r.getStayDateFrom())
                            && !current.isAfter(r.getStayDateTo())
                            && !bookingDate.isBefore(r.getBookDateFrom())) {
                        matchedRate = r;
                        break;
                    }
                }
            }

            if (matchedRate == null) {
                throw new RuntimeException("No rate found for date: " + current);
            }

            double perNight = matchedRate.getValue() / matchedRate.getNights();
            totalPrice += perNight;

            current = current.plusDays(1);
        }

        return totalPrice;
    }
}
