package com.charityapp.charity_management.service;

import com.charityapp.charity_management.entity.Campaign;
import com.charityapp.charity_management.repository.CampaignRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CampaignService {

    private final CampaignRepository campaignRepository;

    public CampaignService(
            CampaignRepository campaignRepository) {

        this.campaignRepository = campaignRepository;
    }

    public Campaign saveCampaign(Campaign campaign) {

        return campaignRepository.save(campaign);
    }

    public List<Campaign> getAllCampaigns() {

        return campaignRepository.findAll();
    }

    public List<Campaign> searchCampaigns(String keyword) {

        return campaignRepository
                .findByTitleContainingIgnoreCaseOrCategoryContainingIgnoreCase(
                        keyword,
                        keyword
                );
    }

    public List<Campaign> filterByCategory(
            String category) {

        return campaignRepository
                .findByCategoryIgnoreCase(category);
    }
}