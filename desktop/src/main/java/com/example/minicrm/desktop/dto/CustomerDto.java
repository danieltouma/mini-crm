package com.example.minicrm.desktop.dto;

import java.time.Instant;

public class CustomerDto {
    public Long id;
    public String name;
    public String email;
    public String phone;
    public String company;
    public Instant createdAt;
    public Long leadId;
}