package edu.sst.campusequipmentlending.service;

import edu.sst.campusequipmentlending.dto.EquipmentItemCreateRequest;
import edu.sst.campusequipmentlending.dto.EquipmentItemPatchRequest;
import edu.sst.campusequipmentlending.dto.EquipmentItemReplaceRequest;
import edu.sst.campusequipmentlending.dto.EquipmentItemResponse;
import edu.sst.campusequipmentlending.entity.EquipmentItem;
import edu.sst.campusequipmentlending.entity.LendingDeskProfile;
import edu.sst.campusequipmentlending.repository.EquipmentItemRepository;
import edu.sst.campusequipmentlending.repository.LendingDeskProfileRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;

@Service
@Transactional
public class EquipmentItemService {

    private final EquipmentItemRepository repository;
    private final LendingDeskProfileRepository profileRepository;

    public EquipmentItemService(EquipmentItemRepository repository,
                                LendingDeskProfileRepository profileRepository) {
        this.repository = repository;
        this.profileRepository = profileRepository;
    }

    public EquipmentItemResponse create(EquipmentItemCreateRequest request) {
        LendingDeskProfile owner = getOwner(request.getOwnerId());
        EquipmentItem item = new EquipmentItem();
        applyFullState(item, request.getAssetName(), request.getDescription(),
                request.getEquipmentCategories(), owner);
        return toResponse(repository.save(item));
    }

    @Transactional(readOnly = true)
    public List<EquipmentItemResponse> findAll() {
        return repository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public EquipmentItemResponse findById(Long id) {
        return toResponse(getItem(id));
    }

    public EquipmentItemResponse replace(Long id, EquipmentItemReplaceRequest request) {
        EquipmentItem item = getItem(id);
        LendingDeskProfile owner = getOwner(request.getOwnerId());
        applyFullState(item, request.getAssetName(), request.getDescription(),
                request.getEquipmentCategories(), owner);
        return toResponse(repository.save(item));
    }

    public EquipmentItemResponse patch(Long id, EquipmentItemPatchRequest request) {
        EquipmentItem item = getItem(id);

        if (request.isAssetNameProvided()) {
            requireText(request.getAssetName(), "assetName");
            item.setAssetName(request.getAssetName().trim());
        }
        if (request.isDescriptionProvided()) {
            requireText(request.getDescription(), "description");
            item.setDescription(request.getDescription().trim());
        }
        if (request.isEquipmentCategoriesProvided()) {
            item.setEquipmentCategories(normalizeCategories(request.getEquipmentCategories()));
        }
        if (request.isOwnerIdProvided()) {
            item.setOwner(getOwner(request.getOwnerId()));
        }

        return toResponse(repository.save(item));
    }

    @Transactional(readOnly = true)
    public List<EquipmentItemResponse> searchByTag(String tag) {
        requireSearchTag(tag);
        return repository.findDistinctByTag(tag.trim()).stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<EquipmentItemResponse> findByOwnerId(Long ownerId) {
        getOwner(ownerId);
        return repository.findByOwner_Id(ownerId).stream().map(this::toResponse).toList();
    }

    private EquipmentItem getItem(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Listing not found"));
    }

    private LendingDeskProfile getOwner(Long ownerId) {
        if (ownerId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "ownerId is required");
        }
        return profileRepository.findById(ownerId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Owner not found"));
    }

    private void applyFullState(EquipmentItem item, String assetName, String description,
                                List<String> categories, LendingDeskProfile owner) {
        requireText(assetName, "assetName");
        requireText(description, "description");
        item.setAssetName(assetName.trim());
        item.setDescription(description.trim());
        item.setEquipmentCategories(normalizeCategories(categories));
        item.setOwner(owner);
    }

    private void requireText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, fieldName + " must not be blank");
        }
    }

    private void requireSearchTag(String tag) {
        if (tag == null || tag.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "tag must not be blank");
        }
    }

    private List<String> normalizeCategories(List<String> categories) {
        if (categories == null || categories.isEmpty()
                || categories.stream().anyMatch(value -> value == null || value.isBlank())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "equipmentCategories must contain at least one non-blank value");
        }
        return new ArrayList<>(categories.stream().map(String::trim).toList());
    }

    private EquipmentItemResponse toResponse(EquipmentItem item) {
        EquipmentItemResponse response = new EquipmentItemResponse();
        response.setId(item.getId());
        response.setAssetName(item.getAssetName());
        response.setDescription(item.getDescription());
        response.setEquipmentCategories(new ArrayList<>(item.getEquipmentCategories()));
        response.setOwnerId(item.getOwner().getId());
        return response;
    }
}
