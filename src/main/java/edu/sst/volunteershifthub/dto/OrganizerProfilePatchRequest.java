package edu.sst.volunteershifthub.dto;

import jakarta.validation.constraints.Email;

import java.util.List;

/**
 * Partial update DTO for OrganizerProfile.
 * Omitted or explicit null fields are treated as unchanged so existing persisted values are preserved.
 */
public class OrganizerProfilePatchRequest {

    private String organizationName;

    @Email(message = "Contact email must be a valid email address")
    private String email;

    private String mission;

    private List<String> causes;

    public OrganizerProfilePatchRequest() {
    }

    public OrganizerProfilePatchRequest(String organizationName, String email, String mission, List<String> causes) {
        this.organizationName = organizationName;
        this.email = email;
        this.mission = mission;
        this.causes = causes;
    }

    public String getOrganizationName() {
        return organizationName;
    }

    public void setOrganizationName(String organizationName) {
        this.organizationName = organizationName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getMission() {
        return mission;
    }

    public void setMission(String mission) {
        this.mission = mission;
    }

    public List<String> getCauses() {
        return causes;
    }

    public void setCauses(List<String> causes) {
        this.causes = causes;
    }
}
