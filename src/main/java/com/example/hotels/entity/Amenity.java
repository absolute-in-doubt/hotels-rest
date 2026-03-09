package com.example.hotels.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonValue;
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
@ToString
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
    @JsonValue
    @Column(name="name", unique = true)
    private String name;
}
