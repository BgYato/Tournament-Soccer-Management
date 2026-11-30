package com.bgyato.tournament_soccer;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import com.jayway.jsonpath.JsonPath;

/** End-to-end checks of authentication, roles and tournament ownership (H2 in MySQL mode). */
@SpringBootTest
@AutoConfigureMockMvc
class AuthAndRolesIntegrationTest {

    private static final String ROOT_EMAIL = "root@test.local";
    private static final String ROOT_PASSWORD = "root12345";

    @Autowired
    private MockMvc mvc;

    @Test
    void protectedEndpointsRequireToken() throws Exception {
        mvc.perform(get("/api/tournaments")).andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("3001"));
        mvc.perform(get("/api/admin/users")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/tournaments").header("Authorization", "Bearer not-a-jwt"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void wrongPasswordIsRejected() throws Exception {
        mvc.perform(json(post("/api/auth/login"), "{\"email\":\"" + ROOT_EMAIL + "\",\"password\":\"nope-nope\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("1005"));
        mvc.perform(json(post("/api/auth/login"), "{\"email\":\"ghost@test.local\",\"password\":\"whatever1\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void superAdminIsSeededAndCanCreateOrganizers() throws Exception {
        String root = login(ROOT_EMAIL, ROOT_PASSWORD);
        mvc.perform(get("/api/auth/me").header("Authorization", bearer(root)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("SUPERADMIN"));

        String email = uniqueEmail();
        createOrganizer(root, email);
        mvc.perform(json(post("/api/admin/users/organizers").header("Authorization", bearer(root)),
                organizerBody(email))).andExpect(status().isConflict());

        String organizer = login(email, "secret123");
        mvc.perform(get("/api/auth/me").header("Authorization", bearer(organizer)))
                .andExpect(jsonPath("$.role").value("ORGANIZER"));
    }

    @Test
    void organizerCannotUseAdminEndpoints() throws Exception {
        String root = login(ROOT_EMAIL, ROOT_PASSWORD);
        String email = uniqueEmail();
        createOrganizer(root, email);
        String organizer = login(email, "secret123");

        mvc.perform(get("/api/admin/users").header("Authorization", bearer(organizer)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("3002"));
        mvc.perform(json(post("/api/admin/users/organizers").header("Authorization", bearer(organizer)),
                organizerBody(uniqueEmail()))).andExpect(status().isForbidden());
    }

    @Test
    void organizersOnlySeeAndManageTheirOwnTournaments() throws Exception {
        String root = login(ROOT_EMAIL, ROOT_PASSWORD);
        String emailA = uniqueEmail();
        String emailB = uniqueEmail();
        createOrganizer(root, emailA);
        createOrganizer(root, emailB);
        String orgA = login(emailA, "secret123");
        String orgB = login(emailB, "secret123");

        String created = mvc.perform(json(post("/api/tournaments").header("Authorization", bearer(orgA)),
                        "{\"name\":\"Copa Barrio Ñandú\",\"modality\":\"BANQUITAS\",\"format\":\"LEAGUE\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("DRAFT"))
                .andExpect(jsonPath("$.slug").value(org.hamcrest.Matchers.startsWith("copa-barrio-nandu")))
                .andReturn().getResponse().getContentAsString();
        Integer id = JsonPath.read(created, "$.id");
        String slug = JsonPath.read(created, "$.slug");

        // B neither sees nor can touch A's tournament.
        mvc.perform(get("/api/tournaments").header("Authorization", bearer(orgB)))
                .andExpect(jsonPath("$[?(@.id == " + id + ")]").isEmpty());
        mvc.perform(get("/api/tournaments/" + id).header("Authorization", bearer(orgB)))
                .andExpect(status().isNotFound());
        mvc.perform(json(patch("/api/tournaments/" + id).header("Authorization", bearer(orgB)), "{\"name\":\"Hack\"}"))
                .andExpect(status().isNotFound());
        mvc.perform(delete("/api/tournaments/" + id).header("Authorization", bearer(orgB)))
                .andExpect(status().isNotFound());

        // Superadmin sees everything.
        mvc.perform(get("/api/tournaments/" + id).header("Authorization", bearer(root)))
                .andExpect(status().isOk());

        // Drafts are hidden from the public until published.
        mvc.perform(get("/api/public/tournaments/" + slug)).andExpect(status().isNotFound());
        mvc.perform(json(patch("/api/tournaments/" + id).header("Authorization", bearer(orgA)),
                "{\"status\":\"REGISTRATION\"}")).andExpect(status().isOk());
        mvc.perform(get("/api/public/tournaments/" + slug))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Copa Barrio Ñandú"));

        // Organizers can only delete drafts; the superadmin can delete anything.
        mvc.perform(delete("/api/tournaments/" + id).header("Authorization", bearer(orgA)))
                .andExpect(status().isForbidden());
        mvc.perform(delete("/api/tournaments/" + id).header("Authorization", bearer(root)))
                .andExpect(status().isNoContent());
    }

    @Test
    void refreshTokenRotatesAndReuseRevokesEverySession() throws Exception {
        String body = mvc.perform(json(post("/api/auth/login"),
                        "{\"email\":\"" + ROOT_EMAIL + "\",\"password\":\"" + ROOT_PASSWORD + "\"}"))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        String refresh1 = JsonPath.read(body, "$.refreshToken");

        String rotated = mvc.perform(json(post("/api/auth/refresh"), "{\"refreshToken\":\"" + refresh1 + "\"}"))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        String refresh2 = JsonPath.read(rotated, "$.refreshToken");

        // Reusing the old token fails and also kills the new one.
        mvc.perform(json(post("/api/auth/refresh"), "{\"refreshToken\":\"" + refresh1 + "\"}"))
                .andExpect(status().isUnauthorized());
        mvc.perform(json(post("/api/auth/refresh"), "{\"refreshToken\":\"" + refresh2 + "\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void deactivatedOrganizerCannotLogIn() throws Exception {
        String root = login(ROOT_EMAIL, ROOT_PASSWORD);
        String email = uniqueEmail();
        String created = createOrganizer(root, email);
        Integer id = JsonPath.read(created, "$.id");

        mvc.perform(json(patch("/api/admin/users/" + id).header("Authorization", bearer(root)), "{\"active\":false}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.active").value(false));
        mvc.perform(json(post("/api/auth/login"), "{\"email\":\"" + email + "\",\"password\":\"secret123\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void validationErrorsListTheFields() throws Exception {
        String root = login(ROOT_EMAIL, ROOT_PASSWORD);
        mvc.perform(json(post("/api/admin/users/organizers").header("Authorization", bearer(root)),
                        "{\"name\":\"\",\"email\":\"bad\",\"password\":\"123\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("1001"))
                .andExpect(jsonPath("$.fields.email").exists())
                .andExpect(jsonPath("$.fields.password").exists());
    }

    // ---- helpers -------------------------------------------------------------

    private String login(String email, String password) throws Exception {
        ResultActions result = mvc.perform(json(post("/api/auth/login"),
                "{\"email\":\"" + email + "\",\"password\":\"" + password + "\"}"));
        result.andExpect(status().isOk());
        return JsonPath.read(result.andReturn().getResponse().getContentAsString(), "$.accessToken");
    }

    private String createOrganizer(String rootToken, String email) throws Exception {
        return mvc.perform(json(post("/api/admin/users/organizers").header("Authorization", bearer(rootToken)),
                        organizerBody(email)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.role").value("ORGANIZER"))
                .andReturn().getResponse().getContentAsString();
    }

    private static String organizerBody(String email) {
        return "{\"name\":\"Org Test\",\"email\":\"" + email + "\",\"password\":\"secret123\"}";
    }

    private static String uniqueEmail() {
        return "org-" + UUID.randomUUID().toString().substring(0, 8) + "@test.local";
    }

    private static String bearer(String token) {
        return "Bearer " + token;
    }

    private static MockHttpServletRequestBuilder json(MockHttpServletRequestBuilder builder, String body) {
        return builder.contentType(MediaType.APPLICATION_JSON).content(body);
    }
}
