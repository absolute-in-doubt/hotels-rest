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
public class Amenity {
    @Id
    @SequenceGenerator(
            name = "amenity_sequence",
            sequenceName = "amenity_sequence",
            allocationSize = 50
    )
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "amenity_sequence")
    @Column(name="id", unique = true)
    private Long id;
    @JsonValue
    private String name;

    @Version
    @Column(name="version")
    private int version;
}
