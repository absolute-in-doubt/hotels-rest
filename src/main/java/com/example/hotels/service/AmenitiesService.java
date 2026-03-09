package com.example.hotels.service;

import com.example.hotels.entity.Amenity;
import com.example.hotels.repository.AmenitiesRepository;
import jakarta.persistence.OptimisticLockException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.service.spi.ServiceException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.TransientDataAccessException;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Recover;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import static com.example.hotels.util.Constants.*;


@Slf4j
@Service
@RequiredArgsConstructor
public class AmenitiesService {

    private final AmenitiesRepository amenitiesRepository;

//    public Map<String, Long> getHistogram(){
//        return amenitiesRepository.getHistogram().stream()
//                .collect(Collectors.toMap(
//                        row -> (String) row[0],
//                        row -> (Long) row[1]
//                ));
//    }

    /*
    No @Transactional, as it only works as a part of the outer transaction for now.

    Saving strategy:
    - check if amenity exists, if exists -> just use it's id
    - if not exists -> save the new one and return id

    It allows to use the benefit of normalization (less storage space, avoidance of excessive data querying)
    for the price of slower writes. However, I assume it's not a write-intensive entity. Write once, read multiple times.
    So, I assume, that such an approach would be appropriate.

    Here, Amenity name has to be Unique (DB constraint), so in case it's not:
    Two threads check if "Pool" exists → both find nothing → both insert → duplicate key violation
     */
    @Retryable( retryFor = {DataIntegrityViolationException.class},
            maxAttempts = SINGLE_AMENITY_SAVE_MAX_ATTEMPTS,
            backoff = @Backoff(delay = SINGLE_AMENITY_SAVE_BACKOFF_MILLIS)
    )
    public Amenity saveAmenity(Amenity amenity){

        Optional<Amenity> amenityOpt = amenitiesRepository.findByName(amenity.getName());
        return amenityOpt.orElseGet(() -> amenitiesRepository.save(amenity));
    }

    @Recover
    public Amenity handleAmenitySaveAnomaly(DataIntegrityViolationException e, Amenity amenity){
        log.debug(FAILED_TO_SAVE_SINGLE_AMENITY_LOG, Thread.currentThread().getName(), amenity.getName());
        throw new ServiceException(FAILED_TO_SAVE_SINGLE_AMENITY_ERROR + amenity.getName());
    }
}
