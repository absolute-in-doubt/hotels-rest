package com.example.hotels.service.mapper;

import com.example.hotels.controller.model.HotelDto;
import com.example.hotels.entity.*;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
class HotelMapperTest {

    private final ObjectMapper objectMapper;
    private final HotelMapper hotelMapper;

    @Autowired
    HotelMapperTest(ObjectMapper objectMapper, HotelMapper hotelMapper) {
        this.objectMapper = objectMapper;
        this.hotelMapper = hotelMapper;
    }

    @Test
    void dtoSerializationTest() throws JsonProcessingException {
            String expectedJson = """
{
  "id" : 1,
  "name" : "DoubleTree by Hilton Minsk",
  "description" : "The DoubleTree by Hilton Hotel Minsk offers 193 luxurious rooms in the Belorussian capital and stunning views of Minsk city from the hotel's 20th floor ...",
  "brand" : "Hilton",
  "address" : {
    "houseNumber" : 9,
    "street" : "Pobediteley Avenue",
    "city" : "Minsk",
    "country" : "Belarus",
    "postCode" : "220004"
  },
  "contacts" : {
    "phone" : "+375 17 309-80-00",
    "email" : "doubletreeminsk.info@hilton.com"
  },
  "arrivalTime" : {
    "checkIn" : "14:00",
    "checkOut" : "12:00"
  },
  "amenities" : [
    "Free parking",
    "Free WiFi",
    "Non-smoking rooms",
    "Concierge",
    "On-site restaurant",
    "Fitness center",
    "Pet-friendly rooms",
    "Room service",
    "Business center",
    "Meeting rooms"
  ]
}""".replace("\n", "\r\n");


            Hotel hotel = Hotel.builder()
                    .id(1L)
                    .name("DoubleTree by Hilton Minsk")
                    .description("The DoubleTree by Hilton Hotel Minsk offers 193 luxurious rooms in the Belorussian capital and stunning views of Minsk city from the hotel's 20th floor ...")
                    .brand("Hilton")
                    .address(Address.builder()
                            .city("Minsk")
                            .country("Belarus")
                            .street("Pobediteley Avenue")
                            .houseNumber(9)
                            .postCode("220004")
                            .build())
                    .arrivalTime(ArrivalTime.builder()
                            .checkIn(LocalTime.of(14, 0))
                            .checkOut(LocalTime.of(12, 0))
                            .build())

                    .contacts(Contact.builder()
                            .email("doubletreeminsk.info@hilton.com")
                            .phone("+375 17 309-80-00")
                            .build())
                    .amenities(List.of(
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
                    ))
                    .build();
            HotelDto hotelDto = hotelMapper.toDto(hotel);
            String fullHotelJson = objectMapper.writeValueAsString(hotelDto);
            System.out.println(fullHotelJson);
            assertEquals(expectedJson, fullHotelJson);
        }
}