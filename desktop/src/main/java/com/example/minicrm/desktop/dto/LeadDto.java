package com.example.minicrm.desktop.dto;

import java.time.Instant;

public class LeadDto {
    public Long id;
    public String firstName;
    public String lastName;
    public String email;
    public String phone;
    public String company;
    public LeadStatus status;
    public String source;
    public Instant createdAt;
    public Instant updatedAt;

    public String getFullName() {
        return firstName + " " + lastName;
    }
}