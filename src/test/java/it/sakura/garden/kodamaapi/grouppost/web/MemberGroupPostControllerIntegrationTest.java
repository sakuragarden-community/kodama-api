package it.sakura.garden.kodamaapi.grouppost.web;

import com.jayway.jsonpath.JsonPath;
import it.sakura.garden.kodamaapi.TestcontainersConfiguration;
import it.sakura.garden.kodamaapi.auth.model.Role;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Verifica il contratto HTTP degli annunci del cerca gruppo. */
@Import(TestcontainersConfiguration.class)
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class MemberGroupPostControllerIntegrationTest {

    private static final String PATH = "/api/v1/member-group-posts";

    @Autowired
    private MockMvc mockMvc;

    private static RequestPostProcessor as(Role role) {
        return jwt().authorities(new SimpleGrantedAuthority(role.authority()));
    }

    private int create(String body) throws Exception {
        String response = mockMvc.perform(post(PATH).with(as(Role.BOT))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        return JsonPath.read(response, "$.id");
    }

    @Test
    @DisplayName("un annuncio si crea, si ritrova per thread e per autore, si modifica nel contenuto e si elimina")
    void postLifecycle() throws Exception {
        int id = create("""
                {"memberDiscordId": "111", "memberUsername": "alex", "type": "GAMES", "game": "overwatch",
                 "content": "  Cerco gente per una partita  ", "discordThreadId": "999"}
                """);

        mockMvc.perform(get(PATH + "/by-thread/{threadId}", "999").with(as(Role.READ_ONLY)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.type").value("GAMES"))
                .andExpect(jsonPath("$.game").value("overwatch"))
                .andExpect(jsonPath("$.content").value("Cerco gente per una partita"))
                .andExpect(jsonPath("$.createdAt").exists());

        mockMvc.perform(get(PATH).with(as(Role.READ_ONLY)).param("memberDiscordId", "111"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1));

        mockMvc.perform(get(PATH).with(as(Role.READ_ONLY))
                        .param("createdBefore", Instant.now().minus(1, ChronoUnit.HOURS).toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(0));

        mockMvc.perform(put(PATH + "/{id}", id).with(as(Role.BOT))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"content": "Ora cerco gente per due partite"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").value("Ora cerco gente per due partite"))
                .andExpect(jsonPath("$.game").value("overwatch"));

        mockMvc.perform(delete(PATH + "/{id}", id).with(as(Role.BOT)))
                .andExpect(status().isNoContent());
        mockMvc.perform(get(PATH + "/{id}", id).with(as(Role.READ_ONLY)))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("il gioco è obbligatorio per gli annunci GAMES e vietato per gli altri")
    void gameMatchesType() throws Exception {
        mockMvc.perform(post(PATH).with(as(Role.BOT))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"memberDiscordId": "111", "memberUsername": "alex", "type": "GAMES",
                                 "content": "Chi gioca?", "discordThreadId": "998"}
                                """))
                .andExpect(status().isBadRequest());

        mockMvc.perform(post(PATH).with(as(Role.BOT))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"memberDiscordId": "111", "memberUsername": "alex", "type": "ART", "game": "minecraft",
                                 "content": "Disegniamo?", "discordThreadId": "997"}
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("lo stesso thread non può essere registrato due volte")
    void duplicateThreadIsRejected() throws Exception {
        String body = """
                {"memberDiscordId": "111", "memberUsername": "alex", "type": "SOCIAL",
                 "content": "Chiacchieriamo?", "discordThreadId": "996"}
                """;
        create(body);

        mockMvc.perform(post(PATH).with(as(Role.BOT)).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isConflict());
    }
}
