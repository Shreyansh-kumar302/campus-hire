package com.campushire.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "drive_roles")
public class DriveRole {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private String companyName;

    @Column(nullable = false)
    private String universityName;

    @Column(nullable = false)
    private String location;

    @Column(nullable = false)
    private String stipend;

    @Column(nullable = false, length = 1000)
    private String requiredSkills;

    @Column(nullable = false)
    private boolean open = true;

    @Column(nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    public DriveRole() {}

    public DriveRole(String title, String companyName, String universityName, String location, String stipend, String requiredSkills) {
        this.title = title;
        this.companyName = companyName;
        this.universityName = universityName;
        this.location = location;
        this.stipend = stipend;
        this.requiredSkills = requiredSkills;
    }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getCompanyName() { return companyName; }
    public void setCompanyName(String companyName) { this.companyName = companyName; }
    public String getUniversityName() { return universityName; }
    public void setUniversityName(String universityName) { this.universityName = universityName; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public String getStipend() { return stipend; }
    public void setStipend(String stipend) { this.stipend = stipend; }
    public String getRequiredSkills() { return requiredSkills; }
    public void setRequiredSkills(String requiredSkills) { this.requiredSkills = requiredSkills; }
    public boolean isOpen() { return open; }
    public void setOpen(boolean open) { this.open = open; }
    public Instant getCreatedAt() { return createdAt; }
}
