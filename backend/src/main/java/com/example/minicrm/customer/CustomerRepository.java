package com.example.minicrm.customer;

import com.example.minicrm.user.UserAccount;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CustomerRepository extends JpaRepository<Customer, Long> {

    List<Customer> findByOwner(UserAccount owner);

    Optional<Customer> findByIdAndOwner(Long id, UserAccount owner);
}