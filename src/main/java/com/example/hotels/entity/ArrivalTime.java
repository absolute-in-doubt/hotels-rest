package com.example.hotels.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.Embeddable;
import jakarta.persistence.Column;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.LocalTime;

@Embeddable
@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ArrivalTime {
    @Column(name = "check_in")
    @JsonProperty("checkIn")
    @JsonFormat(pattern = "HH:mm")
    @NotNull
    private LocalTime checkIn;

    @Column(name = "check_out")
    @JsonProperty("checkOut")
    @JsonFormat(pattern = "HH:mm")
    private LocalTime checkOut;
}
