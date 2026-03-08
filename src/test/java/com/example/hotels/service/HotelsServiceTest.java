package com.example.hotels.service;

import com.example.hotels.controller.model.HotelShortResponseDto;
import com.example.hotels.entity.*;
import com.example.hotels.enums.HistogramParameter;
import com.example.hotels.repository.HotelsRepository;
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
    private static final int HOTELS_FOR_TESTS = 4;

    @Autowired
    HotelsServiceTest(ObjectMapper objectMapper, HotelsService hotelsService, HotelsRepository hotelsRepository) {
        this.objectMapper = objectMapper;
        this.hotelsService = hotelsService;
        this.hotelsRepository = hotelsRepository;
    }

    @BeforeEach
    public void setUp(){
        for(int i = 0; i < HOTELS_FOR_TESTS; i++) {
            Hotel hotel = HotelTestData.createNewHotel();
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
    void testHotelExtendedSerialization() throws JsonProcessingException {
        String expectedJson = """
{
  "id" : 1,
  "name" : "DoubleTree by Hilton Minsk",
  "description" : "The DoubleTree by Hilton Hotel Minsk offers 193 luxurious rooms in the Belorussian capital and stunning views of Minsk city from the hotel's 20th floor ...",
  "brand" : "Hilton",
  "address" : {
    "houseNumber" : 9,
    "street" : "Pobediteley Avenue",
    "city" : "Minsk",
    "country" : "Belarus",
    "postCode" : "220004"
  },
  "contacts" : {
    "phone" : "+375 17 309-80-00",
    "email" : "doubletreeminsk.info@hilton.com"
  },
  "arrivalTime" : {
    "checkIn" : "14:00",
    "checkOut" : "12:00"
  },
  "amenities" : [
    "Free parking",
    "Free WiFi",
    "Non-smoking rooms",
    "Concierge",
    "On-site restaurant",
    "Fitness center",
    "Pet-friendly rooms",
    "Room service",
    "Business center",
    "Meeting rooms"
  ]
}""".replace("\n", "\r\n");


        Hotel hotel = Hotel.builder()
                .id(1L)
                .name("DoubleTree by Hilton Minsk")
                .description("The DoubleTree by Hilton Hotel Minsk offers 193 luxurious rooms in the Belorussian capital and stunning views of Minsk city from the hotel's 20th floor ...")
                .brand("Hilton")
                .address(Address.builder()
                        .city("Minsk")
                        .country("Belarus")
                        .street("Pobediteley Avenue")
                        .houseNumber(9)
                        .postCode("220004")
                        .build())
                .arrivalTime(ArrivalTime.builder()
                        .checkIn(LocalTime.of(14, 0))
                        .checkOut(LocalTime.of(12, 0))
                        .build())

                .contacts(Contact.builder()
                        .email("doubletreeminsk.info@hilton.com")
                        .phone("+375 17 309-80-00")
                        .build())
                .amenities(List.of(
                        Amenity.builder().id(1L).name("Free parking").build(),
                        Amenity.builder().id(2L).name("Free WiFi").build(),
                        Amenity.builder().id(3L).name("Non-smoking rooms").build(),
                        Amenity.builder().id(4L).name("Concierge").build(),
                        Amenity.builder().id(5L).name("On-site restaurant").build(),
                        Amenity.builder().id(6L).name("Fitness center").build(),
                        Amenity.builder().id(7L).name("Pet-friendly rooms").build(),
                        Amenity.builder().id(8L).name("Room service").build(),
                        Amenity.builder().id(9L).name("Business center").build(),
                        Amenity.builder().id(10L).name("Meeting rooms").build()
                ))
                .build();

        String fullHotelJson = objectMapper.writeValueAsString(hotel);
        System.out.println(fullHotelJson);
        assertEquals(expectedJson, fullHotelJson);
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