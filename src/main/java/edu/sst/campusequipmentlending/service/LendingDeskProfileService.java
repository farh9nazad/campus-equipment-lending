package edu.sst.campusequipmentlending.service;

import edu.sst.campusequipmentlending.dto.LendingDeskProfileCreateRequest;
import edu.sst.campusequipmentlending.dto.LendingDeskProfilePatchRequest;
import edu.sst.campusequipmentlending.dto.LendingDeskProfileReplaceRequest;
import edu.sst.campusequipmentlending.dto.LendingDeskProfileResponse;
import edu.sst.campusequipmentlending.entity.LendingDeskProfile;
import edu.sst.campusequipmentlending.repository.LendingDeskProfileRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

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
        if (repository.findByEmailIgnoreCase(request.getContactEmail()).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Contact email already exists");
        }

        LendingDeskProfile profile = new LendingDeskProfile();
        applyFullState(profile, request.getDeskName(), request.getContactEmail(),
                request.getEquipmentSummary(), request.getSupportedCategories());
        return toResponse(repository.save(profile));
    }

    @Transactional(readOnly = true)
    public List<LendingDeskProfileResponse> findAll() {
        return repository.findAll().stream().map(this::toResponse).toList();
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
        return toResponse(repository.save(profile));
    }

    public LendingDeskProfileResponse patch(Long id, LendingDeskProfilePatchRequest request) {
        LendingDeskProfile profile = getProfile(id);

        if (request.isDeskNameProvided()) {
            requireText(request.getDeskName(), "deskName");
            profile.setDeskName(request.getDeskName().trim());
        }
        if (request.isContactEmailProvided()) {
            requireEmail(request.getContactEmail());
            ensureEmailAvailable(request.getContactEmail(), id);
            profile.setContactEmail(request.getContactEmail().trim());
        }
        if (request.isEquipmentSummaryProvided()) {
            requireText(request.getEquipmentSummary(), "equipmentSummary");
            profile.setEquipmentSummary(request.getEquipmentSummary().trim());
        }
        if (request.isSupportedCategoriesProvided()) {
            profile.setSupportedCategories(normalizeCategories(request.getSupportedCategories()));
        }

        return toResponse(repository.save(profile));
    }

    @Transactional(readOnly = true)
    public List<LendingDeskProfileResponse> searchByTag(String tag) {
        requireSearchTag(tag);
        return repository.findDistinctByTag(tag.trim()).stream().map(this::toResponse).toList();
    }

    private LendingDeskProfile getProfile(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Profile not found"));
    }

    private void ensureEmailAvailable(String email, Long currentProfileId) {
        repository.findByEmailIgnoreCase(email).ifPresent(existing -> {
            if (!existing.getId().equals(currentProfileId)) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Contact email already exists");
            }
        });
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
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, fieldName + " must not be blank");
        }
    }

    private void requireEmail(String email) {
        requireText(email, "contactEmail");
        String value = email.trim();
        int at = value.indexOf('@');
        if (at <= 0 || at != value.lastIndexOf('@') || at == value.length() - 1) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "contactEmail must be a valid email");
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
                    "supportedCategories must contain at least one non-blank value");
        }
        return new ArrayList<>(categories.stream().map(String::trim).toList());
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
