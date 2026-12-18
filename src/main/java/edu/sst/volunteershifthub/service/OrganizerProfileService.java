package edu.sst.volunteershifthub.service;

import edu.sst.volunteershifthub.dto.OrganizerProfileCreateRequest;
import edu.sst.volunteershifthub.dto.OrganizerProfilePatchRequest;
import edu.sst.volunteershifthub.dto.OrganizerProfileReplaceRequest;
import edu.sst.volunteershifthub.dto.OrganizerProfileResponse;
import edu.sst.volunteershifthub.entity.OrganizerProfile;
import edu.sst.volunteershifthub.repository.OrganizerProfileRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
public class OrganizerProfileService {

    private final OrganizerProfileRepository organizerProfileRepository;

    public OrganizerProfileService(OrganizerProfileRepository organizerProfileRepository) {
        this.organizerProfileRepository = organizerProfileRepository;
    }

    @Transactional
    public OrganizerProfileResponse create(OrganizerProfileCreateRequest request) {
        String normalizedEmail = normalizeEmail(request.getEmail());
        if (organizerProfileRepository.findByEmailIgnoreCase(normalizedEmail).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "An organizer profile with email '" + normalizedEmail + "' already exists");
        }

        OrganizerProfile profile = new OrganizerProfile(
                requireNonBlank(request.getOrganizationName(), "Organization name is required"),
                normalizedEmail,
                requireNonBlank(request.getMission(), "Mission is required"),
                normalizeTags(request.getCauses(), "At least one cause tag is required")
        );

        OrganizerProfile saved = organizerProfileRepository.save(profile);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<OrganizerProfileResponse> findAll() {
        return organizerProfileRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public OrganizerProfileResponse findById(Long id) {
        OrganizerProfile profile = organizerProfileRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Organizer profile not found with id: " + id));
        return toResponse(profile);
    }

    @Transactional
    public OrganizerProfileResponse replace(Long id, OrganizerProfileReplaceRequest request) {
        OrganizerProfile existing = organizerProfileRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Organizer profile not found with id: " + id));

        String normalizedEmail = normalizeEmail(request.getEmail());
        organizerProfileRepository.findByEmailIgnoreCase(normalizedEmail)
                .filter(other -> !other.getId().equals(id))
                .ifPresent(other -> {
                    throw new ResponseStatusException(HttpStatus.CONFLICT,
                            "An organizer profile with email '" + normalizedEmail + "' already exists");
                });

        existing.setOrganizationName(requireNonBlank(request.getOrganizationName(), "Organization name is required"));
        existing.setEmail(normalizedEmail);
        existing.setMission(requireNonBlank(request.getMission(), "Mission is required"));
        existing.setCauses(normalizeTags(request.getCauses(), "At least one cause tag is required"));

        OrganizerProfile saved = organizerProfileRepository.save(existing);
        return toResponse(saved);
    }

    @Transactional
    public OrganizerProfileResponse patch(Long id, OrganizerProfilePatchRequest request) {
        OrganizerProfile existing = organizerProfileRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Organizer profile not found with id: " + id));

        if (request.getOrganizationName() != null) {
            existing.setOrganizationName(requireNonBlank(request.getOrganizationName(), "Organization name must not be blank"));
        }

        if (request.getEmail() != null) {
            String normalizedEmail = normalizeEmail(request.getEmail());
            organizerProfileRepository.findByEmailIgnoreCase(normalizedEmail)
                    .filter(other -> !other.getId().equals(id))
                    .ifPresent(other -> {
                        throw new ResponseStatusException(HttpStatus.CONFLICT,
                                "An organizer profile with email '" + normalizedEmail + "' already exists");
                    });
            existing.setEmail(normalizedEmail);
        }

        if (request.getMission() != null) {
            existing.setMission(requireNonBlank(request.getMission(), "Mission must not be blank"));
        }

        if (request.getCauses() != null) {
            existing.setCauses(normalizeTags(request.getCauses(), "Causes list must contain at least one non-blank tag"));
        }

        OrganizerProfile saved = organizerProfileRepository.save(existing);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<OrganizerProfileResponse> searchByTag(String tag) {
        if (tag == null || tag.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Query parameter 'tag' must not be blank");
        }
        return organizerProfileRepository.findDistinctByTag(tag.trim()).stream()
                .map(this::toResponse)
                .toList();
    }

    private String requireNonBlank(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
        }
        return value.trim();
    }

    private String normalizeEmail(String email) {
        if (email == null || email.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Contact email must not be blank");
        }
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private List<String> normalizeTags(List<String> tags, String emptyMessage) {
        if (tags == null || tags.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, emptyMessage);
        }
        Map<String, String> deduplicated = new LinkedHashMap<>();
        for (String tag : tags) {
            if (tag == null || tag.isBlank()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cause tags must not contain blank values");
            }
            String trimmed = tag.trim();
            deduplicated.putIfAbsent(trimmed.toLowerCase(Locale.ROOT), trimmed);
        }
        return new ArrayList<>(deduplicated.values());
    }

    private OrganizerProfileResponse toResponse(OrganizerProfile profile) {
        return new OrganizerProfileResponse(
                profile.getId(),
                profile.getOrganizationName(),
                profile.getEmail(),
                profile.getMission(),
                new ArrayList<>(profile.getCauses())
        );
    }
}
