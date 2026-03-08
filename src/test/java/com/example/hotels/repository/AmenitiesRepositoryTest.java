package com.example.hotels.repository;

import com.example.hotels.entity.Hotel;
import com.example.hotels.entity.HotelTestData;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@Slf4j
@SpringBootTest
@ActiveProfiles("test")
class AmenitiesRepositoryTest {

    private final HotelsRepository hotelsRepository;
    private final AmenitiesRepository amenitiesRepository;
    private static final int HOTELS_FOR_TESTS = 4;

    @Autowired
    AmenitiesRepositoryTest(HotelsRepository hotelsRepository, AmenitiesRepository amenitiesRepository) {
        this.hotelsRepository = hotelsRepository;
        this.amenitiesRepository = amenitiesRepository;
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
    void getHistogram() {
        List<Object[]> result = amenitiesRepository.getHistogram();
        log.info("Result: {}", result);
    }
}