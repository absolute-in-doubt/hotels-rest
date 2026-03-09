package com.example.hotels.service;

import com.example.hotels.controller.model.AddAmenitiesRequestDto;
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
import java.util.*;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;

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

    @Test
    void testConcurrentHotelCreation() throws Exception {
        int threadCount = 5;
        CyclicBarrier barrier = new CyclicBarrier(threadCount);
        List<Thread> threads = new ArrayList<>();
        List<String> errors = Collections.synchronizedList(new ArrayList<>());

        for (int i = 0; i < threadCount; i++) {
            final int threadNum = i;
            Thread thread = new Thread(() -> {
                String threadName = Thread.currentThread().getName();
                try {
                    log.info("[{}] Thread started, waiting at barrier", threadName);
                    barrier.await();
                    log.info("[{}] Started operation: creating hotel", threadName);

                    Hotel hotel = HotelTestData.createNewHotel();
                    hotel.setName("Hotel-" + threadNum);
                    Hotel saved = hotelsRepository.save(hotel);

                    log.info("[{}] Successfully created hotel with id: {}", threadName, saved.getId());
                } catch (Exception e) {
                    log.error("[{}] Failed on unexpected exception: {}", threadName, e.getMessage(), e);
                    errors.add(threadName + ": " + e.getMessage());
                }
            });
            threads.add(thread);
            thread.start();
        }

        for (Thread thread : threads) {
            thread.join();
        }

        assertTrue(errors.isEmpty(), "Errors occurred: " + String.join(", ", errors));
        assertEquals(HOTELS_FOR_TESTS + threadCount, hotelsRepository.count());
    }

    @Test
    void testConcurrentAddAmenities() throws Exception {
        Hotel hotel = HotelTestData.createNewHotel();
        Hotel savedHotel = hotelsRepository.save(hotel);

        int threadCount = 3;
        CyclicBarrier barrier = new CyclicBarrier(threadCount);
        List<Thread> threads = new ArrayList<>();
        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger expectedFailures = new AtomicInteger(0);

        for (int i = 0; i < threadCount; i++) {
            final int threadNum = i;
            Thread thread = new Thread(() -> {
                String threadName = Thread.currentThread().getName();
                try {
                    log.info("[{}] Thread started, waiting at barrier", threadName);
                    barrier.await();
                    log.info("[{}] Started operation: adding amenities to hotel {}", threadName, savedHotel.getId());

                    List<Amenity> amenities = HotelTestData.createDefaultAmenities().stream()
                            .map(a -> amenitiesRepository.findByName(a.getName())
                                    .orElseGet(() -> amenitiesRepository.save(a)))
                            .toList();

                    Hotel hotelToUpdate = hotelsRepository.findById(savedHotel.getId()).orElseThrow();
                    hotelToUpdate.setAmenities(amenities);
                    hotelsRepository.save(hotelToUpdate);

                    successCount.incrementAndGet();
                    log.info("[{}] Successfully added amenities", threadName);
                } catch (OptimisticLockingFailureException e) {
                    expectedFailures.incrementAndGet();
                    log.info("[{}] Failed on expected exception: OptimisticLockingFailureException", threadName);
                } catch (Exception e) {
                    log.error("[{}] Failed on unexpected exception: {}", threadName, e.getMessage(), e);
                    fail("Unexpected exception: " + e.getMessage());
                }
            });
            threads.add(thread);
            thread.start();
        }

        for (Thread thread : threads) {
            thread.join();
        }

        log.info("Success count: {}, Expected failures: {}", successCount.get(), expectedFailures.get());
        assertTrue(successCount.get() >= 1, "At least one thread should succeed");
        assertEquals(threadCount, successCount.get() + expectedFailures.get());
    }

    @Test
    void testConcurrentAmenitySave() throws Exception {
        int threadCount = HotelTestData.getHotels().size();
        CyclicBarrier barrier = new CyclicBarrier(threadCount);
        List<Thread> threads = new ArrayList<>();
        String amenityName = "Concurrent-Test-Amenity";
        List<Long> savedIds = Collections.synchronizedList(new ArrayList<>());

        for (int i = 0; i < threadCount; i++) {
            Hotel hotel = HotelTestData.getHotel(i);

            Thread thread = new Thread(() -> {
                String threadName = Thread.currentThread().getName();
                try {
                    log.info("[{}] Thread started, waiting at barrier", threadName);
                    barrier.await();
                    log.info("[{}] Started operation: saving amenity '{}'", threadName, amenityName);
                    log.debug("{} sees the following amenities in the DB: [\n{}]", Thread.currentThread().getName(), amenitiesRepository.findAll().
                            stream().map(Amenity::toString).collect(Collectors.joining("\n")) );

                    hotelsService.addAmenities(hotel.getId(), new AddAmenitiesRequestDto(List.of(amenityName)));

                    log.debug("{} after saving sees the following amenities in the DB: [\n{}]", Thread.currentThread().getName(), amenitiesRepository.findAll().
                            stream().map(Amenity::toString).collect(Collectors.joining("\n")) );


                    Long id = amenitiesRepository.findByName(amenityName).orElseThrow().getId();
                    savedIds.add(id);
                    log.info("[{}] Successfully saved/found amenity with id: {}", threadName, id);
                } catch (DataIntegrityViolationException e) {
                    log.info("[{}] Failed on expected exception: DataIntegrityViolationException", threadName);
                } catch (Exception e) {
                    log.error("[{}] Failed on unexpected exception: {}", threadName, e.getMessage(), e);
                }
            });
            threads.add(thread);
            thread.start();
        }

        for (Thread thread : threads) {
            thread.join();
        }

        long uniqueIds = savedIds.stream().distinct().count();
        log.info("Unique amenity IDs created: {}", uniqueIds);
        assertEquals(1, uniqueIds, "All threads should get the same amenity ID");
    }
}