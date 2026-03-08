package com.example.hotels.service.mapper;

import com.example.hotels.controller.model.HotelShortResponseDto;
import com.example.hotels.entity.Hotel;

public interface HotelShortResponseMapper {
    HotelShortResponseDto toDto(Hotel hotel);
}
