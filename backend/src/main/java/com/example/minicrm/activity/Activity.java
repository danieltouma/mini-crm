package com.example.minicrm.activity;

import com.example.minicrm.customer.Customer;
import com.example.minicrm.lead.Lead;
import com.example.minicrm.user.UserAccount;
import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "activities")
public class Activity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private ActivityType type;

    @Column(columnDefinition = "TEXT")
    private String note;

    @Column(nullable = false)
    private Instant activityTime;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "lead_id")
    private Lead lead;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id")
    private UserAccount owner;

    public Long getId() {
        return id;
    }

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

    public Lead getLead() {
        return lead;
    }
    public void setLead(Lead lead) {
        this.lead = lead;
    }

    public Customer getCustomer() {
        return customer;
    }
    public void setCustomer(Customer customer) {
        this.customer = customer;
    }

    public UserAccount getOwner() {
        return owner;
    }
    public void setOwner(UserAccount owner) {
        this.owner = owner;
    }
}