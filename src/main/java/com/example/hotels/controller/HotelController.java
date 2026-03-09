package com.example.hotels.controller;

import com.example.hotels.controller.model.AddAmenitiesRequestDto;
import com.example.hotels.controller.model.HotelDto;
import com.example.hotels.controller.model.HotelShortResponseDto;
import com.example.hotels.enums.HistogramParameter;
import com.example.hotels.exception.HotelNotFoundException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;
import java.util.Map;

public interface HotelController {
    ResponseEntity<List<HotelShortResponseDto>> getHotelsShort();

    ResponseEntity<List<HotelDto>> getHotels();

    ResponseEntity<HotelDto> getHotel(Long id) throws HotelNotFoundException;

    ResponseEntity<HotelShortResponseDto> saveHotel(HotelDto hotelDto);

    ResponseEntity<Void> addAmenities(Long userId, AddAmenitiesRequestDto request)
            throws HotelNotFoundException;

    ResponseEntity<Map<String, Long>> getHistogram(@PathVariable("param") HistogramParameter param);
}
