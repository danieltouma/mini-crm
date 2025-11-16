package com.example.minicrm.lead;

import com.example.minicrm.user.UserAccount;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface LeadRepository extends JpaRepository<Lead, Long> {

    boolean existsByEmailAndOwner(String email, UserAccount owner);

    List<Lead> findByOwner(UserAccount owner);

    List<Lead> findByOwnerAndStatusIn(UserAccount owner, List<LeadStatus> statuses);

    Optional<Lead> findByIdAndOwner(Long id, UserAccount owner);
}