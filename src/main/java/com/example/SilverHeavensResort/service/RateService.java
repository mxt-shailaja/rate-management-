package com.example.SilverHeavensResort.service;

import com.example.SilverHeavensResort.entity.Rates;
import com.example.SilverHeavensResort.repo.RateRepo;
import com.example.SilverHeavensResort.utils.RateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class RateService {

    @Autowired
    private RateRepo rateRepository;

    @Autowired
    private RateUtils rateUtils;

    /**
     * Creates a new rate with proper normalization, split, and merge handling.
     */
    public Rates createRate(Rates newRate) {
        // ✅ Validate stay date range
        if (newRate.getStayDateFrom().isAfter(newRate.getStayDateTo())) {
            throw new RuntimeException("Stay Date From must be < Stay Date To");
        }

        // Normalize rate
        rateUtils.normalizeRate(newRate);

        // Split overlapping existing rates
        rateUtils.splitOverlappingRates(newRate);

        // Save new rate
        Rates saved = rateRepository.save(newRate);

        // Merge adjacent rates
        rateUtils.mergeAdjacentRates(newRate.getBungalowId());

        return saved;
    }

    /**
     * Updates an existing rate by applying changes and maintaining continuity.
     */
    public Rates updateRate(Long id, Rates updatedRate) {
        Rates existing = rateRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Rate not found"));

        existing.setStayDateFrom(updatedRate.getStayDateFrom());
        existing.setStayDateTo(updatedRate.getStayDateTo());
        existing.setBookDateFrom(updatedRate.getBookDateFrom());
        existing.setBookDateTo(updatedRate.getBookDateTo());
        existing.setValue(updatedRate.getValue());
        existing.setNights(updatedRate.getNights());

        rateUtils.normalizeRate(existing);
        rateUtils.splitOverlappingRates(existing);

        Rates saved = rateRepository.save(existing);
        rateUtils.mergeAdjacentRates(existing.getBungalowId());

        return saved;
    }

    /**
     * Fetches all rates from database (active + closed).
     */
    public List<Rates> getAllRates() {
        return rateRepository.findAll();
    }

    /**
     * Fetches a rate by ID.
     */
    public Rates getRateById(Long id) {
        return rateRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Rate not found with ID: " + id));
    }

    /**
     * Fetches all rates by bungalow ID (active + closed).
     */
    public List<Rates> getRatesByBungalowId(Long bungalowId) {
        return rateRepository.findByBungalowIdOrderByStayDateFrom(bungalowId);
    }

    /**
     * Soft closes a rate by setting bookDateTo.
     */
    public void closeRate(Long rateId, LocalDate dated) {
        rateUtils.closeRate(rateId, dated);
    }

    /**
     * Permanently deletes a rate.
     */
    public void deleteRate(Long id) {
        rateRepository.deleteById(id);
    }

    /**
     * Returns all active (non-closed) rates for a bungalow.
     */
    public List<Rates> getActiveRates(Long bungalowId) {
        return rateRepository.findByBungalowIdAndBookDateToIsNullOrderByStayDateFrom(bungalowId);
    }
}
