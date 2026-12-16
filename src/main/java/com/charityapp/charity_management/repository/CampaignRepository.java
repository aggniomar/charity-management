package com.charityapp.charity_management.repository;

import com.charityapp.charity_management.entity.Campaign;
import org.springframework.data.jpa.repository.JpaRepository;
import com.charityapp.charity_management.entity.Organization;
import java.util.List;

public interface CampaignRepository
        extends JpaRepository<Campaign, Long> {

    List<Campaign> findByTitleContainingIgnoreCase(
            String title
    );

    List<Campaign> findByCategoryIgnoreCase(
            String category
    );

    List<Campaign> findByTitleContainingIgnoreCaseOrCategoryContainingIgnoreCase(
            String title,
            String category
    );

    List<Campaign> findByOrganization(Organization organization);
}