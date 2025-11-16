package com.example.minicrm.activity.dto;

import com.example.minicrm.activity.ActivityType;

import java.time.Instant;

public class ActivityResponse {

    private Long id;
    private ActivityType type;
    private String note;
    private Instant activityTime;
    private Long leadId;
    private Long customerId;

    public ActivityResponse(Long id,
                            ActivityType type,
                            String note,
                            Instant activityTime,
                            Long leadId,
                            Long customerId) {
        this.id = id;
        this.type = type;
        this.note = note;
        this.activityTime = activityTime;
        this.leadId = leadId;
        this.customerId = customerId;
    }

    public Long getId() {
        return id;
    }

    public ActivityType getType() {
        return type;
    }

    public String getNote() {
        return note;
    }

    public Instant getActivityTime() {
        return activityTime;
    }

    public Long getLeadId() {
        return leadId;
    }

    public Long getCustomerId() {
        return customerId;
    }
}