package edu.sst.campusequipmentlending.dto;

import java.util.List;

public class EquipmentItemPatchRequest {

    private String assetName;
    private boolean assetNameProvided;

    private String description;
    private boolean descriptionProvided;

    private List<String> equipmentCategories;
    private boolean equipmentCategoriesProvided;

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
