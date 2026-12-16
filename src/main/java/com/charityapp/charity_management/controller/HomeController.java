package com.charityapp.charity_management.controller;

import com.charityapp.charity_management.service.CampaignService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class HomeController {

    private final CampaignService campaignService;

    public HomeController(
            CampaignService campaignService) {

        this.campaignService = campaignService;
    }

    @GetMapping("/")
    public String homePage(
            @RequestParam(required = false)
            String keyword,

            @RequestParam(required = false)
            String category,

            Model model) {

        if (keyword != null && !keyword.isEmpty()) {

            model.addAttribute(
                    "campaigns",
                    campaignService.searchCampaigns(keyword)
            );

        } else if (category != null
                && !category.isEmpty()) {

            model.addAttribute(
                    "campaigns",
                    campaignService.filterByCategory(category)
            );

        } else {

            model.addAttribute(
                    "campaigns",
                    campaignService.getAllCampaigns()
            );
        }

        return "home";
    }
}