package com.example.SilverHeavensResort.utils;

import com.example.SilverHeavensResort.entity.Rates;
import com.example.SilverHeavensResort.repo.RateRepo;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Component
public class RateUtils {

    private final RateRepo rateRepository;

    public RateUtils(RateRepo rateRepository) {
        this.rateRepository = rateRepository;
    }

    /**
     * Splits existing overlapping active rate records into separate segments
     * to accommodate a newly inserted rate.
     */
    public void splitOverlappingRates(Rates newRate) {
        LocalDate newFrom = newRate.getStayDateFrom();
        LocalDate newTo = newRate.getStayDateTo();

        List<Rates> overlappingRates =
                rateRepository.findByBungalowIdAndBookDateToIsNullAndStayDateToGreaterThanEqualAndStayDateFromLessThanEqual(
                        newRate.getBungalowId(), newFrom, newTo);

        for (Rates oldRate : overlappingRates) {
            LocalDate oldFrom = oldRate.getStayDateFrom();
            LocalDate oldTo = oldRate.getStayDateTo();

            // Close old rate by shifting its booking window
            oldRate.setBookDateTo(newRate.getBookDateFrom());
            rateRepository.save(oldRate);

            // Before segment
            if (oldFrom.isBefore(newFrom)) {
                Rates before = cloneRate(oldRate);
                before.setStayDateFrom(oldFrom);
                before.setStayDateTo(newFrom.minusDays(1));
                before.setBookDateFrom(newRate.getBookDateFrom());
                before.setBookDateTo(null);
                before.setId(null);
                rateRepository.save(before);
            }

            // After segment
            if (oldTo.isAfter(newTo)) {
                Rates after = cloneRate(oldRate);
                after.setStayDateFrom(newTo.plusDays(1));
                after.setStayDateTo(oldTo);
                after.setBookDateFrom(newRate.getBookDateFrom());
                after.setBookDateTo(null);
                after.setId(null);
                rateRepository.save(after);
            }

            // Clean up invalid records
            if (oldRate.getBookDateFrom() != null && oldRate.getBookDateTo() != null &&
                    oldRate.getBookDateFrom().isAfter(oldRate.getBookDateTo())) {
                rateRepository.delete(oldRate);
            }

            // ✅ 4️⃣ Adjust and save the new rate correctly
            newRate.setStayDateFrom(newFrom);
            newRate.setStayDateTo(newTo);
            newRate.setBookDateFrom(newRate.getBookDateFrom());
            newRate.setBookDateTo(null);
            rateRepository.save(newRate);
        }
    }

    /**
     * Merges adjacent active pricing rules into larger continuous ranges
     * when both value and booking condition compatibility allow it.
     */
    @Transactional
    public void mergeAdjacentRates(Long bungalowId) {
        List<Rates> activeRates = rateRepository
                .findByBungalowIdAndBookDateToIsNullOrderByStayDateFrom(bungalowId);

        if (activeRates.size() < 2) return;

        for (int i = 0; i < activeRates.size() - 1; i++) {
            Rates current = activeRates.get(i);
            Rates next = activeRates.get(i + 1);

            boolean sameValue = Double.compare(current.getValue(), next.getValue()) == 0;
            boolean continuous = current.getStayDateTo().plusDays(1).equals(next.getStayDateFrom());

            if (sameValue && continuous) {
                // Step 1: Close current rate
                current.setBookDateTo(next.getBookDateFrom());
                rateRepository.save(current);

                // Step 2: Create merged rate
                Rates merged = new Rates();
                merged.setBungalowId(current.getBungalowId());
                merged.setStayDateFrom(current.getStayDateFrom());
                merged.setStayDateTo(next.getStayDateTo());
                merged.setValue(current.getValue());
                merged.setNights(1);
                merged.setBookDateFrom(next.getBookDateFrom());
                merged.setBookDateTo(null);

                rateRepository.save(merged);

                // Step 3: Remove redundant rate
                rateRepository.delete(next);
            }
        }
    }

    /**
     * Normalizes multi-night pricing into a single-night pricing model.
     */
    public void normalizeRate(Rates rate) {
        if (rate.getNights() > 1) {
            double perNightValue = rate.getValue() / rate.getNights();
            rate.setNights(1);
            rate.setValue(perNightValue);
        }
    }

    /**
     * Clones key rate attributes (used for before/after split creation).
     */
    private Rates cloneRate(Rates source) {
        Rates r = new Rates();
        r.setBungalowId(source.getBungalowId());
        r.setValue(source.getValue());
        r.setNights(source.getNights());
        return r;
    }

    /**
     * Soft deletes a rate by closing its booking availability.
     */
    public void closeRate(Long rateId, LocalDate dated) {
        Rates rate = rateRepository.findById(rateId)
                .orElseThrow(() -> new RuntimeException("Rate not found"));

        rate.setBookDateTo(dated);
        rateRepository.save(rate);
    }
}
