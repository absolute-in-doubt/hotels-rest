package com.example.hotels.util;

import com.example.hotels.enums.HistogramParameter;

import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;

@Component
public class HistogramParameterConverter implements Converter<String, HistogramParameter> {
    @Override
    public HistogramParameter convert(String source) {
        return HistogramParameter.valueOf(source.toUpperCase());
    }

}