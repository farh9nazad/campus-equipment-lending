package edu.sst.campusequipmentlending.dto;

import java.util.List;

public class LendingDeskProfilePatchRequest {

    private String deskName;
    private boolean deskNameProvided;

    private String contactEmail;
    private boolean contactEmailProvided;

    private String equipmentSummary;
    private boolean equipmentSummaryProvided;

    private List<String> supportedCategories;
    private boolean supportedCategoriesProvided;

    public LendingDeskProfilePatchRequest() {
    }

    public String getDeskName() {
        return deskName;
    }

    public void setDeskName(String deskName) {
        this.deskName = deskName;
        this.deskNameProvided = true;
    }

    public boolean isDeskNameProvided() {
        return deskNameProvided;
    }

    public String getContactEmail() {
        return contactEmail;
    }

    public void setContactEmail(String contactEmail) {
        this.contactEmail = contactEmail;
        this.contactEmailProvided = true;
    }

    public boolean isContactEmailProvided() {
        return contactEmailProvided;
    }

    public String getEquipmentSummary() {
        return equipmentSummary;
    }

    public void setEquipmentSummary(String equipmentSummary) {
        this.equipmentSummary = equipmentSummary;
        this.equipmentSummaryProvided = true;
    }

    public boolean isEquipmentSummaryProvided() {
        return equipmentSummaryProvided;
    }

    public List<String> getSupportedCategories() {
        return supportedCategories;
    }

    public void setSupportedCategories(List<String> supportedCategories) {
        this.supportedCategories = supportedCategories;
        this.supportedCategoriesProvided = true;
    }

    public boolean isSupportedCategoriesProvided() {
        return supportedCategoriesProvided;
    }
}
