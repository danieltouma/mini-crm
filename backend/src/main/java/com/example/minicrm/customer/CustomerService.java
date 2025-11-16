package com.example.minicrm.customer;

import com.example.minicrm.customer.dto.CustomerRequest;
import com.example.minicrm.customer.dto.CustomerResponse;
import com.example.minicrm.user.CurrentUserService;
import com.example.minicrm.user.UserAccount;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final CurrentUserService currentUserService;

    public CustomerService(CustomerRepository customerRepository,
                           CurrentUserService currentUserService) {
        this.customerRepository = customerRepository;
        this.currentUserService = currentUserService;
    }

    @Transactional
    public CustomerResponse create(CustomerRequest request) {
        UserAccount owner = currentUserService.getCurrentUser();

        Customer c = new Customer();
        c.setName(request.getName());
        c.setEmail(request.getEmail());
        c.setPhone(request.getPhone());
        c.setCompany(request.getCompany());
        c.setCreatedAt(Instant.now());
        c.setOwner(owner);

        customerRepository.save(c);
        return toResponse(c);
    }

    @Transactional(readOnly = true)
    public List<CustomerResponse> getAll() {
        UserAccount owner = currentUserService.getCurrentUser();
        return customerRepository.findByOwner(owner)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public CustomerResponse getById(Long id) {
        UserAccount owner = currentUserService.getCurrentUser();
        Customer c = customerRepository.findByIdAndOwner(id, owner)
                .orElseThrow(() -> new IllegalArgumentException("Customer not found for your account"));
        return toResponse(c);
    }

    @Transactional
    public CustomerResponse update(Long id, CustomerRequest request) {
        UserAccount owner = currentUserService.getCurrentUser();
        Customer c = customerRepository.findByIdAndOwner(id, owner)
                .orElseThrow(() -> new IllegalArgumentException("Customer not found for your account"));

        c.setName(request.getName());
        c.setEmail(request.getEmail());
        c.setPhone(request.getPhone());
        c.setCompany(request.getCompany());

        customerRepository.save(c);
        return toResponse(c);
    }

    @Transactional
    public void delete(Long id) {
        UserAccount owner = currentUserService.getCurrentUser();
        Customer c = customerRepository.findByIdAndOwner(id, owner)
                .orElseThrow(() -> new IllegalArgumentException("Customer not found for your account"));
        customerRepository.delete(c);
    }

    private CustomerResponse toResponse(Customer c) {
        return new CustomerResponse(
                c.getId(),
                c.getName(),
                c.getEmail(),
                c.getPhone(),
                c.getCompany(),
                c.getCreatedAt(),
                c.getLead() != null ? c.getLead().getId() : null
        );
    }
}