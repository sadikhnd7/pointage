package com.esmt.pointage.dto;

public class LoginResponse {
    private String role;
    private Long id;
    private String nom;

    public LoginResponse(String role, Long id, String nom) {
        this.role = role;
        this.id = id;
        this.nom = nom;
    }

    public String getRole() { return role; }
    public Long getId() { return id; }
    public String getNom() { return nom; }
}