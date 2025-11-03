package com.example.SilverHeavensResort.dto;

import lombok.Data;
import java.time.LocalDate;

@Data
public class PriceRequest {
    private Long bungalowId;
    private LocalDate arrival;
    private LocalDate departure;
    private LocalDate bookingDate;
}
