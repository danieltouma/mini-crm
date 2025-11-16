package com.example.minicrm.lead.dto;

import com.example.minicrm.lead.LeadStatus;

public class LeadsByStatusResponse {

    private LeadStatus status;
    private Long count;

    public LeadsByStatusResponse(LeadStatus status, Long count) {
        this.status = status;
        this.count = count;
    }

    public LeadStatus getStatus() {
        return status;
    }

    public void setStatus(LeadStatus status) {
        this.status = status;
    }

    public Long getCount() {
        return count;
    }

    public void setCount(Long count) {
        this.count = count;
    }
}