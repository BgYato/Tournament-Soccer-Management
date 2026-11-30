package com.bgyato.tournament_soccer;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.cookie;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;

import jakarta.servlet.http.Cookie;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import com.jayway.jsonpath.JsonPath;

/** End-to-end checks of authentication, roles and tournament ownership (H2 in MySQL mode). */
@SpringBootTest
@AutoConfigureMockMvc
class ApiIntegrationTest {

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
    void refreshTokenLivesInHttpOnlyCookieRotatesAndReuseRevokesEverySession() throws Exception {
        MockHttpServletResponse loginResponse = mvc.perform(json(post("/api/auth/login"),
                        "{\"email\":\"" + ROOT_EMAIL + "\",\"password\":\"" + ROOT_PASSWORD + "\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.refreshToken").doesNotExist())
                .andReturn().getResponse();
        Cookie refresh1 = loginResponse.getCookie("refresh_token");
        assertThat(refresh1).isNotNull();
        assertThat(refresh1.isHttpOnly()).isTrue();
        assertThat(refresh1.getPath()).isEqualTo("/api/auth");

        Cookie refresh2 = mvc.perform(post("/api/auth/refresh").cookie(refresh1))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").exists())
                .andReturn().getResponse().getCookie("refresh_token");
        assertThat(refresh2.getValue()).isNotEqualTo(refresh1.getValue());

        // Reusing the old token fails, clears the cookie and also kills the new one.
        mvc.perform(post("/api/auth/refresh").cookie(refresh1))
                .andExpect(status().isUnauthorized())
                .andExpect(cookie().maxAge("refresh_token", 0));
        mvc.perform(post("/api/auth/refresh").cookie(refresh2)).andExpect(status().isUnauthorized());
        mvc.perform(post("/api/auth/refresh")).andExpect(status().isUnauthorized());
    }

    @Test
    void teamsAndPlayersFollowOwnershipAndPrivacyRules() throws Exception {
        String root = login(ROOT_EMAIL, ROOT_PASSWORD);
        String emailA = uniqueEmail();
        String emailB = uniqueEmail();
        createOrganizer(root, emailA);
        createOrganizer(root, emailB);
        String orgA = login(emailA, "secret123");
        String orgB = login(emailB, "secret123");

        String tournament = mvc.perform(json(post("/api/tournaments").header("Authorization", bearer(orgA)),
                        "{\"name\":\"Liga Micro " + UUID.randomUUID() + "\",\"modality\":\"MICROFUTBOL\",\"format\":\"LEAGUE\"}"))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        Integer tid = JsonPath.read(tournament, "$.id");
        String slug = JsonPath.read(tournament, "$.slug");
        String teams = "/api/tournaments/" + tid + "/teams";

        String team = mvc.perform(json(post(teams).header("Authorization", bearer(orgA)),
                        "{\"name\":\"Rayo del Sur\",\"color\":\"#FF4F1A\",\"delegatePhone\":\"3001234567\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.shortName").value("RDS"))
                .andReturn().getResponse().getContentAsString();
        Integer teamId = JsonPath.read(team, "$.id");
        String otherTeam = mvc.perform(json(post(teams).header("Authorization", bearer(orgA)), "{\"name\":\"Atlético\"}"))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        Integer otherTeamId = JsonPath.read(otherTeam, "$.id");

        mvc.perform(json(post(teams).header("Authorization", bearer(orgA)), "{\"name\":\"rayo del sur\"}"))
                .andExpect(status().isConflict());
        mvc.perform(json(post(teams).header("Authorization", bearer(orgB)), "{\"name\":\"Intruso\"}"))
                .andExpect(status().isNotFound());

        String players = teams + "/" + teamId + "/players";
        mvc.perform(json(post(players).header("Authorization", bearer(orgA)),
                        "{\"firstName\":\"Juan\",\"lastName\":\"Pérez\",\"documentNumber\":\"1020304050\",\"shirtNumber\":10,\"position\":\"FORWARD\"}"))
                .andExpect(status().isCreated());
        // Same shirt number in the same team.
        mvc.perform(json(post(players).header("Authorization", bearer(orgA)),
                        "{\"firstName\":\"Otro\",\"lastName\":\"Diez\",\"documentNumber\":\"99887766\",\"shirtNumber\":10}"))
                .andExpect(status().isConflict());
        // Same person in another team of the same tournament.
        mvc.perform(json(post(teams + "/" + otherTeamId + "/players").header("Authorization", bearer(orgA)),
                        "{\"firstName\":\"Juan\",\"lastName\":\"Pérez\",\"documentNumber\":\"1020304050\",\"shirtNumber\":7}"))
                .andExpect(status().isConflict());
        mvc.perform(get(players).header("Authorization", bearer(orgB))).andExpect(status().isNotFound());

        mvc.perform(get(teams + "/" + teamId).header("Authorization", bearer(orgA)))
                .andExpect(jsonPath("$.playerCount").value(1))
                .andExpect(jsonPath("$.delegatePhone").value("3001234567"))
                .andExpect(jsonPath("$.players[0].documentNumber").value("1020304050"));

        // Public view: only once published, and without private data.
        mvc.perform(get("/api/public/tournaments/" + slug + "/teams")).andExpect(status().isNotFound());
        mvc.perform(json(patch("/api/tournaments/" + tid).header("Authorization", bearer(orgA)),
                "{\"status\":\"REGISTRATION\"}")).andExpect(status().isOk());
        mvc.perform(get("/api/public/tournaments/" + slug + "/teams"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].delegatePhone").doesNotExist());
        mvc.perform(get("/api/public/tournaments/" + slug + "/teams/" + teamId))
                .andExpect(jsonPath("$.players[0].lastName").value("Pérez"))
                .andExpect(jsonPath("$.players[0].documentNumber").doesNotExist());

        // Once started, teams can no longer be added or removed.
        mvc.perform(json(patch("/api/tournaments/" + tid).header("Authorization", bearer(orgA)),
                "{\"status\":\"IN_PROGRESS\"}")).andExpect(status().isOk());
        mvc.perform(json(post(teams).header("Authorization", bearer(orgA)), "{\"name\":\"Tardío\"}"))
                .andExpect(status().isBadRequest());
        mvc.perform(delete(teams + "/" + otherTeamId).header("Authorization", bearer(orgA)))
                .andExpect(status().isBadRequest());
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

    @Test
    void leagueFixtureResultsStandingsAndScorers() throws Exception {
        String root = login(ROOT_EMAIL, ROOT_PASSWORD);
        String email = uniqueEmail();
        createOrganizer(root, email);
        String org = login(email, "secret123");

        String tournament = mvc.perform(json(post("/api/tournaments").header("Authorization", bearer(org)),
                        "{\"name\":\"Liga Fixture " + UUID.randomUUID() + "\",\"modality\":\"BANQUITAS\",\"format\":\"LEAGUE\",\"venue\":\"Parque\"}"))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        Integer tid = JsonPath.read(tournament, "$.id");
        String slug = JsonPath.read(tournament, "$.slug");
        String base = "/api/tournaments/" + tid;

        // Fixture needs at least 2 teams.
        mvc.perform(json(post(base + "/fixture").header("Authorization", bearer(org)), "{}"))
                .andExpect(status().isBadRequest());

        Integer[] teamIds = new Integer[5];
        Integer[] playerIds = new Integer[5];
        for (int i = 0; i < 5; i++) {
            String team = mvc.perform(json(post(base + "/teams").header("Authorization", bearer(org)),
                            "{\"name\":\"Equipo " + (char) ('A' + i) + "\"}"))
                    .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
            teamIds[i] = JsonPath.read(team, "$.id");
            String player = mvc.perform(json(post(base + "/teams/" + teamIds[i] + "/players").header("Authorization", bearer(org)),
                            "{\"firstName\":\"Jugador\",\"lastName\":\"" + (char) ('A' + i) + "\",\"documentNumber\":\"DOC" + i + UUID.randomUUID().toString().substring(0, 6) + "\",\"shirtNumber\":9}"))
                    .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
            playerIds[i] = JsonPath.read(player, "$.id");
        }

        // 5 teams -> 5 rounds of 2 matches, one team resting each round.
        String fixture = mvc.perform(json(post(base + "/fixture").header("Authorization", bearer(org)),
                        "{\"firstRoundDate\":\"2027-02-06\",\"defaultTime\":\"19:00\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.length()").value(5))
                .andExpect(jsonPath("$[0].matches.length()").value(2))
                .andExpect(jsonPath("$[0].restingTeams.length()").value(1))
                .andExpect(jsonPath("$[0].matches[0].scheduledAt").value("2027-02-06T19:00:00"))
                .andExpect(jsonPath("$[1].matches[0].scheduledAt").value("2027-02-13T19:00:00"))
                .andExpect(jsonPath("$[0].matches[0].venue").value("Parque"))
                .andReturn().getResponse().getContentAsString();
        mvc.perform(get(base).header("Authorization", bearer(org))).andExpect(jsonPath("$.status").value("IN_PROGRESS"));
        mvc.perform(json(post(base + "/fixture").header("Authorization", bearer(org)), "{}")).andExpect(status().isBadRequest());
        mvc.perform(json(patch(base).header("Authorization", bearer(org)), "{\"status\":\"REGISTRATION\"}"))
                .andExpect(status().isBadRequest());

        Integer matchId = JsonPath.read(fixture, "$[0].matches[0].id");
        Integer homeId = JsonPath.read(fixture, "$[0].matches[0].homeTeam.id");
        Integer awayId = JsonPath.read(fixture, "$[0].matches[0].awayTeam.id");
        Integer homePlayer = playerIds[java.util.Arrays.asList(teamIds).indexOf(homeId)];
        Integer awayPlayer = playerIds[java.util.Arrays.asList(teamIds).indexOf(awayId)];
        Integer outsider = java.util.Arrays.stream(playerIds).filter(p -> !p.equals(homePlayer) && !p.equals(awayPlayer)).findFirst().orElseThrow();
        String result = base + "/matches/" + matchId + "/result";

        // More attributed goals than the score.
        mvc.perform(json(put(result).header("Authorization", bearer(org)),
                        "{\"homeScore\":0,\"awayScore\":0,\"events\":[{\"playerId\":" + homePlayer + ",\"type\":\"GOAL\"}]}"))
                .andExpect(status().isBadRequest());
        // Player from a team that is not playing.
        mvc.perform(json(put(result).header("Authorization", bearer(org)),
                        "{\"homeScore\":1,\"awayScore\":0,\"events\":[{\"playerId\":" + outsider + ",\"type\":\"GOAL\"}]}"))
                .andExpect(status().isBadRequest());

        // 3-1: two home goals + an away own goal = 3; one away goal = 1.
        mvc.perform(json(put(result).header("Authorization", bearer(org)),
                        "{\"homeScore\":3,\"awayScore\":1,\"events\":["
                                + "{\"playerId\":" + homePlayer + ",\"type\":\"GOAL\",\"minute\":10},"
                                + "{\"playerId\":" + homePlayer + ",\"type\":\"GOAL\",\"minute\":55},"
                                + "{\"playerId\":" + awayPlayer + ",\"type\":\"OWN_GOAL\",\"minute\":30},"
                                + "{\"playerId\":" + awayPlayer + ",\"type\":\"GOAL\",\"minute\":80},"
                                + "{\"playerId\":" + awayPlayer + ",\"type\":\"YELLOW_CARD\"}]}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PLAYED"))
                .andExpect(jsonPath("$.events.length()").value(5))
                .andExpect(jsonPath("$.events[0].minute").value(10));

        // Public views.
        mvc.perform(get("/api/public/tournaments/" + slug + "/standings"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(5))
                .andExpect(jsonPath("$[0].team.id").value(homeId))
                .andExpect(jsonPath("$[0].points").value(3))
                .andExpect(jsonPath("$[0].goalDifference").value(2))
                .andExpect(jsonPath("$[0].form[0]").value("W"))
                .andExpect(jsonPath("$[4].team.id").value(awayId));
        mvc.perform(get("/api/public/tournaments/" + slug + "/scorers"))
                .andExpect(jsonPath("$[0].playerId").value(homePlayer))
                .andExpect(jsonPath("$[0].goals").value(2))
                .andExpect(jsonPath("$[1].goals").value(1))
                .andExpect(jsonPath("$.length()").value(2));
        mvc.perform(get("/api/public/tournaments/" + slug + "/matches/" + matchId))
                .andExpect(jsonPath("$.homeScore").value(3))
                .andExpect(jsonPath("$.events[1].type").value("OWN_GOAL"));

        // Protected data: players with events cannot be deleted, fixture with played matches cannot be removed.
        mvc.perform(delete(base + "/teams/" + homeId + "/players/" + homePlayer).header("Authorization", bearer(org)))
                .andExpect(status().isBadRequest());
        mvc.perform(delete(base + "/fixture").header("Authorization", bearer(org))).andExpect(status().isBadRequest());

        // Clearing the result unlocks it; deleting the fixture reopens registration.
        mvc.perform(delete(result).header("Authorization", bearer(org)))
                .andExpect(jsonPath("$.status").value("SCHEDULED"));
        mvc.perform(get("/api/public/tournaments/" + slug + "/scorers")).andExpect(jsonPath("$.length()").value(0));
        mvc.perform(delete(base + "/fixture").header("Authorization", bearer(org))).andExpect(status().isNoContent());
        mvc.perform(get(base).header("Authorization", bearer(org))).andExpect(jsonPath("$.status").value("REGISTRATION"));
        mvc.perform(get(base + "/matches").header("Authorization", bearer(org))).andExpect(jsonPath("$.length()").value(0));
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
