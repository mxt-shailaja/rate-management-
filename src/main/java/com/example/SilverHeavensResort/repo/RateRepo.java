package com.example.SilverHeavensResort.repo;

import com.example.SilverHeavensResort.entity.Rates;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface RateRepo extends JpaRepository<Rates, Long> {

    List<Rates> findByBungalowIdOrderByStayDateFrom(Long bungalowId);

    List<Rates> findByBungalowIdAndBookDateToIsNullOrderByStayDateFrom(Long bungalowId);

    List<Rates> findByBungalowIdAndBookDateToIsNullAndStayDateToGreaterThanEqualAndStayDateFromLessThanEqual(
            Long bungalowId, LocalDate stayFrom, LocalDate stayTo);
}
