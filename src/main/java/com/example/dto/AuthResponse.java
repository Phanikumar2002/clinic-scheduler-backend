package com.example.dto;

import com.example.model.Role;

public class AuthResponse {

    private Long id;
    private String name;
    private String phone;
    private Role role;

    public AuthResponse() {}

    public AuthResponse(Long id, String name, String phone, Role role) {
        this.id = id;
        this.name = name;
        this.phone = phone;
        this.role = role;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }
}
