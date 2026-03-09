package com.example.hotels.repository;

import jakarta.persistence.EntityManager;

import java.util.Map;

public interface HistogramCalculationStrategy {
    Map<String, Long> calculate(EntityManager em);
}
