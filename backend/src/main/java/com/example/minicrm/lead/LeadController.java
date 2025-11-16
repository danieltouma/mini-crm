package com.example.minicrm.lead;

import com.example.minicrm.lead.dto.LeadRequest;
import com.example.minicrm.lead.dto.LeadResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/leads")
public class LeadController {

    private final LeadService service;

    public LeadController(LeadService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public LeadResponse createLead(@Valid @RequestBody LeadRequest request) {
        return service.create(request);
    }

    @GetMapping
    public List<LeadResponse> getLeads() {
        return service.getAll();
    }

    @GetMapping("/{id}")
    public LeadResponse getLead(@PathVariable Long id) {
        return service.getById(id);
    }

    @PatchMapping("/{id}/status")
    public LeadResponse changeStatus(@PathVariable Long id,
                                     @RequestParam LeadStatus status) {
        return service.updateStatus(id, status);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteLead(@PathVariable Long id) {
        service.delete(id);
    }

    @PostMapping("/{id}/convert-to-customer")
    public Long convertToCustomer(@PathVariable Long id) {
        return service.convertToCustomer(id);
    }

    @GetMapping("/analytics/by-status")
    public List<LeadService.LeadsByStatusResponse> leadsByStatus() {
        return service.getLeadsByStatus();
    }

    @GetMapping("/open")
    public List<LeadResponse> getOpenLeads() {
        return service.getOpenLeads();
    }
}