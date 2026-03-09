package com.example.hotels.repository.impl;

import com.example.hotels.repository.HistogramCalculationStrategy;
import jakarta.persistence.EntityManager;

import java.util.Map;
import java.util.stream.Collectors;

public class AmenitiesHistogramCalculationStrategy implements HistogramCalculationStrategy {
    @Override
    public Map<String, Long> calculate(EntityManager em) {
        return em.createQuery("SELECT a.name, COUNT(h) FROM Hotel h JOIN h.amenities a GROUP BY a.name", Object[].class)
                .getResultList().stream()
                .collect(Collectors.toMap(arr ->
                        (String) arr[0],
                        arr -> (Long) arr[1]
                ));
    }
}
