package com.example.hotels.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.*;

@Embeddable
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class Contact {
    @Column(name = "contact_phone")
    private String phone;

    @Column(name = "contact_email")
    private String email;
}