package com.example.alaapp.models;

public class InstitutionModel {
    private String id;
    private String adminUserId;
    private String companyName;
    private String companyEmail;
    private String companyPhone;
    private String companyAddress;
    private String companyWebsite;

    // Required empty constructor
    public InstitutionModel() {}

    // Getters and setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getAdminUserId() { return adminUserId; }
    public void setAdminUserId(String adminUserId) { this.adminUserId = adminUserId; }

    public String getCompanyName() { return companyName; }
    public void setCompanyName(String companyName) { this.companyName = companyName; }

    public String getCompanyEmail() { return companyEmail; }
    public void setCompanyEmail(String companyEmail) { this.companyEmail = companyEmail; }

    public String getCompanyPhone() { return companyPhone; }
    public void setCompanyPhone(String companyPhone) { this.companyPhone = companyPhone; }

    public String getCompanyAddress() { return companyAddress; }
    public void setCompanyAddress(String companyAddress) { this.companyAddress = companyAddress; }

    public String getCompanyWebsite() { return companyWebsite; }
    public void setCompanyWebsite(String companyWebsite) { this.companyWebsite = companyWebsite; }

    // Data validation
    public boolean isValid() {
        return companyName != null && !companyName.isEmpty() &&
                companyEmail != null && !companyEmail.isEmpty() &&
                companyPhone != null && !companyPhone.isEmpty() &&
                companyAddress != null && !companyAddress.isEmpty();
    }

    // Format phone number
    public String getFormattedPhone() {
        if (companyPhone == null) return "";
        return companyPhone.replaceFirst("(\\d{3})(\\d{3})(\\d+)", "($1) $2-$3");
    }
}