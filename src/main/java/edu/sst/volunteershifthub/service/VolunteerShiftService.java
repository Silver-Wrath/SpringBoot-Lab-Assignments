package edu.sst.volunteershifthub.service;

import edu.sst.volunteershifthub.dto.VolunteerShiftCreateRequest;
import edu.sst.volunteershifthub.dto.VolunteerShiftPatchRequest;
import edu.sst.volunteershifthub.dto.VolunteerShiftReplaceRequest;
import edu.sst.volunteershifthub.dto.VolunteerShiftResponse;
import edu.sst.volunteershifthub.entity.OrganizerProfile;
import edu.sst.volunteershifthub.entity.VolunteerShift;
import edu.sst.volunteershifthub.repository.OrganizerProfileRepository;
import edu.sst.volunteershifthub.repository.VolunteerShiftRepository;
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
public class VolunteerShiftService {

    private final VolunteerShiftRepository volunteerShiftRepository;
    private final OrganizerProfileRepository organizerProfileRepository;

    public VolunteerShiftService(
            VolunteerShiftRepository volunteerShiftRepository,
            OrganizerProfileRepository organizerProfileRepository
    ) {
        this.volunteerShiftRepository = volunteerShiftRepository;
        this.organizerProfileRepository = organizerProfileRepository;
    }

    @Transactional
    public VolunteerShiftResponse create(VolunteerShiftCreateRequest request) {
        OrganizerProfile owner = organizerProfileRepository.findById(request.getOrganizerId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Organizer profile not found with id: " + request.getOrganizerId()));

        VolunteerShift shift = new VolunteerShift(
                requireNonBlank(request.getTitle(), "Shift title is required"),
                requireNonBlank(request.getDescription(), "Shift description is required"),
                normalizeTags(request.getCauseTags(), "At least one cause tag is required"),
                owner
        );

        VolunteerShift saved = volunteerShiftRepository.save(shift);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<VolunteerShiftResponse> findAll() {
        return volunteerShiftRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public VolunteerShiftResponse findById(Long id) {
        VolunteerShift shift = volunteerShiftRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Volunteer shift not found with id: " + id));
        return toResponse(shift);
    }

    @Transactional
    public VolunteerShiftResponse replace(Long id, VolunteerShiftReplaceRequest request) {
        VolunteerShift existing = volunteerShiftRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Volunteer shift not found with id: " + id));

        OrganizerProfile owner = organizerProfileRepository.findById(request.getOrganizerId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Organizer profile not found with id: " + request.getOrganizerId()));

        existing.setTitle(requireNonBlank(request.getTitle(), "Shift title is required"));
        existing.setDescription(requireNonBlank(request.getDescription(), "Shift description is required"));
        existing.setCauseTags(normalizeTags(request.getCauseTags(), "At least one cause tag is required"));
        existing.setOwner(owner);

        VolunteerShift saved = volunteerShiftRepository.save(existing);
        return toResponse(saved);
    }

    @Transactional
    public VolunteerShiftResponse patch(Long id, VolunteerShiftPatchRequest request) {
        VolunteerShift existing = volunteerShiftRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Volunteer shift not found with id: " + id));

        if (request.getTitle() != null) {
            existing.setTitle(requireNonBlank(request.getTitle(), "Shift title must not be blank"));
        }

        if (request.getDescription() != null) {
            existing.setDescription(requireNonBlank(request.getDescription(), "Shift description must not be blank"));
        }

        if (request.getCauseTags() != null) {
            existing.setCauseTags(normalizeTags(request.getCauseTags(), "Cause tags list must contain at least one non-blank tag"));
        }

        if (request.getOrganizerId() != null) {
            OrganizerProfile owner = organizerProfileRepository.findById(request.getOrganizerId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                            "Organizer profile not found with id: " + request.getOrganizerId()));
            existing.setOwner(owner);
        }

        VolunteerShift saved = volunteerShiftRepository.save(existing);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<VolunteerShiftResponse> searchByTag(String tag) {
        if (tag == null || tag.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Query parameter 'tag' must not be blank");
        }
        return volunteerShiftRepository.findDistinctByTag(tag.trim()).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<VolunteerShiftResponse> findByOwnerId(Long ownerId) {
        if (!organizerProfileRepository.existsById(ownerId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "Organizer profile not found with id: " + ownerId);
        }
        return volunteerShiftRepository.findByOwner_Id(ownerId).stream()
                .map(this::toResponse)
                .toList();
    }

    private String requireNonBlank(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
        }
        return value.trim();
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

    private VolunteerShiftResponse toResponse(VolunteerShift shift) {
        return new VolunteerShiftResponse(
                shift.getId(),
                shift.getTitle(),
                shift.getDescription(),
                new ArrayList<>(shift.getCauseTags()),
                shift.getOwner().getId()
        );
    }
}
