package com.example.hotels.util;

import static org.junit.jupiter.api.Assertions.*;

import com.example.hotels.controller.model.HotelDto;
import com.example.hotels.controller.model.HotelFilter;
import com.example.hotels.controller.model.HotelShortResponseDto;
import com.example.hotels.entity.Address;
import com.example.hotels.entity.Amenity;
import com.example.hotels.entity.Contact;
import com.example.hotels.entity.Hotel;
import com.example.hotels.repository.AmenitiesRepository;
import com.example.hotels.repository.HotelsRepository;
import com.example.hotels.service.HotelService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
class HotelSpecificationTest {

        private final HotelService hotelsService;
        private final HotelsRepository hotelsRepository;
        private final AmenitiesRepository amenitiesRepository;
        private final List<Hotel> hotels = new ArrayList<>();

        @Autowired
    HotelSpecificationTest(HotelService hotelsService, HotelsRepository hotelsRepository, AmenitiesRepository amenitiesRepository) {
        this.hotelsService = hotelsService;
        this.hotelsRepository = hotelsRepository;
        this.amenitiesRepository = amenitiesRepository;
    }

    @BeforeEach
        void setUp() {
            Amenity wifi = amenitiesRepository.save(Amenity.builder().name("WiFi").build());
            Amenity pool = amenitiesRepository.save(Amenity.builder().name("Pool").build());

            hotels.add(hotelsRepository.save(Hotel.builder()
                    .name("Hilton Minsk")
                    .brand("Hilton")
                    .address(Address.builder().city("Minsk").country("Belarus").build())
                    .contacts(Contact.builder().phone("fake_phone").email("fake_mail@mail.com").build())
                    .amenities(List.of(wifi, pool))
                    .build()));

            hotels.add(hotelsRepository.save(Hotel.builder()
                    .name("Marriott Warsaw")
                    .brand("Marriott")
                    .address(Address.builder().city("Warsaw").country("Poland").build())
                    .contacts(Contact.builder().phone("fake_phone").email("fake_mail@mail.com").build())
                    .amenities(List.of(wifi))
                    .build()));

            hotels.add(hotelsRepository.save(Hotel.builder()
                    .name("Hilton Warsaw")
                    .brand("Hilton")
                    .address(Address.builder().city("Warsaw").country("Poland").build())
                    .contacts(Contact.builder().phone("fake_phone").email("fake_mail@mail.com").build())
                    .amenities(List.of(pool))
                    .build()));
        }

        @AfterEach
        void tearDown() {
            hotelsRepository.deleteAll();
            amenitiesRepository.deleteAll();
            hotels.clear();
        }

        @Test
        void filterByName() {
            String name = "Hilton Minsk";
            HotelFilter filter = HotelFilter.builder().name(name).build();
            List<HotelShortResponseDto> result = hotelsService.getHotels(filter);

            List<Hotel> hotelsExpected = hotels.stream().filter(h -> h.getName().equals(name)).toList();

            assertEquals(hotelsExpected.size(), result.size());
            for(Hotel hotelExpected : hotelsExpected) {
                assertTrue(result.stream().anyMatch(h -> h.getId().equals(hotelExpected.getId())));
            }
        }

        @Test
        void filterByBrand() {
            String brand = "Hilton";
            HotelFilter filter = HotelFilter.builder().brand(brand).build();
            List<HotelShortResponseDto> result = hotelsService.getHotels(filter);

            List<Hotel> hotelsExpected = hotels.stream().filter(h -> h.getBrand().equals(brand)).toList();

            assertEquals(hotelsExpected.size(), result.size());
            for(Hotel hotelExpected : hotelsExpected) {
                assertTrue(result.stream().anyMatch(h -> h.getId().equals(hotelExpected.getId())));
            }
        }

        @Test
        void filterByCity() {
            String city = "Warsaw";
            HotelFilter filter = HotelFilter.builder().city(city).build();
            List<HotelShortResponseDto> result = hotelsService.getHotels(filter);

            List<Hotel> hotelsExpected = hotels.stream().filter(h -> h.getAddress().getCity().equals(city)).toList();

            assertEquals(hotelsExpected.size(), result.size());
            for(Hotel hotelExpected : hotelsExpected) {
                assertTrue(result.stream().anyMatch(h -> h.getId().equals(hotelExpected.getId())));
            }
        }

        @Test
        void filterByCountry() {
            String country = "Belarus";
            HotelFilter filter = HotelFilter.builder().country(country).build();
            List<HotelShortResponseDto> result = hotelsService.getHotels(filter);

            List<Hotel> hotelsExpected = hotels.stream().filter(h -> h.getAddress().getCountry().equals(country)).toList();

            assertEquals(hotelsExpected.size(), result.size());
            for(Hotel hotelExpected : hotelsExpected) {
                assertTrue(result.stream().anyMatch(h -> h.getId().equals(hotelExpected.getId())));
            }
        }

        @Test
        void filterByAmenities() {
            String amenity = "Pool";
            HotelFilter filter = HotelFilter.builder().amenities(List.of(amenity)).build();
            List<HotelShortResponseDto> result = hotelsService.getHotels(filter);

            List<Hotel> hotelsExpected = hotels.stream()
                    .filter(h -> h.getAmenities().stream().anyMatch(a -> a.getName().equals(amenity)))
                    .toList();

            assertEquals(hotelsExpected.size(), result.size());
            for(Hotel hotelExpected : hotelsExpected) {
                assertTrue(result.stream().anyMatch(h -> h.getId().equals(hotelExpected.getId())));
            }
        }

        @Test
        void filterByCombination() {
            String brand = "Hilton";
            String city = "Warsaw";
            HotelFilter filter = HotelFilter.builder()
                    .brand(brand)
                    .city(city)
                    .build();
            List<HotelShortResponseDto> result = hotelsService.getHotels(filter);

            List<Hotel> hotelsExpected = hotels.stream()
                    .filter(h -> h.getBrand().equals(brand) && h.getAddress().getCity().equals(city))
                    .toList();

            assertEquals(hotelsExpected.size(), result.size());
            for(Hotel hotelExpected : hotelsExpected) {
                assertTrue(result.stream().anyMatch(h -> h.getId().equals(hotelExpected.getId())));
            }
        }

        @Test
        void filterWithNoResults() {
            String city = "London";
            HotelFilter filter = HotelFilter.builder().city(city).build();
            List<HotelShortResponseDto> result = hotelsService.getHotels(filter);

            List<Hotel> hotelsExpected = hotels.stream().filter(h -> h.getAddress().getCity().equals(city)).toList();

            assertEquals(hotelsExpected.size(), result.size());
            assertTrue(result.isEmpty());
        }

        @Test
        void filterWithNullValues() {
            HotelFilter filter = HotelFilter.builder().build();
            List<HotelShortResponseDto> result = hotelsService.getHotels(filter);

            assertEquals(hotels.size(), result.size());
            for(Hotel hotelExpected : hotels) {
                assertTrue(result.stream().anyMatch(h -> h.getId().equals(hotelExpected.getId())));
            }
        }
    }