package com.example.hotels.enums;

public enum HistogramParameter {
    BRAND,
    CITY,
    COUNTRY,
    AMENITIES;

    public String toString(){
        return this.name().toLowerCase();
    }
}
