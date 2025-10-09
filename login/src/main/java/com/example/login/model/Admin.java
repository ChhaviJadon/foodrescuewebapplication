package com.example.login.model;



import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Entity
@Data
public class Admin {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    private String hotelName;

    @NotBlank
    @Column(unique = true)
    private String email;

    @NotBlank
    private String password;
}

