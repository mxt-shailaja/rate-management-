package com.example.SilverHeavensResort.service;

import com.example.SilverHeavensResort.entity.Rates;
import com.example.SilverHeavensResort.repo.RateRepo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

/**
 * ✅ Unit tests for PriceService.calculatePrice()
 */
class PriceServiceCreateTest {

    @InjectMocks
    private PriceService priceService;

    @Mock
    private RateRepo rateRepo;

    private Rates activeRateJan;
    private Rates closedRateFeb;
    private Rates activeRateMar;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);

        // Active January Rate (BookDateTo = null)
        activeRateJan = new Rates();
        activeRateJan.setBungalowId(101L);
        activeRateJan.setStayDateFrom(LocalDate.of(2025, 1, 1));
        activeRateJan.setStayDateTo(LocalDate.of(2025, 1, 31));
        activeRateJan.setBookDateFrom(LocalDate.of(2024, 12, 1));
        activeRateJan.setBookDateTo(null);
        activeRateJan.setValue(3100);
        activeRateJan.setNights(31); // ₹100 per night

        // Closed February Rate
        closedRateFeb = new Rates();
        closedRateFeb.setBungalowId(101L);
        closedRateFeb.setStayDateFrom(LocalDate.of(2025, 2, 1));
        closedRateFeb.setStayDateTo(LocalDate.of(2025, 2, 28));
        closedRateFeb.setBookDateFrom(LocalDate.of(2024, 12, 15));
        closedRateFeb.setBookDateTo(LocalDate.of(2025, 1, 31)); // expired
        closedRateFeb.setValue(2800);
        closedRateFeb.setNights(28); // ₹100 per night

        // Active March Rate
        activeRateMar = new Rates();
        activeRateMar.setBungalowId(101L);
        activeRateMar.setStayDateFrom(LocalDate.of(2025, 3, 1));
        activeRateMar.setStayDateTo(LocalDate.of(2025, 3, 31));
        activeRateMar.setBookDateFrom(LocalDate.of(2025, 1, 15));
        activeRateMar.setBookDateTo(null);
        activeRateMar.setValue(3100);
        activeRateMar.setNights(31); // ₹100 per night
    }

    // --------------------------------------------------------------------
    // ✅ Scenario 1: Basic price calculation using active rate
    // --------------------------------------------------------------------
    @Test
    void testCalculatePrice_SimpleActiveRate() {
        when(rateRepo.findByBungalowIdOrderByStayDateFrom(101L))
                .thenReturn(List.of(activeRateJan));

        LocalDate arrival = LocalDate.of(2025, 1, 10);
        LocalDate departure = LocalDate.of(2025, 1, 15); // 5 nights
        LocalDate bookingDate = LocalDate.of(2024, 12, 20);

        double total = priceService.calculatePrice(101L, arrival, departure, bookingDate);

        assertEquals(500.0, total);
    }

    // --------------------------------------------------------------------
    // ✅ Scenario 2: Uses closed rate when booking date fits closed range
    // --------------------------------------------------------------------
    @Test
    void testCalculatePrice_UsesClosedRate() {
        when(rateRepo.findByBungalowIdOrderByStayDateFrom(101L))
                .thenReturn(List.of(activeRateJan, closedRateFeb));

        LocalDate arrival = LocalDate.of(2025, 2, 10);
        LocalDate departure = LocalDate.of(2025, 2, 13); // 3 nights
        LocalDate bookingDate = LocalDate.of(2025, 1, 20);

        double total = priceService.calculatePrice(101L, arrival, departure, bookingDate);

        assertEquals(300.0, total); // closed rate applies
    }

    // --------------------------------------------------------------------
    // ✅ Scenario 3: Booking date AFTER closed window → active rate applies
    // --------------------------------------------------------------------
    @Test
    void testCalculatePrice_ClosedRateIgnored_BecauseBookingTooLate() {
        when(rateRepo.findByBungalowIdOrderByStayDateFrom(101L))
                .thenReturn(List.of(closedRateFeb, activeRateMar));

        LocalDate arrival = LocalDate.of(2025, 2, 10);
        LocalDate departure = LocalDate.of(2025, 2, 13);
        LocalDate bookingDate = LocalDate.of(2025, 3, 1); // closed expired

        double total = priceService.calculatePrice(101L, arrival, departure, bookingDate);

        assertEquals(300.0, total); // uses March active
    }

    // --------------------------------------------------------------------
    // ✅ Scenario 4: Throws exception when no matching rate exists
    // --------------------------------------------------------------------
    @Test
    void testCalculatePrice_NoMatchingRate() {
        when(rateRepo.findByBungalowIdOrderByStayDateFrom(101L))
                .thenReturn(List.of(activeRateJan));

        LocalDate arrival = LocalDate.of(2025, 4, 1);
        LocalDate departure = LocalDate.of(2025, 4, 3);

        RuntimeException ex = assertThrows(RuntimeException.class, () ->
                priceService.calculatePrice(101L, arrival, departure, LocalDate.now())
        );

        assertTrue(ex.getMessage().contains("No rate found"));
    }

    // --------------------------------------------------------------------
    // ✅ Scenario 5: Invalid date range (arrival >= departure)
    // --------------------------------------------------------------------
    @Test
    void testCalculatePrice_InvalidDateRange() {
        LocalDate arrival = LocalDate.of(2025, 3, 5);
        LocalDate departure = LocalDate.of(2025, 3, 1);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
                priceService.calculatePrice(101L, arrival, departure, LocalDate.now())
        );

        assertEquals("Arrival date must be before departure date", ex.getMessage());
    }

    // --------------------------------------------------------------------
    // ✅ Scenario 6: Stay crosses two active periods (JAN → MAR)
    // --------------------------------------------------------------------
    @Test
    void testCalculatePrice_CrossesTwoActiveRates() {
        when(rateRepo.findByBungalowIdOrderByStayDateFrom(101L))
                .thenReturn(List.of(activeRateJan, activeRateMar));

        LocalDate arrival = LocalDate.of(2025, 1, 30);
        LocalDate departure = LocalDate.of(2025, 3, 2);

        double total = priceService.calculatePrice(101L, arrival, departure, LocalDate.of(2024, 12, 20));

        assertEquals(300.0, total); // Jan 30,31 + Mar 1
    }

    // --------------------------------------------------------------------
    // ✅ Scenario 7: Closed rate then active rate (FEB → MAR)
    // --------------------------------------------------------------------
    @Test
    void testCalculatePrice_ClosedThenActive() {
        when(rateRepo.findByBungalowIdOrderByStayDateFrom(101L))
                .thenReturn(List.of(closedRateFeb, activeRateMar));

        LocalDate arrival = LocalDate.of(2025, 2, 27);
        LocalDate departure = LocalDate.of(2025, 3, 2);

        double total = priceService.calculatePrice(101L, arrival, departure, LocalDate.of(2025, 1, 15));

        assertEquals(300.0, total); // Feb 27,28 + Mar 1
    }

    // --------------------------------------------------------------------
    // ✅ Scenario 8: Booking BEFORE rate's bookDateFrom should still use active
    // --------------------------------------------------------------------
    @Test
    void testCalculatePrice_BookingBeforeBookDateFrom() {
        when(rateRepo.findByBungalowIdOrderByStayDateFrom(101L))
                .thenReturn(List.of(activeRateMar));

        LocalDate arrival = LocalDate.of(2025, 3, 5);
        LocalDate departure = LocalDate.of(2025, 3, 8);

        double total = priceService.calculatePrice(101L, arrival, departure, LocalDate.of(2024, 10, 1));

        assertEquals(300.0, total);
    }

    // --------------------------------------------------------------------
    // ✅ Scenario 9 + 10: Booking exactly equals boundary (bookDateFrom)
    // --------------------------------------------------------------------
    @Test
    void testCalculatePrice_BookingDateOnBoundary() {
        when(rateRepo.findByBungalowIdOrderByStayDateFrom(101L))
                .thenReturn(List.of(closedRateFeb));

        LocalDate arrival = LocalDate.of(2025, 2, 1);
        LocalDate departure = LocalDate.of(2025, 2, 3);
        LocalDate bookingDate = LocalDate.of(2024, 12, 15); // equals bookDateFrom

        double total = priceService.calculatePrice(101L, arrival, departure, bookingDate);

        assertEquals(200.0, total);
    }
}
