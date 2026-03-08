package com.example.hotels.service;

import com.example.hotels.controller.model.HotelShortResponseDto;
import com.example.hotels.entity.Hotel;
import com.example.hotels.enums.HistogramParameter;
import com.example.hotels.repository.AmenitiesRepository;
import com.example.hotels.repository.HotelsHistogramRepository;
import com.example.hotels.repository.HotelsRepository;
import com.example.hotels.service.mapper.HotelShortResponseMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class HotelsService {


    private final HotelShortResponseMapper hotelShortResponseMapper;
    private final HotelsRepository hotelsRepository;
    private final HotelsHistogramRepository hotelsHistogramRepository;
    private final AmenitiesRepository amenitiesRepository;

    public List<HotelShortResponseDto> getWorkouts(){
        List<Hotel> hotels = hotelsRepository.findAll();
        return hotels.stream()
                .map(hotelShortResponseMapper::toDto)
                .toList();
    }




    public Map<String, Long> getHistogram(HistogramParameter parameter) {
        return parameter == HistogramParameter.AMENITIES
                ? amenitiesRepository.getHistogram()
                : hotelsHistogramRepository.getHistogram(parameter);
    }

}
