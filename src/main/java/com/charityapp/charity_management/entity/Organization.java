package com.charityapp.charity_management.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class Organization {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String organizationName;

    @Column(length = 1000)
    private String description;

    private boolean approved = false;

    @OneToOne
    @JoinColumn(name = "user_id")
    private User user;
}