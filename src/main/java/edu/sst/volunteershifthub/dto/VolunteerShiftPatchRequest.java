package edu.sst.volunteershifthub.dto;

import java.util.List;

/**
 * Partial update DTO for VolunteerShift.
 * Omitted or explicit null fields are treated as unchanged so existing persisted values are preserved.
 */
public class VolunteerShiftPatchRequest {

    private String title;
    private String description;
    private List<String> causeTags;
    private Long organizerId;

    public VolunteerShiftPatchRequest() {
    }

    public VolunteerShiftPatchRequest(String title, String description, List<String> causeTags, Long organizerId) {
        this.title = title;
        this.description = description;
        this.causeTags = causeTags;
        this.organizerId = organizerId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public List<String> getCauseTags() {
        return causeTags;
    }

    public void setCauseTags(List<String> causeTags) {
        this.causeTags = causeTags;
    }

    public Long getOrganizerId() {
        return organizerId;
    }

    public void setOrganizerId(Long organizerId) {
        this.organizerId = organizerId;
    }
}
