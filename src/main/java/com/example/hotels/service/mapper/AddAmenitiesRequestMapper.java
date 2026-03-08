package com.example.hotels.service.mapper;

import com.example.hotels.controller.model.AddAmenitiesRequestDto;
import com.example.hotels.entity.Amenity;

import java.util.List;

public interface AddAmenitiesRequestMapper {
    List<Amenity> toEntityList(AddAmenitiesRequestDto request);
}
