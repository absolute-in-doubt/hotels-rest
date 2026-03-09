package com.example.hotels.service;

import com.example.hotels.controller.model.AddAmenitiesRequestDto;
import com.example.hotels.controller.model.HotelDto;
import com.example.hotels.controller.model.HotelFilter;
import com.example.hotels.controller.model.HotelShortResponseDto;
import com.example.hotels.entity.Amenity;
import com.example.hotels.entity.Hotel;
import com.example.hotels.enums.HistogramParameter;
import com.example.hotels.exception.HotelNotFoundException;
import com.example.hotels.repository.HotelsHistogramRepository;
import com.example.hotels.repository.HotelsRepository;
import com.example.hotels.service.mapper.AddAmenitiesRequestMapper;
import com.example.hotels.service.mapper.HotelMapper;
import com.example.hotels.service.mapper.HotelShortResponseMapper;
import com.example.hotels.util.HotelSpecification;
import jakarta.persistence.OptimisticLockException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.service.spi.ServiceException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.dao.TransientDataAccessException;
import org.springframework.data.domain.Sort;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Recover;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import static com.example.hotels.util.Constants.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class HotelsServiceImpl implements HotelService{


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

    public List<HotelShortResponseDto> getHotels(HotelFilter hotelFilter){
        List<Hotel> hotels = hotelsRepository.findAll(HotelSpecification.fromHotelFilter(hotelFilter), Sort.unsorted());
        return hotels.stream()
                .map(hotelShortResponseMapper::toDto)
                .toList();
    }

    public HotelDto getHotel(Long id) throws HotelNotFoundException {
        Optional<Hotel> hotelOpt = hotelsRepository.findById(id);
        Hotel hotel = hotelOpt.orElseThrow(() -> new HotelNotFoundException(HOTEL_NOT_FOUND_ERROR_MESSAGE + id));
        return hotelMapper.toDto(hotel);
    }


    public Map<String, Long> getHistogram(HistogramParameter parameter) {
        return hotelsHistogramRepository.getHistogram(parameter);
    }

    /*
    No need for @Transactional, as it's already implicitly transactional
     */
    public HotelShortResponseDto createHotel(HotelDto hotelDto){
        Hotel hotel = hotelMapper.toEntity(hotelDto);
        hotel = hotelsRepository.save(hotel);
        return hotelShortResponseMapper.toDto(hotel);
    }


    /*
     - if amenitySave fails we get ServiceException - rollback transaction without retries.
     - If the hotel gets deleted after we've read it inside of the transaction - we get DataIntegrityViolationException - rollback without retries,
     - if hotel gets altered mid transaction - it's version gets changed -> OptimisticLockException -> rollback with retries
     */
    @Transactional( rollbackFor = {DataIntegrityViolationException.class, OptimisticLockingFailureException.class})
    @Retryable(
            noRetryFor = {ServiceException.class, DataIntegrityViolationException.class}, //in case Hotel gets deleted (or updated) mid-operation // or amenity gets deleted
            notRecoverable = {ServiceException.class, DataIntegrityViolationException.class},
            retryFor = {OptimisticLockException.class, TransientDataAccessException.class},
            maxAttempts = AMENITIES_SAVE_MAX_ATTEMPTS,
            backoff = @Backoff(delay = AMENITIES_SAVE_BACKOFF_MILLIS)
    )
    public void addAmenities(Long hotelId, AddAmenitiesRequestDto request) throws HotelNotFoundException {
        Optional<Hotel> hotelOpt = hotelsRepository.findById(hotelId);
        Hotel hotel = hotelOpt.orElseThrow(() -> new HotelNotFoundException(HOTEL_NOT_FOUND_ERROR_MESSAGE + hotelId));

        List<Amenity> amenities = amenitiesRequestMapper.toEntityList(request);

        amenities = amenities.stream().map(amenitiesService::saveAmenity).toList();

        log.debug("{} saved amenities: [\n{}]", Thread.currentThread().getName(), amenities.
                stream().map(Amenity::toString).collect(Collectors.joining("\n")) );
        hotel.setAmenities(amenities);
    }

    @Recover
    public void recoverAdd(Throwable e,AddAmenitiesRequestDto request) {
        log.debug(FAILED_TO_SAVE_AMENITIES_OPTIMISTICALLY_LOG, Thread.currentThread().getName(), e);
        throw new ServiceException(FAILED_TO_SAVE_AMENITIES_OPTIMISTICALLY_ERROR_MESSAGE);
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
