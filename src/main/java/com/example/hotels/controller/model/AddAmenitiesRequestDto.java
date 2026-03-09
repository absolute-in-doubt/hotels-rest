package com.example.hotels.controller.model;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Schema(description = "Request to add amenities to a hotel")
public class AddAmenitiesRequestDto {
    @NotEmpty
    @Schema(description = "List of amenity names", example = "[\"Free parking\", \"Free WiFi\", \"Non-smoking rooms\", \"Concierge\", \"On-site restaurant\", \"Fitness center\", \"Pet-friendly rooms\", \"Room service\", \"Business center\", \"Meeting rooms\"]", requiredMode = Schema.RequiredMode.REQUIRED)
    private List<String> amenityNames;
}
