package edu.sst.campusequipmentlending.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public class LendingDeskProfileReplaceRequest {

    @NotBlank
    @Size(min = 2, max = 100)
    private String deskName;

    @NotBlank
    @Email
    @Size(max = 254)
    private String contactEmail;

    @NotBlank
    @Size(min = 5, max = 1000)
    private String equipmentSummary;

    @NotNull
    @Size(max = 10)
    private List<@NotBlank @Size(min = 1, max = 40) String> supportedCategories;

    public LendingDeskProfileReplaceRequest() {
    }

    public String getDeskName() {
        return deskName;
    }

    public void setDeskName(String deskName) {
        this.deskName = deskName;
    }

    public String getContactEmail() {
        return contactEmail;
    }

    public void setContactEmail(String contactEmail) {
        this.contactEmail = contactEmail;
    }

    public String getEquipmentSummary() {
        return equipmentSummary;
    }

    public void setEquipmentSummary(String equipmentSummary) {
        this.equipmentSummary = equipmentSummary;
    }

    public List<String> getSupportedCategories() {
        return supportedCategories;
    }

    public void setSupportedCategories(List<String> supportedCategories) {
        this.supportedCategories = supportedCategories;
    }
}
