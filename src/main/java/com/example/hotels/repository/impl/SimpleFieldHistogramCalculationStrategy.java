package com.example.hotels.repository.impl;

import com.example.hotels.entity.Hotel;
import com.example.hotels.enums.HistogramParameter;
import com.example.hotels.repository.HistogramCalculationStrategy;
import jakarta.persistence.EntityManager;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Root;

import java.util.Map;
import java.util.stream.Collectors;

public class SimpleFieldHistogramCalculationStrategy implements HistogramCalculationStrategy {
    private final HistogramParameter histogramField;

    public SimpleFieldHistogramCalculationStrategy(HistogramParameter histogramField) {
        this.histogramField = histogramField;
    }

    @Override
    public Map<String, Long> calculate(EntityManager em) {
        CriteriaBuilder cb = em.getCriteriaBuilder();
        CriteriaQuery<Object[]> query = cb.createQuery(Object[].class);
        Root<Hotel> root = query.from(Hotel.class);

        Expression<?> field = getFieldExpression(root, histogramField);
        query.multiselect(field, cb.count(root)).groupBy(field);

        return em.createQuery(query).getResultList().stream()
                .collect(Collectors.toMap(arr -> String.valueOf(arr[0]), arr -> (Long) arr[1]));
    }

    private static Expression<?> getFieldExpression(Root<Hotel> root, HistogramParameter parameter) {
        return switch (parameter) {
            case HistogramParameter.BRAND -> root.get("brand");
            case HistogramParameter.CITY -> root.get("address").get("city");
            case HistogramParameter.COUNTRY -> root.get("address").get("country");
            default -> throw new IllegalArgumentException("Invalid field: " + parameter);
        };
    }

}
