package edu.sst.campusequipmentlending.service;

import edu.sst.campusequipmentlending.dto.LendingDeskProfileCreateRequest;
import edu.sst.campusequipmentlending.dto.LendingDeskProfilePageResponse;
import edu.sst.campusequipmentlending.dto.LendingDeskProfilePatchRequest;
import edu.sst.campusequipmentlending.dto.LendingDeskProfileReplaceRequest;
import edu.sst.campusequipmentlending.dto.LendingDeskProfileResponse;
import edu.sst.campusequipmentlending.entity.LendingDeskProfile;
import edu.sst.campusequipmentlending.exception.DuplicateLendingDeskProfileEmailException;
import edu.sst.campusequipmentlending.exception.InvalidRequestException;
import edu.sst.campusequipmentlending.exception.LendingDeskProfileNotFoundException;
import edu.sst.campusequipmentlending.repository.LendingDeskProfileRepository;
import org.springframework.dao.DataIntegrityViolationException;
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
public class LendingDeskProfileService {

    private final LendingDeskProfileRepository repository;

    public LendingDeskProfileService(LendingDeskProfileRepository repository) {
        this.repository = repository;
    }

    public LendingDeskProfileResponse create(LendingDeskProfileCreateRequest request) {
        ensureEmailAvailable(request.getContactEmail(), null);

        LendingDeskProfile profile = new LendingDeskProfile();
        applyFullState(profile, request.getDeskName(), request.getContactEmail(),
                request.getEquipmentSummary(), request.getSupportedCategories());
        return toResponse(save(profile));
    }

    @Transactional(readOnly = true)
    public LendingDeskProfilePageResponse findAll(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "id"));
        Page<LendingDeskProfile> result = repository.findAll(pageable);
        return toPageResponse(result, page, size);
    }

    @Transactional(readOnly = true)
    public LendingDeskProfileResponse findById(Long id) {
        return toResponse(getProfile(id));
    }

    public LendingDeskProfileResponse replace(Long id, LendingDeskProfileReplaceRequest request) {
        LendingDeskProfile profile = getProfile(id);
        ensureEmailAvailable(request.getContactEmail(), id);
        applyFullState(profile, request.getDeskName(), request.getContactEmail(),
                request.getEquipmentSummary(), request.getSupportedCategories());
        return toResponse(save(profile));
    }

    public LendingDeskProfileResponse patch(Long id, LendingDeskProfilePatchRequest request) {
        LendingDeskProfile profile = getProfile(id);

        if (request.isDeskNameProvided()) {
            if (request.getDeskName() == null) {
                throw new InvalidRequestException("deskName must not be null");
            }
            requireText(request.getDeskName(), "deskName");
            profile.setDeskName(request.getDeskName().trim());
        }
        if (request.isContactEmailProvided()) {
            if (request.getContactEmail() == null) {
                throw new InvalidRequestException("contactEmail must not be null");
            }
            requireEmail(request.getContactEmail());
            ensureEmailAvailable(request.getContactEmail(), id);
            profile.setContactEmail(request.getContactEmail().trim());
        }
        if (request.isEquipmentSummaryProvided()) {
            if (request.getEquipmentSummary() == null) {
                throw new InvalidRequestException("equipmentSummary must not be null");
            }
            requireText(request.getEquipmentSummary(), "equipmentSummary");
            profile.setEquipmentSummary(request.getEquipmentSummary().trim());
        }
        if (request.isSupportedCategoriesProvided()) {
            if (request.getSupportedCategories() == null) {
                throw new InvalidRequestException("supportedCategories must not be null");
            }
            profile.setSupportedCategories(normalizeCategories(request.getSupportedCategories()));
        }

        return toResponse(save(profile));
    }

    @Transactional(readOnly = true)
    public LendingDeskProfilePageResponse searchByTag(String tag, int page, int size) {
        requireSearchTag(tag);
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "id"));
        Page<LendingDeskProfile> result = repository.findDistinctByTag(tag.trim(), pageable);
        return toPageResponse(result, page, size);
    }

    private LendingDeskProfile getProfile(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new LendingDeskProfileNotFoundException("Lending desk profile not found: " + id));
    }

    private void ensureEmailAvailable(String email, Long currentProfileId) {
        repository.findByEmailIgnoreCase(email).ifPresent(existing -> {
            if (currentProfileId == null || !existing.getId().equals(currentProfileId)) {
                throw new DuplicateLendingDeskProfileEmailException("Contact email already exists");
            }
        });
    }

    private LendingDeskProfile save(LendingDeskProfile profile) {
        try {
            return repository.saveAndFlush(profile);
        } catch (DataIntegrityViolationException ex) {
            throw new DuplicateLendingDeskProfileEmailException("Contact email already exists");
        }
    }

    private void applyFullState(LendingDeskProfile profile, String deskName, String contactEmail,
                                String equipmentSummary, List<String> supportedCategories) {
        requireText(deskName, "deskName");
        requireEmail(contactEmail);
        requireText(equipmentSummary, "equipmentSummary");

        profile.setDeskName(deskName.trim());
        profile.setContactEmail(contactEmail.trim());
        profile.setEquipmentSummary(equipmentSummary.trim());
        profile.setSupportedCategories(normalizeCategories(supportedCategories));
    }

    private void requireText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new InvalidRequestException(fieldName + " must not be blank");
        }
    }

    private void requireEmail(String email) {
        requireText(email, "contactEmail");
        String value = email.trim();
        int at = value.indexOf('@');
        if (at <= 0 || at != value.lastIndexOf('@') || at == value.length() - 1) {
            throw new InvalidRequestException("contactEmail must be a valid email");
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
            throw new InvalidRequestException("supportedCategories must not be null");
        }
        if (categories.size() > 10) {
            throw new InvalidRequestException("supportedCategories must have at most 10 items");
        }
        List<String> normalized = new ArrayList<>();
        for (String value : categories) {
            if (value == null || value.isBlank()) {
                throw new InvalidRequestException("supportedCategories must contain non-blank values");
            }
            String trimmed = value.trim();
            if (trimmed.length() > 40) {
                throw new InvalidRequestException("supportedCategories items must be at most 40 characters");
            }
            normalized.add(trimmed);
        }
        return normalized;
    }

    private LendingDeskProfilePageResponse toPageResponse(Page<LendingDeskProfile> result, int requestedPage, int requestedSize) {
        List<LendingDeskProfileResponse> content = result.getContent().stream().map(this::toResponse).toList();
        int totalPages = result.getTotalPages();
        boolean isFirst = requestedPage == 0;
        boolean isLast = totalPages == 0 || requestedPage >= totalPages - 1;
        if (requestedPage >= totalPages && totalPages > 0) {
            // out of range page: return empty content but keep totals
            content = List.of();
            isFirst = false;
            isLast = true;
        }
        if (totalPages == 0) {
            isFirst = true;
            isLast = true;
        }
        return new LendingDeskProfilePageResponse(
                content,
                requestedPage,
                requestedSize,
                result.getTotalElements(),
                totalPages,
                isFirst,
                isLast
        );
    }

    private LendingDeskProfileResponse toResponse(LendingDeskProfile profile) {
        LendingDeskProfileResponse response = new LendingDeskProfileResponse();
        response.setId(profile.getId());
        response.setDeskName(profile.getDeskName());
        response.setContactEmail(profile.getContactEmail());
        response.setEquipmentSummary(profile.getEquipmentSummary());
        response.setSupportedCategories(new ArrayList<>(profile.getSupportedCategories()));
        return response;
    }
}
