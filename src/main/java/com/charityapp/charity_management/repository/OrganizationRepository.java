package com.charityapp.charity_management.repository;

import com.charityapp.charity_management.entity.Organization;
import com.charityapp.charity_management.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface OrganizationRepository
        extends JpaRepository<Organization, Long> {

    Optional<Organization> findByUser(User user);

    List<Organization> findByApprovedFalse();
}