package com.charityapp.charity_management.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Entity
@Table(name = "campaigns")
@Getter
@Setter
public class Campaign {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    @Column(length = 2000)
    private String description;

    private String imageUrl;

    private Double targetAmount;

    private Double currentAmount = 0.0;

    private String category;

    private LocalDate deadline;



    @ManyToOne
    @JoinColumn(name = "organization_id")
    private Organization organization;

    public int getProgressPercentage() {

        if (targetAmount == null || targetAmount == 0) {
            return 0;
        }

        return (int) ((currentAmount / targetAmount) * 100);
    }
}