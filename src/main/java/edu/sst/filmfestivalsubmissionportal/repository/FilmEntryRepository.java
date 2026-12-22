package edu.sst.filmfestivalsubmissionportal.repository;

import edu.sst.filmfestivalsubmissionportal.entity.FilmEntry;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * Repository for {@link FilmEntry} persistence, owner filtering, and tag searches.
 */
public interface FilmEntryRepository extends JpaRepository<FilmEntry, Long> {

    @Query("SELECT DISTINCT f FROM FilmEntry f JOIN f.tags t WHERE LOWER(t) = LOWER(:tag)")
    List<FilmEntry> findDistinctByTag(@Param("tag") String tag);

    List<FilmEntry> findByOwner_Id(Long ownerId);
}
