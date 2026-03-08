package com.example.hotels.repository;

import com.example.hotels.entity.Amenity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Map;

public interface AmenitiesRepository extends JpaRepository<Amenity, Long>{

    @Query("SELECT a.name, COUNT(h) FROM Amenity a JOIN a.hotels h GROUP BY a.name")
    Map<String, Long> getHistogram();
}
