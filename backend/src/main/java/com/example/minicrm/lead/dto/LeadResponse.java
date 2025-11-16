package com.example.minicrm.lead.dto;

import com.example.minicrm.lead.LeadStatus;

import java.time.Instant;

public class LeadResponse {

    private Long id;
    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    private String company;
    private LeadStatus status;
    private String source;
    private Instant createdAt;
    private Instant updatedAt;

    public LeadResponse(Long id,
                        String firstName,
                        String lastName,
                        String email,
                        String phone,
                        String company,
                        LeadStatus status,
                        String source,
                        Instant createdAt,
                        Instant updatedAt) {
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.phone = phone;
        this.company = company;
        this.status = status;
        this.source = source;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public Long getId() {
        return id;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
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

    public LeadStatus getStatus() {
        return status;
    }

    public String getSource() {
        return source;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
