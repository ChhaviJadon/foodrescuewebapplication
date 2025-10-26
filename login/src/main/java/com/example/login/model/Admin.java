package com.example.login.Model;



import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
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

    public void setName(@NotBlank(message = "Full name is required") @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters") String name) {
    }

    public void setRole(String admin) {
    }

    public @NotBlank(message = "Full name is required") @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters") String getName() {
        return null;
    }
}

