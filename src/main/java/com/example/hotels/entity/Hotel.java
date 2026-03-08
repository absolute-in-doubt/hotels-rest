package com.example.hotels.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.List;

@Entity
@Table(name = "hotels")
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Hotel {
    @Id
    @SequenceGenerator(
            name = "hotels_sequence",
            sequenceName = "hotels_sequence",
            allocationSize = 50
    )
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "hotels_sequence")
    private Long id;
    private String name;
    private String description;

    @Embedded
    private Contact contact;

    @Embedded
    private Address address;

    @Embedded
    private ArrivalTime arrivalTime;

    @ManyToMany(mappedBy = "hotels")
    private List<Amenity> amenities;
}
