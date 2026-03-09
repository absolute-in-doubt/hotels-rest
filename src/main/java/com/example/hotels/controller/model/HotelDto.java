package com.example.hotels.controller.model;

import com.example.hotels.entity.Address;
import com.example.hotels.entity.Amenity;
import com.example.hotels.entity.ArrivalTime;
import com.example.hotels.entity.Contact;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Hotel information")
public class HotelDto {
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @Schema(description = "Hotel ID", example = "1", accessMode = Schema.AccessMode.READ_ONLY)
    private Long id;
    
    @NotBlank
    @Schema(description = "Hotel name", example = "DoubleTree by Hilton Minsk", requiredMode = Schema.RequiredMode.REQUIRED)
    private String name;
    
    @Schema(description = "Hotel description", example = "The DoubleTree by Hilton Hotel Minsk offers 193 luxurious rooms in the Belorussian capital and stunning views of Minsk city from the hotel's 20th floor ...")
    private String description;
    
    @NotBlank
    @Schema(description = "Hotel brand", example = "Hilton", requiredMode = Schema.RequiredMode.REQUIRED)
    private String brand;

    @NotNull
    @Valid
    @Schema(description = "Hotel address", requiredMode = Schema.RequiredMode.REQUIRED)
    private Address address;

    @NotNull
    @Valid
    @Schema(description = "Hotel contact information", requiredMode = Schema.RequiredMode.REQUIRED)
    private Contact contacts;

    @NotNull
    @Valid
    @Schema(description = "Check-in and check-out times", requiredMode = Schema.RequiredMode.REQUIRED)
    private ArrivalTime arrivalTime;

    @Schema(description = "List of hotel amenities")
    private List<Amenity> amenities;
}
