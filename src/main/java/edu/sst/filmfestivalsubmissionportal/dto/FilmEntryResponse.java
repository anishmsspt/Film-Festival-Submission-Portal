package edu.sst.filmfestivalsubmissionportal.dto;

import java.util.List;

/**
 * Response DTO representing a film entry returned by the API.
 */
public class FilmEntryResponse {

    private Long id;
    private String title;
    private String synopsis;
    private List<String> tags;
    private Long ownerId;

    public FilmEntryResponse() {
    }

    public FilmEntryResponse(Long id, String title, String synopsis, List<String> tags, Long ownerId) {
        this.id = id;
        this.title = title;
        this.synopsis = synopsis;
        this.tags = tags;
        this.ownerId = ownerId;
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

    public String getSynopsis() {
        return synopsis;
    }

    public void setSynopsis(String synopsis) {
        this.synopsis = synopsis;
    }

    public List<String> getTags() {
        return tags;
    }

    public void setTags(List<String> tags) {
        this.tags = tags;
    }

    public Long getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(Long ownerId) {
        this.ownerId = ownerId;
    }
}
