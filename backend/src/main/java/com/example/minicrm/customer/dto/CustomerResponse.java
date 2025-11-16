package com.example.minicrm.customer.dto;

import java.time.Instant;

public class CustomerResponse {

    private Long id;
    private String name;
    private String email;
    private String phone;
    private String company;
    private Instant createdAt;
    private Long leadId;

    public CustomerResponse(Long id,
                            String name,
                            String email,
                            String phone,
                            String company,
                            Instant createdAt,
                            Long leadId) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.company = company;
        this.createdAt = createdAt;
        this.leadId = leadId;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }

    public String getCompany() {
        return company;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Long getLeadId() {
        return leadId;
    }
}