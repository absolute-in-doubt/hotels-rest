package com.example.hotels.controller;

import com.example.hotels.controller.model.AddAmenitiesRequestDto;
import com.example.hotels.controller.model.HotelDto;
import com.example.hotels.controller.model.HotelFilter;
import com.example.hotels.controller.model.HotelShortResponseDto;
import com.example.hotels.enums.HistogramParameter;
import com.example.hotels.exception.HotelNotFoundException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.hibernate.service.spi.ServiceException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;
import java.util.Map;

@Tag(name = "Hotel Management", description = "APIs for managing hotels")
public interface HotelController {
    
    @Operation(summary = "Get all hotels with short information", description = "Returns a list of all hotels with brief details")
    @ApiResponse(responseCode = "200", description = "Successfully retrieved list of hotels")
    ResponseEntity<List<HotelShortResponseDto>> getHotels();

    @Operation(summary = "Search hotels", description = "Search and retrieve hotels with full information")
    @ApiResponse(responseCode = "200", description = "Successfully retrieved list of hotels")
    ResponseEntity<List<HotelShortResponseDto>> getHotels(HotelFilter hotelFilter);

    @Operation(summary = "Get hotel by ID", description = "Returns detailed information about a specific hotel")
    @ApiResponse(responseCode = "200", description = "Successfully retrieved hotel")
    @ApiResponse(responseCode = "404", description = "Hotel not found")
    ResponseEntity<HotelDto> getHotel(@Parameter(description = "Hotel ID", example = "1") Long id) throws HotelNotFoundException;

    @Operation(
        summary = "Create new hotel", 
        description = "Creates a new hotel and returns short information",
        requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
            content = @Content(
                examples = @ExampleObject(
                    value = "{\"name\":\"DoubleTree by Hilton Minsk\",\"description\":\"The DoubleTree by Hilton Hotel Minsk offers 193 luxurious rooms in the Belorussian capital and stunning views of Minsk city from the hotel's 20th floor ...\",\"brand\":\"Hilton\",\"address\":{\"houseNumber\":9,\"street\":\"Pobediteley Avenue\",\"city\":\"Minsk\",\"country\":\"Belarus\",\"postCode\":\"220004\"},\"contacts\":{\"phone\":\"+375 17 309-80-00\",\"email\":\"doubletreeminsk.info@hilton.com\"},\"arrivalTime\":{\"checkIn\":\"14:00\",\"checkOut\":\"12:00\"}}"
                )
            )
        )
    )
    @ApiResponse(responseCode = "200", description = "Hotel successfully created")
    @ApiResponse(responseCode = "400", description = "Invalid input")
    ResponseEntity<HotelShortResponseDto> saveHotel(@Valid @RequestBody HotelDto hotelDto);

    @Operation(
        summary = "Add amenities to hotel", 
        description = "Adds a list of amenities to an existing hotel",
        requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
            content = @Content(
                examples = @ExampleObject(
                    value = "{\"amenityNames\":[\"Free parking\",\"Free WiFi\",\"Non-smoking rooms\",\"Concierge\",\"On-site restaurant\",\"Fitness center\",\"Pet-friendly rooms\",\"Room service\",\"Business center\",\"Meeting rooms\"]}"
                )
            )
        )
    )
    @ApiResponse(responseCode = "202", description = "Amenities accepted for processing")
    @ApiResponse(responseCode = "404", description = "Hotel not found")
    ResponseEntity<Void> addAmenities(@Parameter(description = "Hotel ID", example = "1") Long userId, @Valid @RequestBody AddAmenitiesRequestDto request)
            throws HotelNotFoundException;

    @Operation(
        summary = "Get hotel statistics histogram", 
        description = "Returns count of hotels grouped by specified parameter (brand, city, country, amenities)",
        responses = {
            @ApiResponse(
                responseCode = "200", 
                description = "Successfully retrieved histogram",
                content = @Content(
                    examples = @ExampleObject(
                        value = "{\"Minsk\":1,\"Moscow\":2,\"Mogilev\":1}"
                    )
                )
            )
        }
    )
    ResponseEntity<Map<String, Long>> getHistogram(@Parameter(description = "Histogram parameter", example = "city") HistogramParameter param) throws ServiceException;
}
