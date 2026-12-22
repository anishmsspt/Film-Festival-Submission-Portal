package edu.sst.filmfestivalsubmissionportal.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.List;

/**
 * Request payload for full replacement (PUT) of a filmmaker profile's editable state.
 */
public class FilmmakerProfileReplaceRequest {

    @NotBlank(message = "Filmmaker name is required")
    @Size(max = 150, message = "Filmmaker name must not exceed 150 characters")
    private String name;

    @NotBlank(message = "Contact email is required")
    @Email(message = "Contact email must be a valid email address")
    @Size(max = 255, message = "Contact email must not exceed 255 characters")
    private String email;

    @Size(max = 2000, message = "Bio must not exceed 2000 characters")
    private String bio;

    private List<
            @NotBlank(message = "Tags must not be blank")
            @Size(max = 100, message = "Each tag must not exceed 100 characters")
            String> tags;

    public FilmmakerProfileReplaceRequest() {
    }

    public FilmmakerProfileReplaceRequest(String name, String email, String bio, List<String> tags) {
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
