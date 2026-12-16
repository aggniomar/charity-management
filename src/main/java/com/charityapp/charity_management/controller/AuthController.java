package com.charityapp.charity_management.controller;

import com.charityapp.charity_management.entity.Organization;
import com.charityapp.charity_management.entity.Role;
import com.charityapp.charity_management.entity.User;
import com.charityapp.charity_management.repository.OrganizationRepository;
import com.charityapp.charity_management.repository.UserRepository;
import com.charityapp.charity_management.service.UserService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class AuthController {

    private final UserService userService;

    private final OrganizationRepository organizationRepository;

    private final UserRepository userRepository;

    public AuthController(
            UserService userService,
            OrganizationRepository organizationRepository,
            UserRepository userRepository
    ) {

        this.userService = userService;

        this.organizationRepository = organizationRepository;

        this.userRepository = userRepository;
    }

    @GetMapping("/register")
    public String showRegisterForm(Model model) {

        model.addAttribute("user", new User());

        return "register";
    }

    @PostMapping("/register")
    public String registerUser(
            @ModelAttribute User user,
            Model model
    ) {

        // only donor (USER) or ORGANIZATION accounts can self-register
        if (user.getRole() != Role.ORGANIZATION) {

            user.setRole(Role.USER);
        }

        if (userRepository.findByEmail(user.getEmail()).isPresent()) {

            user.setPassword(null);

            model.addAttribute("user", user);

            model.addAttribute(
                    "error",
                    "An account with this email already exists."
            );

            return "register";
        }

        userService.registerUser(user);

        if (user.getRole() == Role.ORGANIZATION) {

            Organization organization =
                    new Organization();

            organization.setOrganizationName(
                    user.getFullName()
            );

            organization.setDescription(
                    "Pending organization approval"
            );

            organization.setApproved(false);

            organization.setUser(user);

            organizationRepository.save(organization);
        }

        return "redirect:/login?registered";
    }

    @GetMapping("/login")
    public String loginPage() {

        return "login";
    }
}
