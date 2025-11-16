package com.example.minicrm.lead;

import com.example.minicrm.customer.Customer;
import com.example.minicrm.customer.CustomerRepository;
import com.example.minicrm.lead.dto.LeadRequest;
import com.example.minicrm.lead.dto.LeadResponse;
import com.example.minicrm.user.CurrentUserService;
import com.example.minicrm.user.UserAccount;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Map;

import static java.util.stream.Collectors.*;

@Service
public class LeadService {

    private final LeadRepository leadRepository;
    private final CustomerRepository customerRepository;
    private final CurrentUserService currentUserService;

    public LeadService(LeadRepository leadRepository,
                       CustomerRepository customerRepository,
                       CurrentUserService currentUserService) {
        this.leadRepository = leadRepository;
        this.customerRepository = customerRepository;
        this.currentUserService = currentUserService;
    }

    // ---------- CREATE ----------

    @Transactional
    public LeadResponse create(LeadRequest request) {
        UserAccount owner = currentUserService.getCurrentUser();

        if (leadRepository.existsByEmailAndOwner(request.getEmail(), owner)) {
            throw new IllegalArgumentException("Lead with this email already exists for your account");
        }

        Lead lead = new Lead();
        lead.setFirstName(request.getFirstName());
        lead.setLastName(request.getLastName());
        lead.setEmail(request.getEmail());
        lead.setPhone(request.getPhone());
        lead.setCompany(request.getCompany());
        lead.setSource(request.getSource());
        lead.setStatus(LeadStatus.NEW);
        lead.setCreatedAt(Instant.now());
        lead.setUpdatedAt(Instant.now());
        lead.setOwner(owner);

        leadRepository.save(lead);
        return toResponse(lead);
    }

    // ---------- READ ----------

    @Transactional(readOnly = true)
    public List<LeadResponse> getAll() {
        UserAccount owner = currentUserService.getCurrentUser();
        return leadRepository.findByOwner(owner)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<LeadResponse> getOpenLeads() {
        UserAccount owner = currentUserService.getCurrentUser();
        List<LeadStatus> openStatuses = List.of(
                LeadStatus.NEW,
                LeadStatus.CONTACTED,
                LeadStatus.QUALIFIED
        );

        return leadRepository.findByOwnerAndStatusIn(owner, openStatuses)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public LeadResponse getById(Long id) {
        UserAccount owner = currentUserService.getCurrentUser();
        Lead lead = leadRepository.findByIdAndOwner(id, owner)
                .orElseThrow(() -> new IllegalArgumentException("Lead not found for your account"));
        return toResponse(lead);
    }

    // ---------- STATUS CHANGE ----------

    @Transactional
    public LeadResponse updateStatus(Long id, LeadStatus newStatus) {
        UserAccount owner = currentUserService.getCurrentUser();
        Lead lead = leadRepository.findByIdAndOwner(id, owner)
                .orElseThrow(() -> new IllegalArgumentException("Lead not found for your account"));

        lead.setStatus(newStatus);
        lead.setUpdatedAt(Instant.now());
        return toResponse(lead);
    }

    // ---------- CONVERT TO CUSTOMER ----------

    @Transactional
    public Long convertToCustomer(Long leadId) {
        UserAccount owner = currentUserService.getCurrentUser();

        Lead lead = leadRepository.findByIdAndOwner(leadId, owner)
                .orElseThrow(() -> new IllegalArgumentException("Lead not found for your account"));

        Customer customer = new Customer();
        customer.setName(lead.getFirstName() + " " + lead.getLastName());
        customer.setEmail(lead.getEmail());
        customer.setPhone(lead.getPhone());
        customer.setCompany(lead.getCompany());
        customer.setCreatedAt(Instant.now());
        customer.setLead(lead);
        customer.setOwner(owner);

        customerRepository.save(customer);

        lead.setStatus(LeadStatus.WON);
        lead.setUpdatedAt(Instant.now());
        leadRepository.save(lead);

        return customer.getId();
    }

    // ---------- ANALYTICS ----------

    public record LeadsByStatusResponse(LeadStatus status, long count) {}

    @Transactional(readOnly = true)
    public List<LeadsByStatusResponse> getLeadsByStatus() {
        UserAccount owner = currentUserService.getCurrentUser();

        List<Lead> leads = leadRepository.findByOwner(owner);

        Map<LeadStatus, Long> grouped = leads.stream()
                .collect(groupingBy(Lead::getStatus, counting()));

        return grouped.entrySet().stream()
                .map(e -> new LeadsByStatusResponse(e.getKey(), e.getValue()))
                .toList();
    }

    // ---------- DELETE ----------

    @Transactional
    public void delete(Long id) {
        UserAccount owner = currentUserService.getCurrentUser();
        Lead lead = leadRepository.findByIdAndOwner(id, owner)
                .orElseThrow(() -> new IllegalArgumentException("Lead not found for your account"));
        leadRepository.delete(lead);
    }

    // ---------- MAPPING ----------

    private LeadResponse toResponse(Lead lead) {
        return new LeadResponse(
                lead.getId(),
                lead.getFirstName(),
                lead.getLastName(),
                lead.getEmail(),
                lead.getPhone(),
                lead.getCompany(),
                lead.getStatus(),
                lead.getSource(),
                lead.getCreatedAt(),
                lead.getUpdatedAt()
        );
    }
}