package com.charityapp.charity_management.controller;

import com.charityapp.charity_management.entity.Campaign;
import com.charityapp.charity_management.entity.Organization;
import com.charityapp.charity_management.entity.User;

import com.charityapp.charity_management.repository.CampaignRepository;
import com.charityapp.charity_management.repository.DonationRepository;
import com.charityapp.charity_management.repository.OrganizationRepository;
import com.charityapp.charity_management.repository.UserRepository;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final OrganizationRepository organizationRepository;
    private final UserRepository userRepository;
    private final CampaignRepository campaignRepository;
    private final DonationRepository donationRepository;

    public AdminController(
            OrganizationRepository organizationRepository,
            UserRepository userRepository,
            CampaignRepository campaignRepository,
            DonationRepository donationRepository
    ) {

        this.organizationRepository = organizationRepository;
        this.userRepository = userRepository;
        this.campaignRepository = campaignRepository;
        this.donationRepository = donationRepository;
    }

    // =====================================
    // CASCADE HELPERS
    // (donations -> campaigns -> organization -> user)
    // =====================================

    private void removeCampaign(Campaign campaign) {

        donationRepository.deleteByCampaign(campaign);

        campaignRepository.delete(campaign);
    }

    private void removeOrganization(Organization organization) {

        campaignRepository
                .findByOrganization(organization)
                .forEach(this::removeCampaign);

        organizationRepository.delete(organization);
    }

    // =====================================
    // ADMIN DASHBOARD
    // =====================================

    @GetMapping("/dashboard")
    public String adminDashboard(Model model) {

        List<Organization> organizations =
                organizationRepository.findAll();

        List<User> users =
                userRepository.findAll();

        List<Campaign> campaigns =
                campaignRepository.findAll();

        long pendingOrganizations =
                organizations.stream()
                        .filter(org -> !org.isApproved())
                        .count();

        model.addAttribute("organizations", organizations);

        model.addAttribute("users", users);

        model.addAttribute("campaigns", campaigns);

        model.addAttribute(
                "pendingOrganizations",
                pendingOrganizations
        );

        return "admin-dashboard";
    }

    // =====================================
    // ORGANIZATION REQUESTS PAGE
    // =====================================

    @GetMapping("/organizations")
    public String adminOrganizations(Model model) {

        List<Organization> organizations =
                organizationRepository.findAll();

        model.addAttribute("organizations", organizations);

        return "admin-organizations";
    }

    // =====================================
    // APPROVE ORGANIZATION
    // =====================================

    @PostMapping("/organization/{id}/approve")
    public String approveOrganization(
            @PathVariable Long id
    ) {

        Organization organization =
                organizationRepository
                        .findById(id)
                        .orElseThrow();

        organization.setApproved(true);

        organizationRepository.save(organization);

        return "redirect:/admin/organizations";
    }

    // =====================================
    // REJECT ORGANIZATION
    // =====================================

    @PostMapping("/organization/{id}/reject")
    @Transactional
    public String rejectOrganization(
            @PathVariable Long id
    ) {

        organizationRepository
                .findById(id)
                .ifPresent(this::removeOrganization);

        return "redirect:/admin/organizations";
    }

    // =====================================
    // DELETE ORGANIZATION
    // =====================================

    @PostMapping("/organization/{id}/delete")
    @Transactional
    public String deleteOrganization(
            @PathVariable Long id
    ) {

        organizationRepository
                .findById(id)
                .ifPresent(this::removeOrganization);

        return "redirect:/admin/dashboard";
    }

    // =====================================
    // EDIT ORGANIZATION
    // =====================================

    @GetMapping("/organization/{id}/edit")
    public String editOrganizationPage(
            @PathVariable Long id,
            Model model
    ) {

        Organization organization =
                organizationRepository
                        .findById(id)
                        .orElseThrow();

        model.addAttribute("organization", organization);

        return "edit-organization";
    }

    @PostMapping("/organization/{id}/update")
    public String updateOrganization(
            @PathVariable Long id,
            @ModelAttribute Organization updatedOrganization
    ) {

        Organization organization =
                organizationRepository
                        .findById(id)
                        .orElseThrow();

        organization.setOrganizationName(
                updatedOrganization.getOrganizationName()
        );

        organization.setDescription(
                updatedOrganization.getDescription()
        );

        organizationRepository.save(organization);

        return "redirect:/admin/dashboard";
    }

    // =====================================
    // DELETE USER
    // =====================================

    @PostMapping("/user/{id}/delete")
    @Transactional
    public String deleteUser(
            @PathVariable Long id,
            Authentication authentication
    ) {

        User user =
                userRepository
                        .findById(id)
                        .orElse(null);

        // an admin cannot delete their own account
        if (user == null
                || user.getEmail().equals(authentication.getName())) {

            return "redirect:/admin/dashboard";
        }

        donationRepository.deleteByUser(user);

        organizationRepository
                .findByUser(user)
                .ifPresent(this::removeOrganization);

        userRepository.delete(user);

        return "redirect:/admin/dashboard";
    }

    // =====================================
    // EDIT USER PAGE
    // =====================================

    @GetMapping("/user/{id}/edit")
    public String editUserPage(
            @PathVariable Long id,
            Model model
    ) {

        User user =
                userRepository
                        .findById(id)
                        .orElseThrow();

        model.addAttribute("user", user);

        return "edit-user";
    }

    // =====================================
    // UPDATE USER
    // =====================================

    @PostMapping("/user/{id}/update")
    public String updateUser(
            @PathVariable Long id,
            @ModelAttribute User updatedUser
    ) {

        User user =
                userRepository
                        .findById(id)
                        .orElseThrow();

        user.setFullName(updatedUser.getFullName());

        user.setEmail(updatedUser.getEmail());

        user.setRole(updatedUser.getRole());

        userRepository.save(user);

        return "redirect:/admin/dashboard";
    }

    // =====================================
    // DELETE CAMPAIGN
    // =====================================

    @PostMapping("/campaign/{id}/delete")
    @Transactional
    public String deleteCampaign(
            @PathVariable Long id
    ) {

        campaignRepository
                .findById(id)
                .ifPresent(this::removeCampaign);

        return "redirect:/admin/dashboard";
    }
}
