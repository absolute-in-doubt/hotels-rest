package com.example.hotels.entity;

import io.swagger.v3.oas.annotations.media.Schema;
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
@Schema(description = "Hotel contact information")
public class Contact {
    @Column(name = "contact_phone")
    @NotBlank
    @Schema(description = "Contact phone number", example = "+375 17 309-80-00", requiredMode = Schema.RequiredMode.REQUIRED)
    private String phone;

    @Column(name = "contact_email")
    @NotBlank
    @Email
    @Schema(description = "Contact email address", example = "doubletreeminsk.info@hilton.com", requiredMode = Schema.RequiredMode.REQUIRED)
    private String email;
}