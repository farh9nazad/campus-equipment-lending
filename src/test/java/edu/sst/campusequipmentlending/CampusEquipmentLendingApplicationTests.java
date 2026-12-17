package edu.sst.campusequipmentlending;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class CampusEquipmentLendingApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @Order(1)
    void profileAndListingCrudSearchUpdateAndErrorCases() throws Exception {
        long profileId = createProfile("Media Lab Lending Desk", "media-desk@example.test",
                "Camera and audio equipment", List.of("media"));

        mockMvc.perform(get("/api/profiles"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].deskName").value("Media Lab Lending Desk"));

        mockMvc.perform(get("/api/profiles/{id}", profileId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.contactEmail").value("media-desk@example.test"));

        mockMvc.perform(get("/api/profiles/search").param("tag", "MEDIA"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(profileId));

        mockMvc.perform(get("/api/profiles/search").param("tag", "missing"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());

        mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"deskName":"Other","contactEmail":"MEDIA-DESK@EXAMPLE.TEST","equipmentSummary":"x","supportedCategories":["x"]}
                                """))
                .andExpect(status().isConflict());

        mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"deskName":"","contactEmail":"bad","equipmentSummary":"x","supportedCategories":[]}
                                """))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get("/api/profiles/{id}", 999999L))
                .andExpect(status().isNotFound());

        long itemId = createListing("Camera CAM-014", "Mirrorless camera kit with battery and bag",
                List.of("camera"), profileId);

        mockMvc.perform(get("/api/listings"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].assetName").value("Camera CAM-014"));

        mockMvc.perform(get("/api/listings/{id}", itemId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ownerId").value(profileId));

        mockMvc.perform(get("/api/listings/search").param("tag", "CAMERA"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(itemId));

        mockMvc.perform(get("/api/listings/search").param("tag", "nothing"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());

        mockMvc.perform(get("/api/listings/by-owner/{ownerId}", profileId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(itemId));

        mockMvc.perform(get("/api/listings/by-owner/{ownerId}", 999999L))
                .andExpect(status().isNotFound());

        mockMvc.perform(post("/api/listings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"assetName":"Bad","description":"x","equipmentCategories":["x"],"ownerId":999999}
                                """))
                .andExpect(status().isNotFound());

        mockMvc.perform(post("/api/listings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"assetName":"","description":"","equipmentCategories":[],"ownerId":null}
                                """))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get("/api/listings/{id}", 999999L))
                .andExpect(status().isNotFound());
    }

    @Test
    @Order(2)
    void putReplacesFullStateAndPatchChangesOnlySuppliedFields() throws Exception {
        long profileId = createProfile("Replace Desk", "replace@example.test", "Old summary", List.of("old"));
        long itemId = createListing("Old item", "Old description", List.of("old"), profileId);

        mockMvc.perform(put("/api/profiles/{id}", profileId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"deskName":"New Desk","contactEmail":"new@example.test","equipmentSummary":"New summary","supportedCategories":["new"]}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(profileId))
                .andExpect(jsonPath("$.deskName").value("New Desk"))
                .andExpect(jsonPath("$.equipmentSummary").value("New summary"));

        mockMvc.perform(put("/api/listings/{id}", itemId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"assetName":"New item","description":"New description","equipmentCategories":["new"],"ownerId":%d}
                                """.formatted(profileId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(itemId))
                .andExpect(jsonPath("$.assetName").value("New item"));

        long otherProfileId = createProfile("Other Desk", "other@example.test", "Other", List.of("other"));

        mockMvc.perform(patch("/api/profiles/{id}", profileId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"deskName":"Patched Desk"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.deskName").value("Patched Desk"))
                .andExpect(jsonPath("$.contactEmail").value("new@example.test"))
                .andExpect(jsonPath("$.equipmentSummary").value("New summary"));

        mockMvc.perform(patch("/api/listings/{id}", itemId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"description":"Patched description"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.description").value("Patched description"))
                .andExpect(jsonPath("$.assetName").value("New item"))
                .andExpect(jsonPath("$.ownerId").value(profileId));

        mockMvc.perform(patch("/api/listings/{id}", itemId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"ownerId":%d}
                                """.formatted(otherProfileId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ownerId").value(otherProfileId))
                .andExpect(jsonPath("$.assetName").value("New item"));

        mockMvc.perform(patch("/api/listings/{id}", itemId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"ownerId":null}
                                """))
                .andExpect(status().isBadRequest());
    }

    private long createProfile(String deskName, String email, String summary, List<String> categories) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(java.util.Map.of(
                                "deskName", deskName,
                                "contactEmail", email,
                                "equipmentSummary", summary,
                                "supportedCategories", categories))))
                .andExpect(status().isCreated())
                .andReturn();

        JsonNode body = objectMapper.readTree(result.getResponse().getContentAsString());
        return body.get("id").asLong();
    }

    private long createListing(String assetName, String description, List<String> categories, long ownerId) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/listings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(java.util.Map.of(
                                "assetName", assetName,
                                "description", description,
                                "equipmentCategories", categories,
                                "ownerId", ownerId))))
                .andExpect(status().isCreated())
                .andReturn();

        JsonNode body = objectMapper.readTree(result.getResponse().getContentAsString());
        return body.get("id").asLong();
    }
}
