package edu.sst.volunteershifthub.dto;

import java.util.List;

public class VolunteerShiftResponse {

    private Long id;
    private String title;
    private String description;
    private List<String> causeTags;
    private Long organizerId;

    public VolunteerShiftResponse() {
    }

    public VolunteerShiftResponse(Long id, String title, String description, List<String> causeTags, Long organizerId) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.causeTags = causeTags;
        this.organizerId = organizerId;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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
