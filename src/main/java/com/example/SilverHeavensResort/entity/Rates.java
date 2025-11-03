package com.example.SilverHeavensResort.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;


@Entity
@Table(name = "rates")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Rates {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long bungalowId;

    private LocalDate stayDateFrom;
    private LocalDate stayDateTo;

    private int nights;
    private double value;

    private LocalDate bookDateFrom;
    private LocalDate bookDateTo;

    @Override
    public String toString() {
        return "Rates{" +
                "id=" + id +
                ", bungalowId=" + bungalowId +
                ", stayDateFrom=" + stayDateFrom +
                ", stayDateTo=" + stayDateTo +
                ", nights=" + nights +
                ", value=" + value +
                ", bookDateFrom=" + bookDateFrom +
                ", bookDateTo=" + bookDateTo +
                '}';
    }
}
