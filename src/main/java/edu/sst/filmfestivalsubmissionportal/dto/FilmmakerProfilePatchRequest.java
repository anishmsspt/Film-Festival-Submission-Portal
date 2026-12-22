package edu.sst.filmfestivalsubmissionportal.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.List;

/**
 * Request payload for partial update (PATCH) of a filmmaker profile.
 *
 * <p>Null-handling policy: {@code null} fields are treated as omitted and preserve the existing
 * stored values. Supplying an empty/blank string for {@code name} or {@code email} is rejected,
 * while supplying an empty list {@code []} for {@code tags} clears existing tags.
 */
public class FilmmakerProfilePatchRequest {

    @Pattern(regexp = ".*\\S.*", message = "Filmmaker name must not be blank")
    @Size(max = 150, message = "Filmmaker name must not exceed 150 characters")
    private String name;

    @Pattern(regexp = ".*\\S.*", message = "Contact email must not be blank")
    @Email(message = "Contact email must be a valid email address")
    @Size(max = 255, message = "Contact email must not exceed 255 characters")
    private String email;

    @Size(max = 2000, message = "Bio must not exceed 2000 characters")
    private String bio;

    private List<
            @NotBlank(message = "Tags must not be blank")
            @Size(max = 100, message = "Each tag must not exceed 100 characters")
            String> tags;

    public FilmmakerProfilePatchRequest() {
    }

    public FilmmakerProfilePatchRequest(String name, String email, String bio, List<String> tags) {
        this.name = name;
        this.email = email;
        this.bio = bio;
        this.tags = tags;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }

    public List<String> getTags() {
        return tags;
    }

    public void setTags(List<String> tags) {
        this.tags = tags;
    }
}
