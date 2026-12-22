package edu.sst.filmfestivalsubmissionportal;

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import edu.sst.filmfestivalsubmissionportal.dto.FilmEntryCreateRequest;
import edu.sst.filmfestivalsubmissionportal.dto.FilmEntryPatchRequest;
import edu.sst.filmfestivalsubmissionportal.dto.FilmEntryReplaceRequest;
import edu.sst.filmfestivalsubmissionportal.dto.FilmmakerProfileCreateRequest;
import edu.sst.filmfestivalsubmissionportal.dto.FilmmakerProfilePatchRequest;
import edu.sst.filmfestivalsubmissionportal.dto.FilmmakerProfileReplaceRequest;
import edu.sst.filmfestivalsubmissionportal.repository.FilmEntryRepository;
import edu.sst.filmfestivalsubmissionportal.repository.FilmmakerProfileRepository;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class FilmFestivalPortalIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private FilmEntryRepository filmEntryRepository;

    @Autowired
    private FilmmakerProfileRepository filmmakerProfileRepository;

    @BeforeEach
    void cleanDatabase() {
        filmEntryRepository.deleteAll();
        filmmakerProfileRepository.deleteAll();
    }

    @Test
    void filmmakerProfileLifecycleAndSearchScenarios() throws Exception {
        Long miraId = createProfile(
                "Mira Sen",
                "mira@example.test",
                "Independent documentary filmmaker",
                List.of("documentary", "indie"));

        mockMvc.perform(get("/api/profiles/{id}", miraId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(miraId.intValue())))
                .andExpect(jsonPath("$.name", is("Mira Sen")))
                .andExpect(jsonPath("$.email", is("mira@example.test")))
                .andExpect(jsonPath("$.bio", is("Independent documentary filmmaker")))
                .andExpect(jsonPath("$.tags", containsInAnyOrder("documentary", "indie")));

        mockMvc.perform(get("/api/profiles"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id", is(miraId.intValue())));

        // Search exact lowercase and uppercase, reject partial substring, handle nonexistent tag
        mockMvc.perform(get("/api/profiles/search").param("tag", "documentary"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id", is(miraId.intValue())));

        mockMvc.perform(get("/api/profiles/search").param("tag", "DOCUMENTARY"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id", is(miraId.intValue())));

        mockMvc.perform(get("/api/profiles/search").param("tag", "doc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));

        mockMvc.perform(get("/api/profiles/search").param("tag", "nonexistent"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));

        // Duplicate email (exact and case-variant) -> 409 Conflict
        FilmmakerProfileCreateRequest duplicate = new FilmmakerProfileCreateRequest(
                "Duplicate Mira",
                "MIRA@EXAMPLE.TEST",
                "Duplicate",
                List.of("drama"));
        mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(duplicate)))
                .andExpect(status().isConflict());

        // Replace (PUT) preserves ID and replaces complete editable state
        FilmmakerProfileReplaceRequest replaceRequest = new FilmmakerProfileReplaceRequest(
                "Mira Sen-Roy",
                "mira.roy@example.test",
                "Updated full bio",
                List.of("documentary"));
        mockMvc.perform(put("/api/profiles/{id}", miraId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(replaceRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(miraId.intValue())))
                .andExpect(jsonPath("$.name", is("Mira Sen-Roy")))
                .andExpect(jsonPath("$.email", is("mira.roy@example.test")))
                .andExpect(jsonPath("$.bio", is("Updated full bio")))
                .andExpect(jsonPath("$.tags", containsInAnyOrder("documentary")));

        // Patch (PATCH) modifies only bio and preserves name, email, and tags
        FilmmakerProfilePatchRequest patchRequest = new FilmmakerProfilePatchRequest(
                null,
                null,
                "Patched bio only",
                null);
        mockMvc.perform(patch("/api/profiles/{id}", miraId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(patchRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(miraId.intValue())))
                .andExpect(jsonPath("$.name", is("Mira Sen-Roy")))
                .andExpect(jsonPath("$.email", is("mira.roy@example.test")))
                .andExpect(jsonPath("$.bio", is("Patched bio only")))
                .andExpect(jsonPath("$.tags", containsInAnyOrder("documentary")));

        // Nonexistent ID -> 404 Not Found
        mockMvc.perform(get("/api/profiles/{id}", 999999L))
                .andExpect(status().isNotFound());
    }

    @Test
    void filmEntryLifecycleOwnerRelationshipAndSearchScenarios() throws Exception {
        Long miraId = createProfile(
                "Mira Sen",
                "mira@example.test",
                "Independent documentary filmmaker",
                List.of("documentary"));
        Long secondOwnerId = createProfile(
                "Arjun Rao",
                "arjun@example.test",
                "Experimental director",
                List.of("experimental"));

        Long nightMarketId = createListing(
                "Night Market",
                "Short documentary about an evening market.",
                List.of("short-film", "documentary"),
                miraId);

        mockMvc.perform(get("/api/listings/{id}", nightMarketId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(nightMarketId.intValue())))
                .andExpect(jsonPath("$.title", is("Night Market")))
                .andExpect(jsonPath("$.synopsis", is("Short documentary about an evening market.")))
                .andExpect(jsonPath("$.tags", containsInAnyOrder("short-film", "documentary")))
                .andExpect(jsonPath("$.ownerId", is(miraId.intValue())));

        mockMvc.perform(get("/api/listings"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        // Search complete tags case-insensitively and reject partial substring
        mockMvc.perform(get("/api/listings/search").param("tag", "short-film"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id", is(nightMarketId.intValue())));

        mockMvc.perform(get("/api/listings/search").param("tag", "SHORT-FILM"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id", is(nightMarketId.intValue())));

        mockMvc.perform(get("/api/listings/search").param("tag", "short"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));

        mockMvc.perform(get("/api/listings/search").param("tag", "nonexistent"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));

        // Retrieve listings by owner
        mockMvc.perform(get("/api/listings/by-owner/{ownerId}", miraId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id", is(nightMarketId.intValue())));

        // Unknown owner -> 404 Not Found
        mockMvc.perform(get("/api/listings/by-owner/{ownerId}", 999999L))
                .andExpect(status().isNotFound());

        // Patch only synopsis -> preserves title, tags, ownerId
        FilmEntryPatchRequest patchRequest = new FilmEntryPatchRequest(
                null,
                "Updated synopsis only.",
                null,
                null);
        mockMvc.perform(patch("/api/listings/{id}", nightMarketId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(patchRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(nightMarketId.intValue())))
                .andExpect(jsonPath("$.title", is("Night Market")))
                .andExpect(jsonPath("$.synopsis", is("Updated synopsis only.")))
                .andExpect(jsonPath("$.tags", containsInAnyOrder("short-film", "documentary")))
                .andExpect(jsonPath("$.ownerId", is(miraId.intValue())));

        // Replace (PUT) preserves ID and validates owner reference
        FilmEntryReplaceRequest replaceRequest = new FilmEntryReplaceRequest(
                "Night Market (Director's Cut)",
                "Extended edition.",
                List.of("feature"),
                secondOwnerId);
        mockMvc.perform(put("/api/listings/{id}", nightMarketId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(replaceRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(nightMarketId.intValue())))
                .andExpect(jsonPath("$.title", is("Night Market (Director's Cut)")))
                .andExpect(jsonPath("$.ownerId", is(secondOwnerId.intValue())))
                .andExpect(jsonPath("$.tags", containsInAnyOrder("feature")));

        // Original owner now has 0 listings (200 OK with empty array)
        mockMvc.perform(get("/api/listings/by-owner/{ownerId}", miraId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));

        // Multiple listings belonging to same owner + PATCH owner transfer
        Long secondFilmId = createListing(
                "Harbor Lights",
                "Portraits at dawn.",
                List.of("short-film"),
                miraId);
        Long thirdFilmId = createListing(
                "Monsoon Roof",
                "Soundscape study.",
                List.of("documentary"),
                miraId);

        mockMvc.perform(get("/api/listings/by-owner/{ownerId}", miraId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));

        // Patch ownerId back from secondOwnerId to miraId
        mockMvc.perform(patch("/api/listings/{id}", nightMarketId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new FilmEntryPatchRequest(null, null, null, miraId))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ownerId", is(miraId.intValue())))
                .andExpect(jsonPath("$.title", is("Night Market (Director's Cut)")));

        mockMvc.perform(get("/api/listings/by-owner/{ownerId}", miraId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(3)));

        // Verify distinct results even if tags have mixed-case duplicates on create
        Long multiTagFilm = createListing(
                "Rain Study",
                "Test distinct.",
                List.of("Documentary", "short-film"),
                secondOwnerId);
        mockMvc.perform(get("/api/listings/search").param("tag", "DOCUMENTARY"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[*].id", containsInAnyOrder(thirdFilmId.intValue(), multiTagFilm.intValue())));
        mockMvc.perform(get("/api/listings/{id}", secondFilmId))
                .andExpect(status().isOk());
    }

    @Test
    void validationAndErrorStatusCodes() throws Exception {
        // Missing / blank required fields and invalid email -> 400 Bad Request
        mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"\",\"email\":\"not-an-email\"}"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"   \",\"email\":\"valid@example.test\"}"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Valid\",\"email\":\"valid2@example.test\",\"tags\":[\"   \"]}"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(post("/api/listings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"\",\"ownerId\":null}"))
                .andExpect(status().isBadRequest());

        // Nonexistent owner on listing creation -> 404 Not Found
        FilmEntryCreateRequest missingOwnerListing = new FilmEntryCreateRequest(
                "Orphan Film",
                "Synopsis",
                List.of("drama"),
                999999L);
        mockMvc.perform(post("/api/listings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(missingOwnerListing)))
                .andExpect(status().isNotFound());

        // Nonexistent listing ID -> 404 Not Found
        mockMvc.perform(get("/api/listings/{id}", 999999L))
                .andExpect(status().isNotFound());

        // Duplicate email on PUT and PATCH -> 409 Conflict
        Long profileId = createProfile("Valid User", "valid@example.test", "Bio", List.of("drama"));
        Long otherProfileId = createProfile("Other User", "other@example.test", "Bio", List.of("indie"));

        mockMvc.perform(put("/api/profiles/{id}", otherProfileId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new FilmmakerProfileReplaceRequest("Other User", "VALID@example.test", null, null))))
                .andExpect(status().isConflict());

        mockMvc.perform(patch("/api/profiles/{id}", otherProfileId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"valid@example.test\"}"))
                .andExpect(status().isConflict());

        // Patch with blank name, invalid email, or blank listing title -> 400 Bad Request
        mockMvc.perform(patch("/api/profiles/{id}", profileId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"   \"}"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(patch("/api/profiles/{id}", profileId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"bad-email\"}"))
                .andExpect(status().isBadRequest());

        Long listingId = createListing("Valid Film", "Synopsis", List.of("drama"), profileId);
        mockMvc.perform(patch("/api/listings/{id}", listingId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"   \"}"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(put("/api/listings/{id}", listingId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new FilmEntryReplaceRequest("Updated", null, List.of(), 999999L))))
                .andExpect(status().isNotFound());

        // Blank search tag -> 200 OK with empty array
        mockMvc.perform(get("/api/profiles/search").param("tag", "   "))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    private Long createProfile(String name, String email, String bio, List<String> tags) throws Exception {
        FilmmakerProfileCreateRequest request = new FilmmakerProfileCreateRequest(name, email, bio, tags);
        MvcResult result = mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", notNullValue()))
                .andReturn();
        JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
        return json.get("id").asLong();
    }

    private Long createListing(String title, String synopsis, List<String> tags, Long ownerId) throws Exception {
        FilmEntryCreateRequest request = new FilmEntryCreateRequest(title, synopsis, tags, ownerId);
        MvcResult result = mockMvc.perform(post("/api/listings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", notNullValue()))
                .andReturn();
        JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
        return json.get("id").asLong();
    }
}
