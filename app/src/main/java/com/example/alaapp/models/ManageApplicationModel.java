package com.example.alaapp.models;

public class ManageApplicationModel {
    private String applicationId;
    private String studentName;
    private String companyName;
    private String status; // Pending, Approved, Rejected

    public ManageApplicationModel() {} // Required for Firebase

    public ManageApplicationModel(String applicationId, String studentName, String companyName, String status) {
        this.applicationId = applicationId;
        this.studentName = studentName;
        this.companyName = companyName;
        this.status = status;
    }

    public String getApplicationId() { return applicationId; }
    public String getStudentName() { return studentName; }
    public String getCompanyName() { return companyName; }
    public String getStatus() { return status; }
}
