package com.example.hotels.controller;

import com.example.hotels.controller.model.AddAmenitiesRequestDto;
import com.example.hotels.controller.model.HotelDto;
import com.example.hotels.controller.model.HotelFilter;
import com.example.hotels.controller.model.HotelShortResponseDto;
import com.example.hotels.enums.HistogramParameter;
import com.example.hotels.exception.HotelNotFoundException;
import com.example.hotels.service.HotelService;
import com.example.hotels.service.HotelsServiceImpl;
import lombok.RequiredArgsConstructor;
import org.hibernate.service.spi.ServiceException;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Validated
@RestController
@RequiredArgsConstructor
@RequestMapping("/property-view")
public class HotelControllerImpl implements HotelController{

    private final HotelService hotelsService;

    @GetMapping("/hotels")
    public ResponseEntity<List<HotelShortResponseDto>> getHotels(){
        return ResponseEntity.ok(hotelsService.getHotelsShort());
    }

    @GetMapping("/search")
    public ResponseEntity<List<HotelShortResponseDto>> getHotels(@ParameterObject HotelFilter hotelFilter){
        return ResponseEntity.ok(hotelsService.getHotels(hotelFilter));
    }

    @GetMapping("/hotel/{id}")
    public ResponseEntity<HotelDto> getHotel(@PathVariable("id") Long id) throws HotelNotFoundException {
        return ResponseEntity.ok(hotelsService.getHotel(id));
    }

    @PostMapping("/hotels")
    public ResponseEntity<HotelShortResponseDto> saveHotel(HotelDto hotelDto){
        return ResponseEntity.ok(hotelsService.createHotel(hotelDto));
    }

    @PostMapping("/hotels/{id}/amenities")
    public ResponseEntity<Void> addAmenities(@PathVariable("id") Long userId, AddAmenitiesRequestDto request) throws HotelNotFoundException {
        hotelsService.addAmenities(userId, request);
        return ResponseEntity.accepted().build();
    }

    @GetMapping("/histogram/{param}")
    public ResponseEntity<Map<String, Long>> getHistogram(@PathVariable("param") HistogramParameter param) throws ServiceException {
        return ResponseEntity.ok(hotelsService.getHistogram(param));
    }
}
