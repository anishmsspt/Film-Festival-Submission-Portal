package edu.sst.filmfestivalsubmissionportal.entity;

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
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * JPA entity representing a film submission entry owned by a filmmaker profile.
 */
@Entity
@Table(name = "film_entries")
public class FilmEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Film title is required")
    @Size(max = 200, message = "Film title must not exceed 200 characters")
    @Column(nullable = false, length = 200)
    private String title;

    @Size(max = 4000, message = "Synopsis must not exceed 4000 characters")
    @Column(length = 4000)
    private String synopsis;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "film_entry_tags", joinColumns = @JoinColumn(name = "film_entry_id"))
    @Column(name = "tag", nullable = false, length = 100)
    private Set<String> tags = new LinkedHashSet<>();

    @NotNull(message = "Owner profile is required")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "owner_id", nullable = false)
    private FilmmakerProfile owner;

    public FilmEntry() {
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getSynopsis() {
        return synopsis;
    }

    public void setSynopsis(String synopsis) {
        this.synopsis = synopsis;
    }

    public Set<String> getTags() {
        return tags;
    }

    public void setTags(Set<String> tags) {
        this.tags = tags != null ? new LinkedHashSet<>(tags) : new LinkedHashSet<>();
    }

    public FilmmakerProfile getOwner() {
        return owner;
    }

    public void setOwner(FilmmakerProfile owner) {
        this.owner = owner;
    }
}
