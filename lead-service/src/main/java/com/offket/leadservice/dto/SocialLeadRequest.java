package com.offket.leadservice.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SocialLeadRequest {

    @NotBlank
    @Size(max = 64)
    private String platform; // FACEBOOK, INSTAGRAM, LINKEDIN, X, TIKTOK

    @NotBlank
    @Size(max = 256)
    private String title;

    @NotBlank
    @Size(max = 128)
    private String firstName;

    @Size(max = 128)
    private String lastName;

    @Email
    @Size(max = 320)
    private String email;

    @Size(max = 32)
    private String phone;

    @Size(max = 128)
    private String handle;

    @Size(max = 256)
    private String company;

    private BigDecimal valueAmount;
}

