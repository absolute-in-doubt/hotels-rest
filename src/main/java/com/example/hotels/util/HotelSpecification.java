package com.example.hotels.util;

import com.example.hotels.controller.model.HotelFilter;
import com.example.hotels.entity.Amenity;
import com.example.hotels.entity.Hotel;
import jakarta.persistence.criteria.Join;
import org.springframework.data.jpa.domain.Specification;

import java.sql.Date;
import java.time.LocalDate;
import java.util.List;

public class HotelSpecification {

    public static Specification<Hotel> withName(String name) {
        return (root, q, cb) -> (name == null) ? null :
                cb.equal(root.get("name"), name);
    }

    public static Specification<Hotel> withBrand(String brandName) {
        return (root, q, cb) -> (brandName == null) ? null :
                cb.equal(root.get("brand"), brandName);
    }

    public static Specification<Hotel> withCity(String city) {
        return (root, query, cb) -> (city == null) ? null :
                cb.equal(root.get("address").get("city"), city);
    }

    public static Specification<Hotel> withCountry(String country) {
        return (root, query, cb) -> (country == null) ? null :
                cb.equal(root.get("address").get("country"), country);
    }

    public static Specification<Hotel> withAmenitiesList(List<String> amenities) {
        return (root, query, cb) -> {
            if (amenities == null || amenities.isEmpty()) {
                return null;
            }
            query.distinct(true);
            Join<Hotel, Amenity> amenityJoin = root.join("amenities");
            return amenityJoin.get("name").in(amenities);
        };
    }


    public static Specification<Hotel> fromHotelFilter(HotelFilter hotelFilter){
        return  Specification.allOf(
            HotelSpecification.withName(hotelFilter.getName()),
                HotelSpecification.withBrand(hotelFilter.getBrand()),
                HotelSpecification.withCity(hotelFilter.getCity()),
                HotelSpecification.withCountry(hotelFilter.getCountry()),
                HotelSpecification.withAmenitiesList(hotelFilter.getAmenities())
        );
    }
}
