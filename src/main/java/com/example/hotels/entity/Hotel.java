package com.example.hotels.entity;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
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
@ToString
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
    private String brand;

    @Embedded
    private Contact contacts;

    @Embedded
    private Address address;

    @Embedded
    private ArrivalTime arrivalTime;

    @ManyToMany
    @JoinTable(
            name = "hotels_amenities",
            joinColumns = @JoinColumn(name = "hotel_id"),
            inverseJoinColumns = @JoinColumn(name = "amenity_id")
    )
    @ToString.Exclude
    private List<Amenity> amenities;

    @Version
    @Column(name="version")
    private int version;
}
