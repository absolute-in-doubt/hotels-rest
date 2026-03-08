package com.example.hotels.controller.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class HotelShortResponseDto {
    private Long id;
    private String name;
    private String description;
    private String address;
    private String phone;
}
