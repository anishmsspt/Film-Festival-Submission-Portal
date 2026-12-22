package edu.sst.filmfestivalsubmissionportal.service;

import edu.sst.filmfestivalsubmissionportal.dto.FilmEntryCreateRequest;
import edu.sst.filmfestivalsubmissionportal.dto.FilmEntryPatchRequest;
import edu.sst.filmfestivalsubmissionportal.dto.FilmEntryReplaceRequest;
import edu.sst.filmfestivalsubmissionportal.dto.FilmEntryResponse;
import edu.sst.filmfestivalsubmissionportal.entity.FilmEntry;
import edu.sst.filmfestivalsubmissionportal.entity.FilmmakerProfile;
import edu.sst.filmfestivalsubmissionportal.repository.FilmEntryRepository;
import edu.sst.filmfestivalsubmissionportal.repository.FilmmakerProfileRepository;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/**
 * Business logic for creating, retrieving, updating, and searching film submission entries.
 */
@Service
public class FilmEntryService {

    private final FilmEntryRepository filmEntryRepository;
    private final FilmmakerProfileRepository filmmakerProfileRepository;

    public FilmEntryService(
            FilmEntryRepository filmEntryRepository,
            FilmmakerProfileRepository filmmakerProfileRepository) {
        this.filmEntryRepository = filmEntryRepository;
        this.filmmakerProfileRepository = filmmakerProfileRepository;
    }

    @Transactional
    public FilmEntryResponse create(FilmEntryCreateRequest request) {
        FilmmakerProfile owner = getOwnerOrThrow(request.getOwnerId());

        FilmEntry entry = new FilmEntry();
        entry.setTitle(request.getTitle().trim());
        entry.setSynopsis(trimOrNull(request.getSynopsis()));
        entry.setTags(TagNormalizer.normalizeTags(request.getTags()));
        entry.setOwner(owner);

        FilmEntry saved = filmEntryRepository.save(entry);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<FilmEntryResponse> findAll() {
        return filmEntryRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public FilmEntryResponse findById(Long id) {
        FilmEntry entry = getEntryOrThrow(id);
        return toResponse(entry);
    }

    @Transactional
    public FilmEntryResponse replace(Long id, FilmEntryReplaceRequest request) {
        FilmEntry entry = getEntryOrThrow(id);
        FilmmakerProfile owner = getOwnerOrThrow(request.getOwnerId());

        entry.setTitle(request.getTitle().trim());
        entry.setSynopsis(trimOrNull(request.getSynopsis()));
        entry.setTags(TagNormalizer.normalizeTags(request.getTags()));
        entry.setOwner(owner);

        FilmEntry saved = filmEntryRepository.save(entry);
        return toResponse(saved);
    }

    @Transactional
    public FilmEntryResponse patch(Long id, FilmEntryPatchRequest request) {
        FilmEntry entry = getEntryOrThrow(id);

        if (request.getTitle() != null) {
            entry.setTitle(request.getTitle().trim());
        }
        if (request.getSynopsis() != null) {
            entry.setSynopsis(request.getSynopsis().trim());
        }
        if (request.getTags() != null) {
            entry.setTags(TagNormalizer.normalizeTags(request.getTags()));
        }
        if (request.getOwnerId() != null) {
            FilmmakerProfile owner = getOwnerOrThrow(request.getOwnerId());
            entry.setOwner(owner);
        }

        FilmEntry saved = filmEntryRepository.save(entry);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<FilmEntryResponse> searchByTag(String tag) {
        if (tag == null || tag.isBlank()) {
            return List.of();
        }
        return filmEntryRepository.findDistinctByTag(tag.trim()).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<FilmEntryResponse> findByOwnerId(Long ownerId) {
        if (!filmmakerProfileRepository.existsById(ownerId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Filmmaker profile not found with id: " + ownerId);
        }
        return filmEntryRepository.findByOwner_Id(ownerId).stream()
                .map(this::toResponse)
                .toList();
    }

    private FilmEntry getEntryOrThrow(Long id) {
        return filmEntryRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Film entry not found with id: " + id));
    }

    private FilmmakerProfile getOwnerOrThrow(Long ownerId) {
        return filmmakerProfileRepository.findById(ownerId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Filmmaker profile not found with id: " + ownerId));
    }

    private String trimOrNull(String value) {
        return value != null ? value.trim() : null;
    }

    private FilmEntryResponse toResponse(FilmEntry entry) {
        return new FilmEntryResponse(
                entry.getId(),
                entry.getTitle(),
                entry.getSynopsis(),
                List.copyOf(entry.getTags()),
                entry.getOwner().getId());
    }
}
