package com.example.hotels.service.mapper;

import com.example.hotels.controller.model.HotelDto;
import com.example.hotels.entity.Hotel;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring")
public interface HotelMapper {
    HotelDto toDto(Hotel hotel);
    @Mapping(target = "id", ignore = true)
    Hotel toEntity(HotelDto hotelDto);
}
