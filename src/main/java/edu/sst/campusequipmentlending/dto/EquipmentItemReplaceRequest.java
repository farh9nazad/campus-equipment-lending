package edu.sst.campusequipmentlending.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public class EquipmentItemReplaceRequest {

    @NotBlank
    private String assetName;

    @NotBlank
    private String description;

    @NotEmpty
    private List<@NotBlank @Size(max = 100) String> equipmentCategories;

    @NotNull
    private Long ownerId;

    public EquipmentItemReplaceRequest() {
    }

    public String getAssetName() {
        return assetName;
    }

    public void setAssetName(String assetName) {
        this.assetName = assetName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public List<String> getEquipmentCategories() {
        return equipmentCategories;
    }

    public void setEquipmentCategories(List<String> equipmentCategories) {
        this.equipmentCategories = equipmentCategories;
    }

    public Long getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(Long ownerId) {
        this.ownerId = ownerId;
    }
}
