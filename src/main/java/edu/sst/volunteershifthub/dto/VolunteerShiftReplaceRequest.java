package edu.sst.volunteershifthub.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public class VolunteerShiftReplaceRequest {

    @NotBlank(message = "Shift title is required")
    private String title;

    @NotBlank(message = "Shift description is required")
    private String description;

    @NotEmpty(message = "At least one cause tag is required")
    private List<@NotBlank(message = "Cause tag must not be blank") String> causeTags;

    @NotNull(message = "Organizer ID is required")
    private Long organizerId;

    public VolunteerShiftReplaceRequest() {
    }

    public VolunteerShiftReplaceRequest(String title, String description, List<String> causeTags, Long organizerId) {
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
