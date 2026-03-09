package com.example.hotels.controller.model;

import com.example.hotels.entity.Address;
import com.example.hotels.entity.Amenity;
import com.example.hotels.entity.ArrivalTime;
import com.example.hotels.entity.Contact;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import jakarta.persistence.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@JsonPropertyOrder(value = {"id", "name", "description", "brand", "address", "contacts", "arrivalTime", "amenities"})
public class HotelDto {
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private Long id;
    @NotBlank
    private String name;
    private String description;
    @NotBlank
    private String brand;

    @NotNull
    @Valid
    private Contact contacts;

    @NotNull
    @Valid
    private Address address;

    @NotNull
    @Valid
    private ArrivalTime arrivalTime;

    private List<Amenity> amenities;
}
