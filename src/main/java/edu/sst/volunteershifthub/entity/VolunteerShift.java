package edu.sst.volunteershifthub.entity;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "volunteer_shifts")
public class VolunteerShift {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "title", nullable = false)
    private String title;

    @Column(name = "description", nullable = false, length = 2000)
    private String description;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "volunteer_shift_tags", joinColumns = @JoinColumn(name = "shift_id"))
    @Column(name = "tag", nullable = false)
    private List<String> causeTags = new ArrayList<>();

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "organizer_id", nullable = false)
    private OrganizerProfile owner;

    public VolunteerShift() {
    }

    public VolunteerShift(String title, String description, List<String> causeTags, OrganizerProfile owner) {
        this.title = title;
        this.description = description;
        this.causeTags = causeTags != null ? new ArrayList<>(causeTags) : new ArrayList<>();
        this.owner = owner;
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
        if (this.causeTags == null) {
            this.causeTags = new ArrayList<>();
        }
        this.causeTags.clear();
        if (causeTags != null) {
            this.causeTags.addAll(causeTags);
        }
    }

    public OrganizerProfile getOwner() {
        return owner;
    }

    public void setOwner(OrganizerProfile owner) {
        this.owner = owner;
    }
}
