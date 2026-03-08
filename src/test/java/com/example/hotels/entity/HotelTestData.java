package com.example.hotels.entity;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class HotelTestData {

    private static final Random random = new Random();
    private static List<Hotel> hotels = new ArrayList<>();


    public static Hotel getHotel(int i) {
        return hotels.get(i);
    }

    public static void addHotel(Hotel hotel) {
        hotels.add(hotel);
    }

    public static void clearHotels() {
        hotels.clear();
    }

    public static List<Hotel> getHotels(){
        return hotels;
    }

    public static Hotel createNewHotel() {
        Hotel hotel = Hotel.builder()
                .name("Hotel")
                .description("The DoubleTree by Hilton Hotel Minsk offers 193 luxurious rooms in the Belorussian capital and stunning views of Minsk city from the hotel's 20th floor ...")
                .brand("Hilton")
                .address(createDefaultAddress())
                .arrivalTime(createDefaultArrivalTime())
                .contacts(createDefaultContact())
                .amenities(createDefaultAmenities())
                .build();
        return hotel;
    }

    public static Address createDefaultAddress() {
        return Address.builder()
                .city("Minsk")
                .country("Belarus")
                .street("Pobediteley Avenue")
                .houseNumber(9)
                .postCode("220004")
                .build();
    }

    public static ArrivalTime createDefaultArrivalTime() {
        return ArrivalTime.builder()
                .checkIn(LocalTime.of(14, 0))
                .checkOut(LocalTime.of(12, 0))
                .build();
    }

    public static Contact createDefaultContact() {
        return Contact.builder()
                .email("doubletreeminsk.info@hilton.com")
                .phone("+375 17 309-80-00")
                .build();
    }

    public static List<Amenity> createDefaultAmenities() {
        return List.of(
                Amenity.builder().id(1L).name("Free parking").build(),
                Amenity.builder().id(2L).name("Free WiFi").build(),
                Amenity.builder().id(3L).name("Non-smoking rooms").build(),
                Amenity.builder().id(4L).name("Concierge").build(),
                Amenity.builder().id(5L).name("On-site restaurant").build(),
                Amenity.builder().id(6L).name("Fitness center").build(),
                Amenity.builder().id(7L).name("Pet-friendly rooms").build(),
                Amenity.builder().id(8L).name("Room service").build(),
                Amenity.builder().id(9L).name("Business center").build(),
                Amenity.builder().id(10L).name("Meeting rooms").build()
        );
    }
}

