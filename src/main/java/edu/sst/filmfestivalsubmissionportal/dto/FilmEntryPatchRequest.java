package edu.sst.filmfestivalsubmissionportal.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.util.List;

/**
 * Request payload for partial update (PATCH) of a film entry.
 *
 * <p>Null-handling policy: {@code null} fields are treated as omitted and preserve existing stored
 * values. Supplying a blank string for {@code title} is rejected, while supplying an empty list
 * {@code []} for {@code tags} clears existing tags.
 */
public class FilmEntryPatchRequest {

    @Pattern(regexp = ".*\\S.*", message = "Film title must not be blank")
    @Size(max = 200, message = "Film title must not exceed 200 characters")
    private String title;

    @Size(max = 4000, message = "Synopsis must not exceed 4000 characters")
    private String synopsis;

    private List<
            @NotBlank(message = "Tags must not be blank")
            @Size(max = 100, message = "Each tag must not exceed 100 characters")
            String> tags;

    @Positive(message = "Owner ID must be positive")
    private Long ownerId;

    public FilmEntryPatchRequest() {
    }

    public FilmEntryPatchRequest(String title, String synopsis, List<String> tags, Long ownerId) {
        this.title = title;
        this.synopsis = synopsis;
        this.tags = tags;
        this.ownerId = ownerId;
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
