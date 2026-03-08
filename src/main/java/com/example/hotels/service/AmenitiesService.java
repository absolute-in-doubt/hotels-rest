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

@Slf4j
@Service
@RequiredArgsConstructor
public class AmenitiesService {

    private final AmenitiesRepository amenitiesRepository;
    /*
    Saving strategy:
    - check if amenity exists, if exists -> just use it's id
    - if not exists -> save the new one and return id

    It allows to use the benefit of normalization (less storage space, avoidance of excessive data querying)
    for the price of slower writes. However, I assume it's not a write-intensive entity. Write once, read multiple times.
    So, I assume, that such an approach would be appropriate.
     */

    public Map<String, Long> getHistogram(){
        return amenitiesRepository.getHistogram().stream()
                .collect(Collectors.toMap(
                        row -> (String) row[0],
                        row -> (Long) row[1]
                ));
    }

    public Amenity saveAmenity(Amenity amenity){

        Optional<Amenity> amenityOpt = amenitiesRepository.findByName(amenity.getName());
        return amenityOpt.orElseGet(() -> amenitiesRepository.save(amenity));
    }
}
