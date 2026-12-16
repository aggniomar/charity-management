package com.charityapp.charity_management.controller;

import com.charityapp.charity_management.entity.Organization;
import com.charityapp.charity_management.entity.User;
import com.charityapp.charity_management.repository.UserRepository;
import com.charityapp.charity_management.service.OrganizationService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class OrganizationController {

    private final OrganizationService organizationService;
    private final UserRepository userRepository;

    public OrganizationController(
            OrganizationService organizationService,
            UserRepository userRepository) {

        this.organizationService = organizationService;
        this.userRepository = userRepository;
    }

    @GetMapping("/organization/register")
    public String showOrganizationForm(Model model) {

        model.addAttribute("organization",
                new Organization());

        return "organization-register";
    }

    @PostMapping("/organization/register")
    public String registerOrganization(
            @ModelAttribute Organization organization,
            Authentication authentication) {

        String email = authentication.getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow();

        organization.setUser(user);

        organizationService.saveOrganization(organization);

        return "redirect:/";
    }
}