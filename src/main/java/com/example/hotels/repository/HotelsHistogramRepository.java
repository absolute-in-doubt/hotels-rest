package com.example.hotels.repository;

import com.example.hotels.enums.HistogramParameter;

import java.util.Map;

public interface HotelsHistogramRepository {
    Map<String, Long> getHistogram(HistogramParameter field);
}
