package com.example.hotels.repository.impl;

import com.example.hotels.entity.Hotel;
import com.example.hotels.enums.HistogramParameter;
import com.example.hotels.repository.HistogramCalculationStrategy;
import com.example.hotels.repository.HotelsHistogramRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Query;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Root;
import org.springframework.stereotype.Repository;

import java.util.Map;
import java.util.stream.Collectors;

@Repository
public class HotelHistogramRepositoryImpl implements HotelsHistogramRepository {

    @PersistenceContext
    private EntityManager em;

    private static final Map<HistogramParameter, HistogramCalculationStrategy> STRATEGIES = Map.of(
            HistogramParameter.BRAND, new SimpleFieldHistogramCalculationStrategy(HistogramParameter.BRAND),
            HistogramParameter.CITY, new SimpleFieldHistogramCalculationStrategy(HistogramParameter.CITY),
            HistogramParameter.COUNTRY, new SimpleFieldHistogramCalculationStrategy(HistogramParameter.COUNTRY),
            HistogramParameter.AMENITIES, new AmenitiesHistogramCalculationStrategy()
    );

    public Map<String, Long> getHistogram(HistogramParameter parameter) {
        return STRATEGIES.get(parameter).calculate(em);
    }
}
