package com.example.minicrm.desktop.dto;

import java.time.Instant;

public class ActivityDto {
    public Long id;
    public ActivityType type;
    public Instant activityTime;
    public String note;
    public Long leadId;
    public Long customerId;
}