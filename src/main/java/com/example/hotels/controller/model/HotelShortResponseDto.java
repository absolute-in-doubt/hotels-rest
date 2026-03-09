package com.example.hotels.controller.model;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
@Schema(description = "Short hotel information")
public class HotelShortResponseDto {
    @Schema(description = "Hotel ID", example = "1")
    private Long id;
    
    @Schema(description = "Hotel name", example = "DoubleTree by Hilton Minsk")
    private String name;
    
    @Schema(description = "Hotel description", example = "The DoubleTree by Hilton Hotel Minsk offers 193 luxurious rooms in the Belorussian capital and stunning views of Minsk city from the hotel's 20th floor ...")
    private String description;
    
    @Schema(description = "Full address", example = "9 Pobediteley Avenue, Minsk, 220004, Belarus")
    private String address;
    
    @Schema(description = "Contact phone", example = "+375 17 309-80-00")
    private String phone;
}
