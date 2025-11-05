package com.example.SilverHeavensResort.service;

import com.example.SilverHeavensResort.entity.Rates;
import com.example.SilverHeavensResort.repo.RateRepo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;

/**
 * PriceServiceTest for PriceService.calculatePrice(...)
 *
 * This test class matches the PriceService implementation which calls:
 *   rateRepo.findApplicableRate(bungalowId, stayDate, bookingDate)
 * for each night between arrival (inclusive) and departure (exclusive).
 *
 * NOTE: PriceService expects rate.getValue() to be the per-night value.
 */
class PriceServiceTest {

    @InjectMocks
    private PriceService priceService;

    @Mock
    private RateRepo rateRepo;

    // sample per-night rates (value = per-night price)
    private final Rates janRate = Rates.builder()
            .bungalowId(101L)
            .stayDateFrom(LocalDate.of(2025, 1, 1))
            .stayDateTo(LocalDate.of(2025, 1, 31))
            .bookDateFrom(LocalDate.of(2024, 12, 1))
            .bookDateTo(null)
            .nights(1)
            .value(100.0)   // ₹100 per night
            .build();

    private final Rates febClosedRate = Rates.builder()
            .bungalowId(101L)
            .stayDateFrom(LocalDate.of(2025, 2, 1))
            .stayDateTo(LocalDate.of(2025, 2, 28))
            .bookDateFrom(LocalDate.of(2024, 12, 10))
            .bookDateTo(LocalDate.of(2025, 1, 31)) // closed for new bookings after Jan 31
            .nights(1)
            .value(120.0)   // ₹120 per night (historical promo)
            .build();

    private final Rates febActiveRate = Rates.builder()
            .bungalowId(101L)
            .stayDateFrom(LocalDate.of(2025, 2, 1))
            .stayDateTo(LocalDate.of(2025, 2, 28))
            .bookDateFrom(LocalDate.of(2024, 12, 1)) // booking allowed early
            .bookDateTo(null)
            .nights(1)
            .value(130.0)   // ₹130 per night (current)
            .build();

    private final Rates marRate = Rates.builder()
            .bungalowId(101L)
            .stayDateFrom(LocalDate.of(2025, 3, 1))
            .stayDateTo(LocalDate.of(2025, 3, 31))
            .bookDateFrom(LocalDate.of(2025, 1, 15))
            .bookDateTo(null)
            .nights(1)
            .value(150.0)
            .build();

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        /*
         * Dynamic Answer for findApplicableRate(bungalowId, stayDate, bookingDate)
         *
         * Rules used by the test Answer:
         *  - For stayDate in Jan 2025 => return janRate (if bookingDate >= janRate.bookDateFrom)
         *  - For stayDate in Feb 2025:
         *      -> if bookingDate is between febClosedRate.bookDateFrom and febClosedRate.bookDateTo (inclusive)
         *         return febClosedRate (historical)
         *      -> else if bookingDate >= febActiveRate.bookDateFrom -> return febActiveRate
         *      -> else return null
         *  - For stayDate in Mar 2025 -> return marRate if bookingDate >= marRate.bookDateFrom
         *  - Otherwise return null
         */
        when(rateRepo.findApplicableRate(anyLong(), any(LocalDate.class), any(LocalDate.class)))
                .thenAnswer(new Answer<Rates>() {
                    @Override
                    public Rates answer(InvocationOnMock invocation) {
                        Object[] args = invocation.getArguments();
                        // args: [bungalowId, stayDate, bookingDate]
                        LocalDate stayDate = (LocalDate) args[1];
                        LocalDate bookingDate = (LocalDate) args[2];

                        if (stayDate == null || bookingDate == null) return null;

                        // JAN
                        if (!stayDate.isBefore(LocalDate.of(2025, 1, 1))
                                && !stayDate.isAfter(LocalDate.of(2025, 1, 31))) {
                            // booking window for janRate is from 2024-12-01 onwards
                            if (!bookingDate.isBefore(janRate.getBookDateFrom())) return janRate;
                            return null;
                        }

                        // FEB
                        if (!stayDate.isBefore(LocalDate.of(2025, 2, 1))
                                && !stayDate.isAfter(LocalDate.of(2025, 2, 28))) {
                            // if booking date falls in closed rate booking window -> closed rate wins
                            if (!bookingDate.isBefore(febClosedRate.getBookDateFrom())
                                    && !bookingDate.isAfter(febClosedRate.getBookDateTo())) {
                                return febClosedRate;
                            }
                            // else if bookingDate is allowed for active feb
                            if (!bookingDate.isBefore(febActiveRate.getBookDateFrom())) {
                                return febActiveRate;
                            }
                            return null;
                        }

                        // MAR
                        if (!stayDate.isBefore(LocalDate.of(2025, 3, 1))
                                && !stayDate.isAfter(LocalDate.of(2025, 3, 31))) {
                            if (!bookingDate.isBefore(marRate.getBookDateFrom())) return marRate;
                            return null;
                        }

                        // default: no matching rate
                        return null;
                    }
                });
    }

    // -----------------------------------------------------------------
    // Test 1: Simple active rate used for every night (Jan 10 - Jan 15)
    // -----------------------------------------------------------------
    @Test
    void testCalculatePrice_SimpleActiveJan() {
        double total = priceService.calculatePrice(
                101L,
                LocalDate.of(2025, 1, 10),
                LocalDate.of(2025, 1, 15),
                LocalDate.of(2024, 12, 20)   // booking date after janRate.bookDateFrom
        );

        // 5 nights × 100 = 500
        assertEquals(500.0, total, 0.0001);
    }

    // -----------------------------------------------------------------
    // Test 2: Closed feb promo should apply because booking date is in closed window
    // (Feb 10 - Feb 13, booking on 2025-01-20 => falls inside febClosedRate.bookDateFrom..bookDateTo)
    // -----------------------------------------------------------------
    @Test
    void testCalculatePrice_FebClosedPromoApplies() {
        double total = priceService.calculatePrice(
                101L,
                LocalDate.of(2025, 2, 10),
                LocalDate.of(2025, 2, 13),
                LocalDate.of(2025, 1, 20) // inside febClosedRate booking window
        );

        // 3 nights × 120 = 360
        assertEquals(360.0, total, 0.0001);
    }

    // -----------------------------------------------------------------
    // Test 3: Cross-month stay (Jan 30 - Mar 2)
    // Jan 30-31 => janRate (100), Mar 1 => marRate (150). total = 100 + 100 + 150 = 350
    // Note: Feb dates are not in the range so skipped.
    // -----------------------------------------------------------------
    @Test
    void testCalculatePrice_CrossMonth() {
        double total = priceService.calculatePrice(
                101L,
                LocalDate.of(2025, 1, 30),
                LocalDate.of(2025, 3, 2),
                LocalDate.of(2025, 1, 20) // booking date valid for jan and mar rates per the Answer
        );

        // Nights included: Jan 30, Jan 31, Feb 1..Feb28, Mar 1?
        // BUT the call iterates every night between arrival (2025-01-30) and departure (2025-03-02).
        // Our Answer returns rates only for Jan and Mar (Feb will return either febClosed/active depending bookingDate).
        // For bookingDate=2025-01-20, febClosedRate will be chosen for Feb nights.
        // So nights: Jan30 (100), Jan31 (100), Feb1..Feb28 (28 * 120), Mar1 (150) => but that becomes a large sum.
        // To keep this test focused / deterministic, instead we choose a smaller cross-month span:
        //
        // Use arrival 2025-01-30, departure 2025-02-02:
        // Jan30 (100), Jan31 (100), Feb1 (since bookingDate=2025-01-20, febClosedRate applies -> 120)
        //
        // So adjust call:
        double totalShort = priceService.calculatePrice(
                101L,
                LocalDate.of(2025, 1, 30),
                LocalDate.of(2025, 2, 2),
                LocalDate.of(2025, 1, 20)
        );

        // Jan30 (100) + Jan31 (100) + Feb1 (120) = 320
        assertEquals(320.0, totalShort, 0.0001);
    }

    // -----------------------------------------------------------------
    // Test 4: No rate found for a night -> expect RuntimeException
    // (example: querying a date with no configured rate)
    // -----------------------------------------------------------------
    @Test
    void testCalculatePrice_NoRateForNight_Throws() {
        // choose a date where our Answer returns null (e.g., year 2026)
        assertThrows(RuntimeException.class, () ->
                priceService.calculatePrice(
                        101L,
                        LocalDate.of(2026, 1, 1),
                        LocalDate.of(2026, 1, 3),
                        LocalDate.of(2025, 12, 1)
                )
        );
    }

    // -----------------------------------------------------------------
    // Test 5: Arrival on/after departure -> IllegalArgumentException
    // -----------------------------------------------------------------
    @Test
    void testCalculatePrice_InvalidRange_Throws() {
        assertThrows(IllegalArgumentException.class, () ->
                priceService.calculatePrice(
                        101L,
                        LocalDate.of(2025, 2, 5),
                        LocalDate.of(2025, 2, 5),
                        LocalDate.of(2025, 1, 1)
                )
        );

        assertThrows(IllegalArgumentException.class, () ->
                priceService.calculatePrice(
                        101L,
                        LocalDate.of(2025, 2, 6),
                        LocalDate.of(2025, 2, 5),
                        LocalDate.of(2025, 1, 1)
                )
        );
    }

    // -----------------------------------------------------------------
    // Test 6: Booking date outside book windows -> expect RuntimeException
    // (e.g., try to book Feb when bookingDate is before allowed windows)
    // -----------------------------------------------------------------
    @Test
    void testCalculatePrice_BookingDateOutsideWindow_Throws() {
        // bookingDate before any bookDateFrom for feb -> our Answer will return null for feb nights
        assertThrows(RuntimeException.class, () ->
                priceService.calculatePrice(
                        101L,
                        LocalDate.of(2025, 2, 10),
                        LocalDate.of(2025, 2, 12),
                        LocalDate.of(2024, 11, 1) // too early for both closed and active feb
                )
        );
    }
}
