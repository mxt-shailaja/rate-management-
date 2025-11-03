package com.example.SilverHeavensResort.utils;

import com.example.SilverHeavensResort.entity.Rates;
import java.time.LocalDate;
import java.util.List;

public class RateValidator {

    public static void validateNewRate(Rates newRate, List<Rates> existingRates) {
        LocalDate newFrom = newRate.getStayDateFrom();
        LocalDate newTo = newRate.getStayDateTo();

        if (newFrom.isAfter(newTo)) {
            throw new IllegalArgumentException("StayDateFrom cannot be after StayDateTo");
        }

        for (Rates rate : existingRates) {
            if (rate.getBookDateTo() == null) { // only active ones
                boolean overlaps = !(newTo.isBefore(rate.getStayDateFrom()) || newFrom.isAfter(rate.getStayDateTo()));
                if (overlaps && rate.getValue() == newRate.getValue()) {
                    throw new RuntimeException("Duplicate active rate for same date range and value");
                }
            }
        }
    }
}
