package edu.sst.filmfestivalsubmissionportal.service;

import edu.sst.filmfestivalsubmissionportal.dto.FilmmakerProfileCreateRequest;
import edu.sst.filmfestivalsubmissionportal.dto.FilmmakerProfilePatchRequest;
import edu.sst.filmfestivalsubmissionportal.dto.FilmmakerProfileReplaceRequest;
import edu.sst.filmfestivalsubmissionportal.dto.FilmmakerProfileResponse;
import edu.sst.filmfestivalsubmissionportal.entity.FilmmakerProfile;
import edu.sst.filmfestivalsubmissionportal.repository.FilmmakerProfileRepository;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/**
 * Business logic for creating, retrieving, updating, and searching filmmaker profiles.
 */
@Service
public class FilmmakerProfileService {

    private final FilmmakerProfileRepository filmmakerProfileRepository;

    public FilmmakerProfileService(FilmmakerProfileRepository filmmakerProfileRepository) {
        this.filmmakerProfileRepository = filmmakerProfileRepository;
    }

    @Transactional
    public FilmmakerProfileResponse create(FilmmakerProfileCreateRequest request) {
        String email = request.getEmail().trim();
        if (filmmakerProfileRepository.findByEmailIgnoreCase(email).isPresent()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "A filmmaker profile with email '" + email + "' already exists");
        }

        FilmmakerProfile profile = new FilmmakerProfile();
        profile.setName(request.getName().trim());
        profile.setEmail(email);
        profile.setBio(trimOrNull(request.getBio()));
        profile.setTags(TagNormalizer.normalizeTags(request.getTags()));

        FilmmakerProfile saved = filmmakerProfileRepository.save(profile);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<FilmmakerProfileResponse> findAll() {
        return filmmakerProfileRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public FilmmakerProfileResponse findById(Long id) {
        FilmmakerProfile profile = getProfileOrThrow(id);
        return toResponse(profile);
    }

    @Transactional
    public FilmmakerProfileResponse replace(Long id, FilmmakerProfileReplaceRequest request) {
        FilmmakerProfile profile = getProfileOrThrow(id);
        String email = request.getEmail().trim();
        ensureEmailAvailableForProfile(email, id);

        profile.setName(request.getName().trim());
        profile.setEmail(email);
        profile.setBio(trimOrNull(request.getBio()));
        profile.setTags(TagNormalizer.normalizeTags(request.getTags()));

        FilmmakerProfile saved = filmmakerProfileRepository.save(profile);
        return toResponse(saved);
    }

    @Transactional
    public FilmmakerProfileResponse patch(Long id, FilmmakerProfilePatchRequest request) {
        FilmmakerProfile profile = getProfileOrThrow(id);

        if (request.getName() != null) {
            profile.setName(request.getName().trim());
        }
        if (request.getEmail() != null) {
            String email = request.getEmail().trim();
            ensureEmailAvailableForProfile(email, id);
            profile.setEmail(email);
        }
        if (request.getBio() != null) {
            profile.setBio(request.getBio().trim());
        }
        if (request.getTags() != null) {
            profile.setTags(TagNormalizer.normalizeTags(request.getTags()));
        }

        FilmmakerProfile saved = filmmakerProfileRepository.save(profile);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<FilmmakerProfileResponse> searchByTag(String tag) {
        if (tag == null || tag.isBlank()) {
            return List.of();
        }
        return filmmakerProfileRepository.findDistinctByTag(tag.trim()).stream()
                .map(this::toResponse)
                .toList();
    }

    private FilmmakerProfile getProfileOrThrow(Long id) {
        return filmmakerProfileRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Filmmaker profile not found with id: " + id));
    }

    private void ensureEmailAvailableForProfile(String email, Long currentProfileId) {
        filmmakerProfileRepository.findByEmailIgnoreCase(email)
                .filter(existing -> !existing.getId().equals(currentProfileId))
                .ifPresent(existing -> {
                    throw new ResponseStatusException(
                            HttpStatus.CONFLICT,
                            "A filmmaker profile with email '" + email + "' already exists");
                });
    }

    private String trimOrNull(String value) {
        return value != null ? value.trim() : null;
    }

    private FilmmakerProfileResponse toResponse(FilmmakerProfile profile) {
        return new FilmmakerProfileResponse(
                profile.getId(),
                profile.getName(),
                profile.getEmail(),
                profile.getBio(),
                List.copyOf(profile.getTags()));
    }
}
