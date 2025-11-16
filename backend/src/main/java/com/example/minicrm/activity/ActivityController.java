package com.example.minicrm.activity;

import com.example.minicrm.activity.dto.ActivityRequest;
import com.example.minicrm.activity.dto.ActivityResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/activities")
public class ActivityController {

    private final ActivityService service;

    public ActivityController(ActivityService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ActivityResponse create(@Valid @RequestBody ActivityRequest request) {
        return service.create(request);
    }

    @GetMapping
    public List<ActivityResponse> getAll() {
        return service.getAll();
    }

    @GetMapping("/by-lead/{leadId}")
    public List<ActivityResponse> byLead(@PathVariable Long leadId) {
        return service.getByLead(leadId);
    }

    @GetMapping("/by-customer/{customerId}")
    public List<ActivityResponse> byCustomer(@PathVariable Long customerId) {
        return service.getByCustomer(customerId);
    }
}