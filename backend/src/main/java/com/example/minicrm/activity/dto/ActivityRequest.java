package com.example.minicrm.activity.dto;

import com.example.minicrm.activity.ActivityType;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;

public class ActivityRequest {

    @NotNull
    private ActivityType type;

    private String note;

    // Optional: if null, service will use Instant.now()
    private Instant activityTime;

    // One of these can be set
    private Long leadId;
    private Long customerId;

    public ActivityType getType() {
        return type;
    }

    public void setType(ActivityType type) {
        this.type = type;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public Instant getActivityTime() {
        return activityTime;
    }

    public void setActivityTime(Instant activityTime) {
        this.activityTime = activityTime;
    }

    public Long getLeadId() {
        return leadId;
    }

    public void setLeadId(Long leadId) {
        this.leadId = leadId;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }
}