package com.example.hotels.controller.model;

import com.example.hotels.entity.Address;
import com.example.hotels.entity.Amenity;
import com.example.hotels.entity.ArrivalTime;
import com.example.hotels.entity.Contact;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@Builder
@Schema(description = "Filter criteria for searching hotels")
public class HotelFilter {

    @Schema(description = "Hotel name", example = "DoubleTree by Hilton Minsk")
    private String name;

    @Schema(description = "Country name", example = "Belarus")
    private String country;

    @Schema(description = "City name", example = "Minsk")
    private String city;

    @Schema(description = "Hotel brand", example = "Hilton")
    private String brand;

    @Schema(description = "List of hotel amenities")
    private List<String> amenities;
}
