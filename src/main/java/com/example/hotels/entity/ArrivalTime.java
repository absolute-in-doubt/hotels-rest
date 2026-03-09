package com.example.hotels.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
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
@Schema(description = "Check-in and check-out times")
public class ArrivalTime {
    @Column(name = "check_in")
    @JsonProperty("checkIn")
    @JsonFormat(pattern = "HH:mm")
    @NotNull
    @Schema(description = "Check-in time", example = "14:00", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalTime checkIn;

    @Column(name = "check_out")
    @JsonProperty("checkOut")
    @JsonFormat(pattern = "HH:mm")
    @Schema(description = "Check-out time", example = "12:00")
    private LocalTime checkOut;
}
