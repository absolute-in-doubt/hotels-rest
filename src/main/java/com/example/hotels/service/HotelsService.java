package com.example.hotels.service;

import com.example.hotels.controller.model.AddAmenitiesRequestDto;
import com.example.hotels.controller.model.HotelDto;
import com.example.hotels.controller.model.HotelShortResponseDto;
import com.example.hotels.entity.Amenity;
import com.example.hotels.entity.Hotel;
import com.example.hotels.enums.HistogramParameter;
import com.example.hotels.exception.HotelNotFoundException;
import com.example.hotels.repository.AmenitiesRepository;
import com.example.hotels.repository.HotelsHistogramRepository;
import com.example.hotels.repository.HotelsRepository;
import com.example.hotels.service.mapper.AddAmenitiesRequestMapper;
import com.example.hotels.service.mapper.HotelMapper;
import com.example.hotels.service.mapper.HotelShortResponseMapper;
import jakarta.persistence.OptimisticLockException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.service.spi.ServiceException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.dao.TransientDataAccessException;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Recover;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class HotelsService {

    private static final int AMENITIES_SAVE_MAX_ATTEMPTS = 3;
    private static final int AMENITIES_SAVE_BACKOFF_MILLIS = 100;


    private final AddAmenitiesRequestMapper amenitiesRequestMapper;
    private final HotelMapper hotelMapper;
    private final HotelShortResponseMapper hotelShortResponseMapper;
    private final HotelsRepository hotelsRepository;
    private final HotelsHistogramRepository hotelsHistogramRepository;
    private final AmenitiesService amenitiesService;

    public List<HotelShortResponseDto> getHotelsShort(){
        List<Hotel> hotels = hotelsRepository.findAll();
        return hotels.stream()
                .map(hotelShortResponseMapper::toDto)
                .toList();
    }

    public List<HotelDto> getHotels(){
        List<Hotel> hotels = hotelsRepository.findAll();
        return hotels.stream()
                .map(hotelMapper::toDto)
                .toList();
    }

    public HotelDto getHotel(Long id) throws HotelNotFoundException {
        Optional<Hotel> hotelOpt = hotelsRepository.findById(id);
        Hotel hotel = hotelOpt.orElseThrow(() -> new HotelNotFoundException("Couldn't find a hotel with id " + id));
        return hotelMapper.toDto(hotel);
    }


    public Map<String, Long> getHistogram(HistogramParameter parameter) {
        return parameter == HistogramParameter.AMENITIES
                ? amenitiesService.getHistogram()
                : hotelsHistogramRepository.getHistogram(parameter);
    }

    /*
    No need for @Transactional, as it's already implicitly transactional
     */
    public HotelShortResponseDto createHotel(HotelDto hotelDto){
        Hotel hotel = hotelMapper.toEntity(hotelDto);
        hotel = hotelsRepository.save(hotel);
        return hotelShortResponseMapper.toDto(hotel);
    }


    @Transactional( rollbackFor = {DataIntegrityViolationException.class, OptimisticLockingFailureException.class})
    @Retryable(
            noRetryFor = {DataIntegrityViolationException.class}, //in case Hotel gets deleted (or updated) mid-operation // or amenity gets deleted
            notRecoverable = {DataIntegrityViolationException.class},
            retryFor = {OptimisticLockException.class},
            maxAttempts = AMENITIES_SAVE_MAX_ATTEMPTS,
            backoff = @Backoff(delay = AMENITIES_SAVE_BACKOFF_MILLIS)
    )
    public void addAmenities(Long hotelId, AddAmenitiesRequestDto request) throws HotelNotFoundException {
        Optional<Hotel> hotelOpt = hotelsRepository.findById(hotelId);
        Hotel hotel = hotelOpt.orElseThrow(() -> new HotelNotFoundException("Couldn't find a hotel with id " + hotelId));

        List<Amenity> amenities = amenitiesRequestMapper.toEntityList(request);

        amenities.forEach(amenitiesService::saveAmenity);

        hotel.setAmenities(amenities);
    }

    @Recover
    public void recoverAdd(Throwable e,AddAmenitiesRequestDto request) {
        log.error("Failed to add amenities after retries", e);
        throw new ServiceException("Unable to add amenities");
    }

        /*
    Possible anomalies:
    1. Amenity exists & gets deleted after check -> retry on DataIntegrityViolationException
    (saved amenities won't be saved twice and the previously deleted once will be resaved)
    2. Amenity gets saved & another transaction deletes it -> fixed on READ_COMMITED if use the @Transactional
     */
//    @Transactional
//    @Retryable(
//            retryFor = {DataIntegrityViolationException.class},
//            maxAttempts = 3,
//            backoff = @Backoff(delay = 100)
//    )
//    public Hotel saveHotelFull(Hotel hotel) {
//
//        List<Amenity> managedAmenities = hotel.getAmenities();
//        managedAmenities.forEach(amenitiesService::saveAmenity);
//
//        hotel.setAmenities(managedAmenities);
//
//        return hotelsRepository.save(hotel);
//    }

//    @Recover
//    public void recoverCreate(Throwable e,Hotel hotel) {
//        log.error("Failed to create hotel {} after retries", hotel.getName(), e);
//        throw new ServiceException("Unable to create hotel");
//    }
}
