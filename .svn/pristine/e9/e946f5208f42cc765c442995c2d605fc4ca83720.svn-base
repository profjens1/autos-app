package com.example.autos.dto;

import jakarta.validation.constraints.NotBlank;

public class UserRegistrationDto {

    @NotBlank(message = "Username is required")
    private String username;

    @NotBlank(message = "Password is required")
    private String password;

    private String role;

    public UserRegistrationDto() {
    }

    public UserRegistrationDto(String username, String password, String role) {
        this.username = username;
        this.password = password;
        this.role = role; // ✔ korrekt: wird jetzt übergeben
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }
}
