package com.charityapp.charity_management.service;

import com.charityapp.charity_management.entity.Organization;
import com.charityapp.charity_management.entity.User;
import com.charityapp.charity_management.repository.OrganizationRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class OrganizationService {

    private final OrganizationRepository organizationRepository;

    public OrganizationService(
            OrganizationRepository organizationRepository) {

        this.organizationRepository = organizationRepository;
    }

    public Organization saveOrganization(
            Organization organization) {

        return organizationRepository.save(organization);
    }

    public Organization getOrganizationByUser(User user) {

        return organizationRepository.findByUser(user)
                .orElseThrow();
    }

    public List<Organization> getPendingOrganizations() {

        return organizationRepository.findByApprovedFalse();
    }

    public void approveOrganization(Long id) {

        Organization organization =
                organizationRepository.findById(id)
                        .orElseThrow();

        organization.setApproved(true);

        organizationRepository.save(organization);
    }
}