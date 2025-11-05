package com.example.SilverHeavensResort.repo;

import com.example.SilverHeavensResort.entity.Rates;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface RateRepo extends JpaRepository<Rates, Long> {

    List<Rates> findByBungalowIdOrderByStayDateFrom(Long bungalowId);

    List<Rates> findByBungalowIdAndBookDateToIsNullOrderByStayDateFrom(Long bungalowId);

    List<Rates> findByBungalowIdAndBookDateToIsNullAndStayDateToGreaterThanEqualAndStayDateFromLessThanEqual(
            Long bungalowId, LocalDate stayFrom, LocalDate stayTo);

    @Query("""
    SELECT r FROM Rates r
    WHERE r.bungalowId = :bungalowId
      AND :stayDate BETWEEN r.stayDateFrom AND r.stayDateTo
      AND r.bookDateFrom <= :bookingDate
      AND (r.bookDateTo IS NULL OR :bookingDate <= r.bookDateTo)
    ORDER BY r.stayDateFrom DESC
    LIMIT 1
""")
    Rates findApplicableRate(Long bungalowId, LocalDate stayDate, LocalDate bookingDate);

}
