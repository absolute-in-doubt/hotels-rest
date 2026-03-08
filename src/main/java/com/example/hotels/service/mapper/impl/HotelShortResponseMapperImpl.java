package com.example.hotels.service.mapper.impl;

import com.example.hotels.controller.model.HotelShortResponseDto;
import com.example.hotels.entity.Address;
import com.example.hotels.entity.Hotel;
import com.example.hotels.service.mapper.HotelShortResponseMapper;
import org.springframework.stereotype.Component;

@Component
public class HotelShortResponseMapperImpl implements HotelShortResponseMapper {
    @Override
    public HotelShortResponseDto toDto(Hotel hotel) {
        Address address = hotel.getAddress();
        String  addrString = new StringBuilder()
                .append(address.getHouseNumber())
                .append(", ")
                .append(address.getStreet())
                .append(", ")
                .append(address.getCity())
                .append(", ")
                .append(address.getPostCode())
                .append(", ")
                .append(address.getCountry())
                .toString();

        return HotelShortResponseDto.builder()
                .id(hotel.getId())
                .name(hotel.getName())
                .description(hotel.getDescription())
                .address(addrString)
                .phone(hotel.getContacts().getPhone())
                .build();
    }
}
