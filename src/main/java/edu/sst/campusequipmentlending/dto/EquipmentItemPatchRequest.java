package edu.sst.campusequipmentlending.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.List;

public class EquipmentItemPatchRequest {

    @Size(min = 2, max = 100)
    private String assetName;
    private boolean assetNameProvided;

    @Size(min = 5, max = 1000)
    private String description;
    private boolean descriptionProvided;

    @Size(max = 10)
    private List<@NotBlank @Size(min = 1, max = 40) String> equipmentCategories;
    private boolean equipmentCategoriesProvided;

    @Positive
    private Long ownerId;
    private boolean ownerIdProvided;

    public EquipmentItemPatchRequest() {
    }

    public String getAssetName() {
        return assetName;
    }

    public void setAssetName(String assetName) {
        this.assetName = assetName;
        this.assetNameProvided = true;
    }

    public boolean isAssetNameProvided() {
        return assetNameProvided;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
        this.descriptionProvided = true;
    }

    public boolean isDescriptionProvided() {
        return descriptionProvided;
    }

    public List<String> getEquipmentCategories() {
        return equipmentCategories;
    }

    public void setEquipmentCategories(List<String> equipmentCategories) {
        this.equipmentCategories = equipmentCategories;
        this.equipmentCategoriesProvided = true;
    }

    public boolean isEquipmentCategoriesProvided() {
        return equipmentCategoriesProvided;
    }

    public Long getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(Long ownerId) {
        this.ownerId = ownerId;
        this.ownerIdProvided = true;
    }

    public boolean isOwnerIdProvided() {
        return ownerIdProvided;
    }
}
