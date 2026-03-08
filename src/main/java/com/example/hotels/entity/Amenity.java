package com.example.hotels.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.List;

@Entity
@Table(name = "amenities")
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Getter
@Setter
public class Amenity {
    @Id
    @SequenceGenerator(
            name = "amenity_sequence",
            sequenceName = "amenity_sequence",
            allocationSize = 50
    )
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "amenity_sequence")
    @Column(name="id")
    private Long id;
    private String name;

    @ManyToMany
    @JoinTable(
            name = "hotels_amenities",
            joinColumns = @JoinColumn(name = "amenity_id"),
            inverseJoinColumns = @JoinColumn(name = "hotel_id")
    )
    private List<Hotel> hotels;
}
