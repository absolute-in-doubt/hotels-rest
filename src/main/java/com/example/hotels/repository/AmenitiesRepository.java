package com.example.hotels.repository;

import com.example.hotels.entity.Amenity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AmenitiesRepository extends JpaRepository<Amenity, Long>{

    @Query("SELECT a.name, COUNT(h) FROM Amenity a JOIN a.hotels h GROUP BY a.name")
    List<Object[]> getHistogram();

    Optional<Amenity> findByName(String name);
}
