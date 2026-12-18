package edu.sst.volunteershifthub;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:volunteershifthub_test;DB_CLOSE_DELAY=-1",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
class VolunteerShiftHubIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void fullLab02WorkflowAndErrorCases() throws Exception {
        // 1. Create River Cleanup Collective (201 Created)
        String profilePayload = """
                {
                  "organizationName": "River Cleanup Collective",
                  "email": "river-team@example.test",
                  "mission": "Organizes riverside cleanups",
                  "causes": ["environment"]
                }
                """;

        MvcResult profileResult = mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(profilePayload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.organizationName").value("River Cleanup Collective"))
                .andExpect(jsonPath("$.email").value("river-team@example.test"))
                .andExpect(jsonPath("$.mission").value("Organizes riverside cleanups"))
                .andExpect(jsonPath("$.causes", containsInAnyOrder("environment")))
                .andReturn();

        JsonNode profileJson = objectMapper.readTree(profileResult.getResponse().getContentAsString());
        long ownerId = profileJson.get("id").asLong();

        // 2. Duplicate contact email (case-insensitive) returns 409 Conflict
        String duplicateEmailPayload = """
                {
                  "organizationName": "Duplicate Org",
                  "email": "RIVER-TEAM@EXAMPLE.TEST",
                  "mission": "Another mission",
                  "causes": ["community"]
                }
                """;
        mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(duplicateEmailPayload))
                .andExpect(status().isConflict());

        // 3. Existing owner with no listings returns empty array (200 OK)
        mockMvc.perform(get("/api/listings/by-owner/{ownerId}", ownerId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));

        // 4. Create Riverside sorting shift under that profile (201 Created)
        String shiftPayload = """
                {
                  "title": "Riverside sorting shift",
                  "description": "Saturday 09:00 at the east entrance",
                  "causeTags": ["cleanup"],
                  "organizerId": %d
                }
                """.formatted(ownerId);

        MvcResult shiftResult = mockMvc.perform(post("/api/listings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(shiftPayload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.title").value("Riverside sorting shift"))
                .andExpect(jsonPath("$.description").value("Saturday 09:00 at the east entrance"))
                .andExpect(jsonPath("$.causeTags", containsInAnyOrder("cleanup")))
                .andExpect(jsonPath("$.organizerId").value(ownerId))
                .andReturn();

        long shiftId = objectMapper.readTree(shiftResult.getResponse().getContentAsString()).get("id").asLong();

        // 5. Mixed-case tag search on both profiles and listings
        mockMvc.perform(get("/api/profiles/search").param("tag", "EnViRoNmEnT"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id").value(ownerId));

        mockMvc.perform(get("/api/listings/search").param("tag", "ClEaNuP"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id").value(shiftId));

        // 6. No-match tag search returns empty array (200 OK)
        mockMvc.perform(get("/api/listings/search").param("tag", "nonexistent-tag"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));

        // 7. Retrieve listing through its owner
        mockMvc.perform(get("/api/listings/by-owner/{ownerId}", ownerId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id").value(shiftId));

        // 8. PATCH single field (and explicit null) preserves other fields
        String patchProfilePayload = """
                {
                  "mission": "Organizes weekly riverside cleanups and water testing",
                  "organizationName": null
                }
                """;
        mockMvc.perform(patch("/api/profiles/{id}", ownerId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(patchProfilePayload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(ownerId))
                .andExpect(jsonPath("$.organizationName").value("River Cleanup Collective"))
                .andExpect(jsonPath("$.email").value("river-team@example.test"))
                .andExpect(jsonPath("$.mission").value("Organizes weekly riverside cleanups and water testing"))
                .andExpect(jsonPath("$.causes", containsInAnyOrder("environment")));

        // 9. PUT replaces full editable state while preserving generated ID
        String putShiftPayload = """
                {
                  "title": "Riverside sorting and recycling shift",
                  "description": "Saturday 09:30 at the north dock",
                  "causeTags": ["cleanup", "recycling"],
                  "organizerId": %d
                }
                """.formatted(ownerId);
        mockMvc.perform(put("/api/listings/{id}", shiftId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(putShiftPayload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(shiftId))
                .andExpect(jsonPath("$.title").value("Riverside sorting and recycling shift"))
                .andExpect(jsonPath("$.causeTags", containsInAnyOrder("cleanup", "recycling")));

        // 10. Invalid inputs return 400 Bad Request
        mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"organizationName\":\"\",\"email\":\"bad-email\",\"mission\":\"\",\"causes\":[]}"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get("/api/profiles/search").param("tag", "   "))
                .andExpect(status().isBadRequest());

        // 11. Missing records and unknown owners return 404 Not Found
        mockMvc.perform(get("/api/profiles/99999"))
                .andExpect(status().isNotFound());

        mockMvc.perform(get("/api/listings/99999"))
                .andExpect(status().isNotFound());

        mockMvc.perform(get("/api/listings/by-owner/99999"))
                .andExpect(status().isNotFound());

        mockMvc.perform(post("/api/listings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Orphan shift",
                                  "description": "Sunday 10:00",
                                  "causeTags": ["cleanup"],
                                  "organizerId": 99999
                                }
                                """))
                .andExpect(status().isNotFound());
    }
}
