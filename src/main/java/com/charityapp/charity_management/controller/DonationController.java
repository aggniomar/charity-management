package com.charityapp.charity_management.controller;

import com.charityapp.charity_management.entity.Campaign;
import com.charityapp.charity_management.entity.Donation;
import com.charityapp.charity_management.entity.User;
import com.charityapp.charity_management.repository.CampaignRepository;
import com.charityapp.charity_management.repository.UserRepository;
import com.charityapp.charity_management.service.DonationService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

import com.charityapp.charity_management.repository.DonationRepository;

@Controller
public class DonationController {

    private final DonationService donationService;
    private final CampaignRepository campaignRepository;
    private final UserRepository userRepository;
    private final DonationRepository donationRepository;

    public DonationController(
            DonationService donationService,
            CampaignRepository campaignRepository,
            UserRepository userRepository,
            DonationRepository donationRepository) {

        this.donationService = donationService;
        this.campaignRepository = campaignRepository;
        this.userRepository = userRepository;
        this.donationRepository = donationRepository;
    }

    @GetMapping("/donate/{id}")
    public String showDonationForm(
            @PathVariable Long id,
            Model model) {

        Campaign campaign = campaignRepository.findById(id)
                .orElseThrow();

        model.addAttribute("campaign", campaign);

        model.addAttribute("donation", new Donation());

        return "donate";
    }

    @PostMapping("/donate/{id}")
    public String processDonation(
            @PathVariable Long id,
            @ModelAttribute Donation donation,
            Authentication authentication) {

        if (donation.getAmount() == null
                || donation.getAmount() <= 0) {

            return "redirect:/donate/" + id + "?invalidAmount";
        }

        Campaign campaign = campaignRepository.findById(id)
                .orElseThrow();

        String email = authentication.getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow();

        donation.setId(null);

        donation.setDonationDate(LocalDateTime.now());
        donation.setCampaign(campaign);

        donation.setUser(user);

        donationService.saveDonation(donation);

        return "redirect:/";
    }
    @GetMapping("/my-donations")
    public String userDonations(
            Authentication authentication,
            Model model) {

        String email = authentication.getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow();

        model.addAttribute(
                "donations",
                donationService.getUserDonations(user)
        );

        return "my-donations";
    }
    @GetMapping("/user/dashboard")
    public String userDashboard(
            Authentication authentication,
            Model model
    ) {

        User user = userRepository
                .findByEmail(authentication.getName())
                .orElseThrow();

        List<Donation> donations =
                donationRepository.findByUser(user);

        double totalDonated =
                donations.stream()
                        .mapToDouble(Donation::getAmount)
                        .sum();

        model.addAttribute("user", user);

        model.addAttribute("donations", donations);

        model.addAttribute("totalDonated", totalDonated);

        return "user-dashboard";
    }
}