package com.example.hotels.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Embeddable
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Getter
@Setter
@Schema(description = "Hotel address information")
public class Address {
    @Column(name = "house_number")
    @JsonProperty("houseNumber")
    @NotNull
    @Schema(description = "House number", example = "9", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer houseNumber;
    
    @NotBlank
    @Schema(description = "Street name", example = "Pobediteley Avenue", requiredMode = Schema.RequiredMode.REQUIRED)
    private String street;
    
    @NotBlank
    @Schema(description = "City name", example = "Minsk", requiredMode = Schema.RequiredMode.REQUIRED)
    private String city;
    
    @NotBlank
    @Schema(description = "Country name", example = "Belarus", requiredMode = Schema.RequiredMode.REQUIRED)
    private String country;
    
    @Column(name = "post_code")
    @JsonProperty("postCode")
    @NotBlank
    @Schema(description = "Postal code", example = "220004", requiredMode = Schema.RequiredMode.REQUIRED)
    private String postCode;
}