package com.example.hotels.controller.model;

import com.example.hotels.entity.Address;
import com.example.hotels.entity.Amenity;
import com.example.hotels.entity.ArrivalTime;
import com.example.hotels.entity.Contact;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import jakarta.persistence.*;
import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@JsonPropertyOrder(value = {"id", "name", "description", "brand", "address", "contacts", "arrivalTime", "amenities"})
public class HotelDto {
    private Long id;
    private String name;
    private String description;
    private String brand;

    private Contact contacts;

    private Address address;

    private ArrivalTime arrivalTime;

    private List<Amenity> amenities;
}
