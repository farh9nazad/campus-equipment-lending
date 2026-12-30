package edu.sst.campusequipmentlending.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public class LendingDeskProfilePatchRequest {

    @Size(min = 2, max = 100)
    private String deskName;
    private boolean deskNameProvided;

    @Email
    @Size(max = 254)
    private String contactEmail;
    private boolean contactEmailProvided;

    @Size(min = 5, max = 1000)
    private String equipmentSummary;
    private boolean equipmentSummaryProvided;

    @Size(max = 10)
    private List<@NotBlank @Size(min = 1, max = 40) String> supportedCategories;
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
