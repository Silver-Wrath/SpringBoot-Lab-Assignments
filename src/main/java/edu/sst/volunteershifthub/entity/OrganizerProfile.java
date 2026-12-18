package edu.sst.volunteershifthub.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "organizer_profiles")
public class OrganizerProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "organization_name", nullable = false)
    private String organizationName;

    @Column(name = "email", nullable = false, unique = true)
    private String email;

    @Column(name = "mission", nullable = false, length = 2000)
    private String mission;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "organizer_profile_causes", joinColumns = @JoinColumn(name = "profile_id"))
    @Column(name = "cause", nullable = false)
    private List<String> causes = new ArrayList<>();

    @OneToMany(mappedBy = "owner", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<VolunteerShift> shifts = new ArrayList<>();

    public OrganizerProfile() {
    }

    public OrganizerProfile(String organizationName, String email, String mission, List<String> causes) {
        this.organizationName = organizationName;
        this.email = email;
        this.mission = mission;
        this.causes = causes != null ? new ArrayList<>(causes) : new ArrayList<>();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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
        if (this.causes == null) {
            this.causes = new ArrayList<>();
        }
        this.causes.clear();
        if (causes != null) {
            this.causes.addAll(causes);
        }
    }

    public List<VolunteerShift> getShifts() {
        return shifts;
    }

    public void setShifts(List<VolunteerShift> shifts) {
        if (this.shifts == null) {
            this.shifts = new ArrayList<>();
        }
        this.shifts.clear();
        if (shifts != null) {
            this.shifts.addAll(shifts);
        }
    }
}
