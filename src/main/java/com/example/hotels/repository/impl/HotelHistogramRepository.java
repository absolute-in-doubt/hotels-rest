package com.example.hotels.repository.impl;

import com.example.hotels.entity.Hotel;
import com.example.hotels.enums.HistogramParameter;
import com.example.hotels.repository.HotelsHistogramRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Root;
import org.springframework.stereotype.Repository;

import java.util.Map;
import java.util.stream.Collectors;

@Repository
public class HotelHistogramRepository implements HotelsHistogramRepository {

    @PersistenceContext
    private EntityManager em;

    public Map<String, Long> getHistogram(HistogramParameter parameter) {
        CriteriaBuilder cb = em.getCriteriaBuilder();
        CriteriaQuery<Object[]> query = cb.createQuery(Object[].class);
        Root<Hotel> root = query.from(Hotel.class);

        Expression<?> groupByField = getFieldExpression(root, parameter);

        query.multiselect(groupByField, cb.count(root))
                .groupBy(groupByField);

        return em.createQuery(query).getResultList().stream()
                .collect(Collectors.toMap(
                        arr -> String.valueOf(arr[0]),
                        arr -> (Long) arr[1]
                ));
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
