package com.example.hotels.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.Embeddable;
import jakarta.persistence.Column;
import lombok.*;

import java.time.LocalTime;

@Embeddable
@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ArrivalTime {
    @Column(name = "check_in")
    @JsonFormat(pattern = "HH:mm")
    private LocalTime checkIn;
    @Column(name = "check_out")
    @JsonFormat(pattern = "HH:mm")
    private LocalTime checkOut;
}
