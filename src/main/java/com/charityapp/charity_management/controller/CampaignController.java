package com.charityapp.charity_management.controller;

import com.charityapp.charity_management.entity.Campaign;
import com.charityapp.charity_management.entity.Organization;
import com.charityapp.charity_management.entity.Role;
import com.charityapp.charity_management.entity.User;

import com.charityapp.charity_management.repository.CampaignRepository;
import com.charityapp.charity_management.repository.DonationRepository;
import com.charityapp.charity_management.repository.OrganizationRepository;
import com.charityapp.charity_management.repository.UserRepository;

import com.charityapp.charity_management.service.CampaignService;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Locale;
import java.util.Set;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

@Controller
public class CampaignController {

    private static final Set<String> ALLOWED_IMAGE_EXTENSIONS =
            Set.of("jpg", "jpeg", "png", "gif", "webp", "jfif");

    private final CampaignService campaignService;
    private final UserRepository userRepository;
    private final OrganizationRepository organizationRepository;
    private final CampaignRepository campaignRepository;
    private final DonationRepository donationRepository;

    public CampaignController(
            CampaignService campaignService,
            UserRepository userRepository,
            OrganizationRepository organizationRepository,
            CampaignRepository campaignRepository,
            DonationRepository donationRepository
    ) {

        this.campaignService = campaignService;
        this.userRepository = userRepository;
        this.organizationRepository = organizationRepository;
        this.campaignRepository = campaignRepository;
        this.donationRepository = donationRepository;
    }

    // returns the logged-in user's organization, or null
    private Organization getCurrentOrganization(
            Authentication authentication
    ) {

        if (authentication == null) {

            return null;
        }

        User user = userRepository
                .findByEmail(authentication.getName())
                .orElse(null);

        if (user == null || user.getRole() != Role.ORGANIZATION) {

            return null;
        }

        return organizationRepository
                .findByUser(user)
                .orElse(null);
    }

    // returns the campaign only if it belongs to the logged-in organization
    private Campaign getOwnedCampaign(
            Long id,
            Authentication authentication
    ) {

        Organization organization =
                getCurrentOrganization(authentication);

        Campaign campaign =
                campaignRepository
                        .findById(id)
                        .orElse(null);

        if (organization == null
                || campaign == null
                || campaign.getOrganization() == null
                || !campaign.getOrganization().getId()
                .equals(organization.getId())) {

            return null;
        }

        return campaign;
    }

    @GetMapping("/campaign/create")
    public String showCampaignForm(
            Model model,
            Authentication authentication
    ) {

        Organization organization =
                getCurrentOrganization(authentication);

        if (organization == null || !organization.isApproved()) {

            return "redirect:/";
        }

        model.addAttribute("campaign", new Campaign());

        return "campaign-create";
    }

    @GetMapping("/organization/dashboard")
    public String organizationDashboard(
            Authentication authentication,
            Model model
    ) {

        Organization organization =
                getCurrentOrganization(authentication);

        if (organization == null) {

            return "redirect:/";
        }

        List<Campaign> campaigns =
                campaignRepository
                        .findByOrganization(organization);

        model.addAttribute("organization", organization);

        model.addAttribute("campaigns", campaigns);

        return "organization-dashboard";
    }

    @PostMapping("/campaign/create")
    public String saveCampaign(

            @ModelAttribute Campaign campaign,

            @RequestParam(value = "imageFile", required = false)
            MultipartFile imageFile,

            Authentication authentication

    ) throws IOException {

        Organization organization =
                getCurrentOrganization(authentication);

        if (organization == null || !organization.isApproved()) {

            return "redirect:/";
        }

        if (imageFile != null && !imageFile.isEmpty()) {

            String fileName = buildSafeFileName(
                    imageFile.getOriginalFilename()
            );

            if (fileName == null) {

                return "redirect:/campaign/create?invalidImage";
            }

            Path uploadPath =
                    Paths.get("uploads");

            if (!Files.exists(uploadPath)) {

                Files.createDirectories(uploadPath);
            }

            Files.copy(
                    imageFile.getInputStream(),
                    uploadPath.resolve(fileName),
                    StandardCopyOption.REPLACE_EXISTING
            );

            campaign.setImageUrl(fileName);
        }

        campaign.setId(null);

        campaign.setCurrentAmount(0.0);

        campaign.setOrganization(organization);

        campaignService.saveCampaign(campaign);

        return "redirect:/organization/dashboard";
    }

    // keeps only the base name, safe characters and an image extension
    private String buildSafeFileName(String originalFilename) {

        String cleaned = StringUtils.cleanPath(
                originalFilename == null ? "" : originalFilename
        );

        cleaned = StringUtils.getFilename(cleaned.replace("\\", "/"));

        if (cleaned == null || cleaned.isBlank()) {

            return null;
        }

        String extension = StringUtils.getFilenameExtension(cleaned);

        if (extension == null
                || !ALLOWED_IMAGE_EXTENSIONS.contains(
                extension.toLowerCase(Locale.ROOT))) {

            return null;
        }

        String safeName = cleaned.replaceAll("[^A-Za-z0-9._-]", "_");

        return System.currentTimeMillis() + "_" + safeName;
    }

    @GetMapping("/campaign/edit/{id}")
    public String showEditForm(
            @PathVariable Long id,
            Model model,
            Authentication authentication
    ) {

        Campaign campaign =
                getOwnedCampaign(id, authentication);

        if (campaign == null) {

            return "redirect:/organization/dashboard";
        }

        model.addAttribute("campaign", campaign);

        return "campaign-edit";
    }

    @PostMapping("/campaign/update/{id}")
    public String updateCampaign(
            @PathVariable Long id,
            @ModelAttribute Campaign updatedCampaign,
            Authentication authentication
    ) {

        Campaign campaign =
                getOwnedCampaign(id, authentication);

        if (campaign == null) {

            return "redirect:/organization/dashboard";
        }

        campaign.setTitle(
                updatedCampaign.getTitle()
        );

        campaign.setDescription(
                updatedCampaign.getDescription()
        );

        campaign.setCategory(
                updatedCampaign.getCategory()
        );

        campaign.setTargetAmount(
                updatedCampaign.getTargetAmount()
        );

        campaign.setDeadline(
                updatedCampaign.getDeadline()
        );

        campaignRepository.save(campaign);

        return "redirect:/organization/dashboard";
    }

    @PostMapping("/campaign/delete/{id}")
    @Transactional
    public String deleteCampaign(
            @PathVariable Long id,
            Authentication authentication
    ) {

        Campaign campaign =
                getOwnedCampaign(id, authentication);

        if (campaign == null) {

            return "redirect:/organization/dashboard";
        }

        donationRepository.deleteByCampaign(campaign);

        campaignRepository.delete(campaign);

        return "redirect:/organization/dashboard";
    }
}
