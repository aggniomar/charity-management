package com.charityapp.charity_management.repository;

import com.charityapp.charity_management.entity.Campaign;
import com.charityapp.charity_management.entity.Donation;
import com.charityapp.charity_management.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DonationRepository
        extends JpaRepository<Donation, Long> {

    List<Donation> findByUser(User user);

    void deleteByCampaign(Campaign campaign);

    void deleteByUser(User user);
}
