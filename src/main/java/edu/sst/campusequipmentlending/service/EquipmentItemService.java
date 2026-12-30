package edu.sst.campusequipmentlending.service;

import edu.sst.campusequipmentlending.dto.EquipmentItemCreateRequest;
import edu.sst.campusequipmentlending.dto.EquipmentItemPageResponse;
import edu.sst.campusequipmentlending.dto.EquipmentItemPatchRequest;
import edu.sst.campusequipmentlending.dto.EquipmentItemReplaceRequest;
import edu.sst.campusequipmentlending.dto.EquipmentItemResponse;
import edu.sst.campusequipmentlending.entity.EquipmentItem;
import edu.sst.campusequipmentlending.entity.LendingDeskProfile;
import edu.sst.campusequipmentlending.exception.EquipmentItemNotFoundException;
import edu.sst.campusequipmentlending.exception.InvalidRequestException;
import edu.sst.campusequipmentlending.exception.LendingDeskProfileNotFoundException;
import edu.sst.campusequipmentlending.repository.EquipmentItemRepository;
import edu.sst.campusequipmentlending.repository.LendingDeskProfileRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
    public EquipmentItemPageResponse findAll(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "id"));
        Page<EquipmentItem> result = repository.findAll(pageable);
        return toPageResponse(result, page, size);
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
            if (request.getAssetName() == null) {
                throw new InvalidRequestException("assetName must not be null");
            }
            requireText(request.getAssetName(), "assetName");
            item.setAssetName(request.getAssetName().trim());
        }
        if (request.isDescriptionProvided()) {
            if (request.getDescription() == null) {
                throw new InvalidRequestException("description must not be null");
            }
            requireText(request.getDescription(), "description");
            item.setDescription(request.getDescription().trim());
        }
        if (request.isEquipmentCategoriesProvided()) {
            if (request.getEquipmentCategories() == null) {
                throw new InvalidRequestException("equipmentCategories must not be null");
            }
            item.setEquipmentCategories(normalizeCategories(request.getEquipmentCategories()));
        }
        if (request.isOwnerIdProvided()) {
            if (request.getOwnerId() == null) {
                throw new InvalidRequestException("ownerId must not be null");
            }
            item.setOwner(getOwner(request.getOwnerId()));
        }

        return toResponse(repository.save(item));
    }

    @Transactional(readOnly = true)
    public EquipmentItemPageResponse searchByTag(String tag, int page, int size) {
        requireSearchTag(tag);
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "id"));
        Page<EquipmentItem> result = repository.findDistinctByTag(tag.trim(), pageable);
        return toPageResponse(result, page, size);
    }

    @Transactional(readOnly = true)
    public EquipmentItemPageResponse findByOwnerId(Long ownerId, int page, int size) {
        getOwner(ownerId);
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "id"));
        Page<EquipmentItem> result = repository.findByOwner_Id(ownerId, pageable);
        return toPageResponse(result, page, size);
    }

    private EquipmentItem getItem(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new EquipmentItemNotFoundException("Equipment item not found: " + id));
    }

    private LendingDeskProfile getOwner(Long ownerId) {
        if (ownerId == null) {
            throw new InvalidRequestException("ownerId is required");
        }
        if (ownerId <= 0) {
            throw new InvalidRequestException("ownerId must be positive");
        }
        return profileRepository.findById(ownerId)
                .orElseThrow(() -> new LendingDeskProfileNotFoundException("Lending desk profile not found: " + ownerId));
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
            throw new InvalidRequestException(fieldName + " must not be blank");
        }
    }

    private void requireSearchTag(String tag) {
        if (tag == null || tag.trim().isEmpty()) {
            throw new InvalidRequestException("tag must not be blank");
        }
        if (tag.trim().length() > 40) {
            throw new InvalidRequestException("tag must be at most 40 characters");
        }
    }

    private List<String> normalizeCategories(List<String> categories) {
        if (categories == null) {
            throw new InvalidRequestException("equipmentCategories must not be null");
        }
        if (categories.size() > 10) {
            throw new InvalidRequestException("equipmentCategories must have at most 10 items");
        }
        List<String> normalized = new ArrayList<>();
        for (String value : categories) {
            if (value == null || value.isBlank()) {
                throw new InvalidRequestException("equipmentCategories must contain non-blank values");
            }
            String trimmed = value.trim();
            if (trimmed.length() > 40) {
                throw new InvalidRequestException("equipmentCategories items must be at most 40 characters");
            }
            normalized.add(trimmed);
        }
        return normalized;
    }

    private EquipmentItemPageResponse toPageResponse(Page<EquipmentItem> result, int requestedPage, int requestedSize) {
        List<EquipmentItemResponse> content = result.getContent().stream().map(this::toResponse).toList();
        int totalPages = result.getTotalPages();
        boolean isFirst = requestedPage == 0;
        boolean isLast = totalPages == 0 || requestedPage >= totalPages - 1;
        if (requestedPage >= totalPages && totalPages > 0) {
            content = List.of();
            isFirst = false;
            isLast = true;
        }
        if (totalPages == 0) {
            isFirst = true;
            isLast = true;
        }
        return new EquipmentItemPageResponse(
                content,
                requestedPage,
                requestedSize,
                result.getTotalElements(),
                totalPages,
                isFirst,
                isLast
        );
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
