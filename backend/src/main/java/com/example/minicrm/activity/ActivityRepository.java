package com.example.minicrm.activity;

import com.example.minicrm.customer.Customer;
import com.example.minicrm.lead.Lead;
import com.example.minicrm.user.UserAccount;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ActivityRepository extends JpaRepository<Activity, Long> {

    List<Activity> findByOwner(UserAccount owner);

    List<Activity> findByOwnerAndLead(UserAccount owner, Lead lead);

    List<Activity> findByOwnerAndCustomer(UserAccount owner, Customer customer);
}
