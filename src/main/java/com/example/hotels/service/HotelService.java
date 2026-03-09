package com.example.hotels.service;

import com.example.hotels.controller.model.AddAmenitiesRequestDto;
import com.example.hotels.controller.model.HotelDto;
import com.example.hotels.controller.model.HotelFilter;
import com.example.hotels.controller.model.HotelShortResponseDto;
import com.example.hotels.enums.HistogramParameter;
import com.example.hotels.exception.HotelNotFoundException;

import java.util.List;
import java.util.Map;

public interface HotelService {
    List<HotelShortResponseDto> getHotelsShort();

    List<HotelShortResponseDto> getHotels(HotelFilter hotelFilter);

    HotelDto getHotel(Long id) throws HotelNotFoundException;

    Map<String, Long> getHistogram(HistogramParameter parameter);

    HotelShortResponseDto createHotel(HotelDto hotelDto);

    void addAmenities(Long hotelId, AddAmenitiesRequestDto request) throws HotelNotFoundException;
}
