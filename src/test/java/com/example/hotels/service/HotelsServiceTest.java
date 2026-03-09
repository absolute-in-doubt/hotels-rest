package com.example.hotels.service;

import com.example.hotels.controller.model.HotelDto;
import com.example.hotels.controller.model.HotelShortResponseDto;
import com.example.hotels.entity.*;
import com.example.hotels.enums.HistogramParameter;
import com.example.hotels.repository.AmenitiesRepository;
import com.example.hotels.repository.HotelsRepository;
import com.example.hotels.service.mapper.HotelMapper;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalTime;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

@Slf4j
@SpringBootTest
@ActiveProfiles("test")
class HotelsServiceTest {

    private final ObjectMapper objectMapper;
    private final HotelsService hotelsService;
    private final HotelsRepository hotelsRepository;
    private final AmenitiesRepository amenitiesRepository;
    private static final int HOTELS_FOR_TESTS = 4;
    private final HotelMapper hotelMapper;

    @Autowired
    HotelsServiceTest(ObjectMapper objectMapper, HotelsService hotelsService, HotelsRepository hotelsRepository, AmenitiesRepository amenitiesRepository, HotelMapper hotelMapper) {
        this.objectMapper = objectMapper;
        this.hotelsService = hotelsService;
        this.hotelsRepository = hotelsRepository;
        this.amenitiesRepository = amenitiesRepository;
        this.hotelMapper = hotelMapper;
    }

    @BeforeEach
    public void setUp(){
        for(int i = 0; i < HOTELS_FOR_TESTS; i++) {



            List<Amenity> amenities = HotelTestData.createDefaultAmenities();

            amenities = amenities.stream().map(a -> amenitiesRepository.findByName(a.getName())
                    .orElseGet(() -> amenitiesRepository.save(a))).toList(); //not expecting any anomalies here as this is performed by a single thread

            Hotel hotel = HotelTestData.createNewHotel();
            hotel.setAmenities(amenities);
            Hotel savedHotel = hotelsRepository.save(hotel);
            HotelTestData.addHotel(savedHotel);
        }
    }

    @AfterEach
    public void tearDown(){
        hotelsRepository.deleteAll();
        HotelTestData.clearHotels();
    }

    @Test
    void getHotelsTest() {
        List<Hotel> expected = HotelTestData.getHotels();

        log.info("Expected hotels: {}", expected.stream()
                .map(Hotel::toString).collect(Collectors.joining("\n")));

        List<HotelShortResponseDto> foundHotelDtos = hotelsService.getHotelsShort();


        log.info("Found hotels: {}", foundHotelDtos.stream()
                .map(HotelShortResponseDto::toString).collect(Collectors.joining("\n")));
        for(Hotel hotel: expected){
            assertTrue(foundHotelDtos.stream()
                    .anyMatch(dto -> dto.getId().equals(hotel.getId()) && dto.getName().equals(hotel.getName())));
        }
    }

    @Test
    void getBrandsHistogram() {
        Map<String, Long> expected = HotelTestData.getHotels().stream().map(Hotel::getBrand).collect(Collectors.groupingBy(Function.identity(), Collectors.counting()));

        log.info("Expected histogram: [{}]", expected.entrySet()
                .stream().map(e -> "\"" + e.getKey() + "\": \"" + e.getValue() + "\"").collect(Collectors.joining(", \n")));

        Map<String, Long> histogram = hotelsService.getHistogram(HistogramParameter.BRAND);

        log.info("Found histogram: [{}]", histogram.entrySet()
                .stream().map(e -> "\"" + e.getKey() + "\": \"" + e.getValue() + "\"").collect(Collectors.joining(", \n")));

        assertEquals(expected, histogram);
    }

    @Test
    void getCityHistogram() {
        Map<String, Long> expected = HotelTestData.getHotels().stream().map(h -> h.getAddress().getCity()).collect(Collectors.groupingBy(Function.identity(), Collectors.counting()));

        log.info("Expected histogram: [{}]", expected.entrySet()
                .stream().map(e -> "\"" + e.getKey() + "\": \"" + e.getValue() + "\"").collect(Collectors.joining(", \n")));

        Map<String, Long> histogram = hotelsService.getHistogram(HistogramParameter.CITY);

        log.info("Found histogram: [{}]", histogram.entrySet()
                .stream().map(e -> "\"" + e.getKey() + "\": \"" + e.getValue() + "\"").collect(Collectors.joining(", \n")));

        assertEquals(expected, histogram);
    }

    @Test
    void getAmenitiesHistogram() {
        Map<String, Long> expected = HotelTestData.getHotels().stream()
                .flatMap(h -> h.getAmenities().stream().map(Amenity::getName))
                .collect(Collectors.groupingBy(Function.identity(), Collectors.counting()));

        log.info("Expected histogram: [{}]", expected.entrySet()
                .stream().map(e -> "\"" + e.getKey() + "\": \"" + e.getValue() + "\"").collect(Collectors.joining(", \n")));

        Map<String, Long> histogram = hotelsService.getHistogram(HistogramParameter.AMENITIES);

        log.info("Found histogram: [{}]", histogram.entrySet()
                .stream().map(e -> "\"" + e.getKey() + "\": \"" + e.getValue() + "\"").collect(Collectors.joining(", \n")));

        assertEquals(expected, histogram);
    }
}