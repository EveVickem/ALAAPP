package com.example.alaapp.models;

public class CompanyDetails {
    private String companyName;
    private String companyEmail;
    private String companyPhone;
    private String companyAddress;
    private String companyWebsite;
    private String adminUserId; // To link details to the admin who added them

    // Default constructor (required by Firebase)
    public CompanyDetails() {
    }

    public CompanyDetails(String companyName, String companyEmail, String companyPhone, String companyAddress, String companyWebsite, String adminUserId) {
        this.companyName = companyName;
        this.companyEmail = companyEmail;
        this.companyPhone = companyPhone;
        this.companyAddress = companyAddress;
        this.companyWebsite = companyWebsite;
        this.adminUserId = adminUserId;
    }

    public String getCompanyName() {
        return companyName;
    }

    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }

    public String getCompanyEmail() {
        return companyEmail;
    }

    public void setCompanyEmail(String companyEmail) {
        this.companyEmail = companyEmail;
    }

    public String getCompanyPhone() {
        return companyPhone;
    }

    public void setCompanyPhone(String companyPhone) {
        this.companyPhone = companyPhone;
    }

    public String getCompanyAddress() {
        return companyAddress;
    }

    public void setCompanyAddress(String companyAddress) {
        this.companyAddress = companyAddress;
    }

    public String getCompanyWebsite() {
        return companyWebsite;
    }

    public void setCompanyWebsite(String companyWebsite) {
        this.companyWebsite = companyWebsite;
    }

    public String getAdminUserId() {
        return adminUserId;
    }

    public void setAdminUserId(String adminUserId) {
        this.adminUserId = adminUserId;
    }
}