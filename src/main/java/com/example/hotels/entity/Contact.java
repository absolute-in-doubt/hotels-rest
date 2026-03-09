package com.example.hotels.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Embeddable
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class Contact {
    @Column(name = "contact_phone")
    @NotBlank
    private String phone;

    @Column(name = "contact_email")
    @NotBlank
    @Email
    private String email;
}