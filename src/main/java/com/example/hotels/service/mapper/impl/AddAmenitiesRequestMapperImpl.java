package com.example.hotels.service.mapper.impl;

import com.example.hotels.controller.model.AddAmenitiesRequestDto;
import com.example.hotels.entity.Amenity;
import com.example.hotels.service.mapper.AddAmenitiesRequestMapper;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class AddAmenitiesRequestMapperImpl implements AddAmenitiesRequestMapper {
    @Override
    public List<Amenity> toEntityList(AddAmenitiesRequestDto request) {
        return request.getAmenityNames().stream()
                .map(name -> Amenity.builder()
                        .name(name).build())
                .toList();
    }
}
