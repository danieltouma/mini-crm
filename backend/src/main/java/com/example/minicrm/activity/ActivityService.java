package com.example.minicrm.activity;

import com.example.minicrm.activity.dto.ActivityRequest;
import com.example.minicrm.activity.dto.ActivityResponse;
import com.example.minicrm.customer.Customer;
import com.example.minicrm.customer.CustomerRepository;
import com.example.minicrm.lead.Lead;
import com.example.minicrm.lead.LeadRepository;
import com.example.minicrm.user.CurrentUserService;
import com.example.minicrm.user.UserAccount;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
public class ActivityService {

    private final ActivityRepository activityRepository;
    private final LeadRepository leadRepository;
    private final CustomerRepository customerRepository;
    private final CurrentUserService currentUserService;

    public ActivityService(ActivityRepository activityRepository,
                           LeadRepository leadRepository,
                           CustomerRepository customerRepository,
                           CurrentUserService currentUserService) {
        this.activityRepository = activityRepository;
        this.leadRepository = leadRepository;
        this.customerRepository = customerRepository;
        this.currentUserService = currentUserService;
    }

    @Transactional
    public ActivityResponse create(ActivityRequest request) {
        UserAccount owner = currentUserService.getCurrentUser();

        Activity a = new Activity();
        a.setType(request.getType());
        a.setNote(request.getNote());
        a.setActivityTime(request.getActivityTime() != null ? request.getActivityTime() : Instant.now());
        a.setOwner(owner);

        if (request.getLeadId() != null) {
            Lead lead = leadRepository.findById(request.getLeadId())
                    .orElseThrow(() -> new IllegalArgumentException("Lead not found"));
            // optional: ensure lead belongs to same owner
            if (!owner.equals(lead.getOwner())) {
                throw new IllegalArgumentException("Lead does not belong to current user");
            }
            a.setLead(lead);
        }

        if (request.getCustomerId() != null) {
            Customer customer = customerRepository.findById(request.getCustomerId())
                    .orElseThrow(() -> new IllegalArgumentException("Customer not found"));
            if (!owner.equals(customer.getOwner())) {
                throw new IllegalArgumentException("Customer does not belong to current user");
            }
            a.setCustomer(customer);
        }

        activityRepository.save(a);
        return toResponse(a);
    }

    @Transactional(readOnly = true)
    public List<ActivityResponse> getAll() {
        UserAccount owner = currentUserService.getCurrentUser();
        return activityRepository.findByOwner(owner)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ActivityResponse> getByLead(Long leadId) {
        UserAccount owner = currentUserService.getCurrentUser();
        Lead lead = leadRepository.findById(leadId)
                .orElseThrow(() -> new IllegalArgumentException("Lead not found"));
        if (!owner.equals(lead.getOwner())) {
            throw new IllegalArgumentException("Lead does not belong to current user");
        }
        return activityRepository.findByOwnerAndLead(owner, lead)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ActivityResponse> getByCustomer(Long customerId) {
        UserAccount owner = currentUserService.getCurrentUser();
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new IllegalArgumentException("Customer not found"));
        if (!owner.equals(customer.getOwner())) {
            throw new IllegalArgumentException("Customer does not belong to current user");
        }
        return activityRepository.findByOwnerAndCustomer(owner, customer)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private ActivityResponse toResponse(Activity a) {
        return new ActivityResponse(
                a.getId(),
                a.getType(),
                a.getNote(),
                a.getActivityTime(),
                a.getLead() != null ? a.getLead().getId() : null,
                a.getCustomer() != null ? a.getCustomer().getId() : null
        );
    }
}