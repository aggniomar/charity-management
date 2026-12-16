package com.charityapp.charity_management.service;

import com.charityapp.charity_management.entity.Campaign;
import com.charityapp.charity_management.entity.Donation;
import com.charityapp.charity_management.entity.User;
import com.charityapp.charity_management.repository.CampaignRepository;
import com.charityapp.charity_management.repository.DonationRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DonationService {

    private final DonationRepository donationRepository;
    private final CampaignRepository campaignRepository;

    public DonationService(
            DonationRepository donationRepository,
            CampaignRepository campaignRepository) {

        this.donationRepository = donationRepository;
        this.campaignRepository = campaignRepository;
    }

    public Donation saveDonation(Donation donation) {

        Campaign campaign = donation.getCampaign();

        campaign.setCurrentAmount(
                campaign.getCurrentAmount()
                        + donation.getAmount()
        );

        campaignRepository.save(campaign);

        return donationRepository.save(donation);
    }

    public List<Donation> getUserDonations(User user) {

        return donationRepository.findByUser(user);
    }
}