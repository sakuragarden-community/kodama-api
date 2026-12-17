package it.sakura.garden.kodamaapi.voicechannel.web;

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

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Verifica il contratto HTTP delle stanze vocali e dei pubblici dei membri. */
@Import(TestcontainersConfiguration.class)
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class MemberVoiceChannelControllerIntegrationTest {

    private static final String CHANNELS = "/api/v1/member-voice-channels";
    private static final String AUDIENCES = "/api/v1/member-voice-channel-audiences";

    @Autowired
    private MockMvc mockMvc;

    private static RequestPostProcessor as(Role role) {
        return jwt().authorities(new SimpleGrantedAuthority(role.authority()));
    }

    private int create(String path, String body) throws Exception {
        String response = mockMvc.perform(post(path).with(as(Role.BOT))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        return JsonPath.read(response, "$.id");
    }

    private int createAudience(String memberDiscordId) throws Exception {
        return create(AUDIENCES, """
                {"memberDiscordId": "%s", "memberUsername": "alex", "label": "  Amici del Regno  ",
                 "usernames": ["@Mario", "luigi", "mario"]}
                """.formatted(memberDiscordId));
    }

    @Test
    @DisplayName("il pubblico salva gli username normalizzati e senza duplicati")
    void audienceNormalizesUsernames() throws Exception {
        int id = createAudience("111");

        mockMvc.perform(get(AUDIENCES + "/{id}", id).with(as(Role.READ_ONLY)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.label").value("Amici del Regno"))
                .andExpect(jsonPath("$.usernames.length()").value(2))
                .andExpect(jsonPath("$.usernames[0]").value("mario"))
                .andExpect(jsonPath("$.usernames[1]").value("luigi"));

        mockMvc.perform(get(AUDIENCES).with(as(Role.READ_ONLY)).param("memberDiscordId", "222"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(0));
    }

    @Test
    @DisplayName("un pubblico senza nome viene rifiutato")
    void audienceRequiresLabel() throws Exception {
        mockMvc.perform(post(AUDIENCES).with(as(Role.BOT))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"memberDiscordId": "111", "memberUsername": "alex", "label": " ", "usernames": ["mario"]}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.violations[0].field").value("label"));
    }

    @Test
    @DisplayName("un pubblico può essere modificato ed eliminato solo da chi l'ha creato")
    void audienceIsPersonal() throws Exception {
        int id = createAudience("111");

        mockMvc.perform(put(AUDIENCES + "/{id}", id).with(as(Role.BOT))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"memberDiscordId": "222", "memberUsername": "intruso", "label": "Rubato", "usernames": ["peach"]}
                                """))
                .andExpect(status().isNotFound());
        mockMvc.perform(delete(AUDIENCES + "/{id}", id).with(as(Role.BOT)).param("memberDiscordId", "222"))
                .andExpect(status().isNotFound());

        mockMvc.perform(put(AUDIENCES + "/{id}", id).with(as(Role.BOT))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"memberDiscordId": "111", "memberUsername": "alex", "label": "Principesse", "usernames": ["peach"]}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.label").value("Principesse"))
                .andExpect(jsonPath("$.usernames[0]").value("peach"));
        mockMvc.perform(delete(AUDIENCES + "/{id}", id).with(as(Role.BOT)).param("memberDiscordId", "111"))
                .andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("una stanza si crea con il pubblico del membro, si modifica e libera il pubblico quando viene eliminata")
    void channelLifecycle() throws Exception {
        int audienceId = createAudience("111");
        int id = create(CHANNELS, """
                {"memberDiscordId": "111", "memberUsername": "alex", "type": "CHILL", "maxParticipants": 6,
                 "audienceId": %d, "discordChannelId": "555"}
                """.formatted(audienceId));

        mockMvc.perform(get(CHANNELS + "/by-channel/{channelId}", "555").with(as(Role.READ_ONLY)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.audienceId").value(audienceId))
                .andExpect(jsonPath("$.maxParticipants").value(6));

        mockMvc.perform(delete(AUDIENCES + "/{id}", audienceId).with(as(Role.BOT)))
                .andExpect(status().isConflict());

        mockMvc.perform(put(CHANNELS + "/{id}", id).with(as(Role.BOT))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"type": "FOCUS", "maxParticipants": 4, "audienceId": null}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.type").value("FOCUS"))
                .andExpect(jsonPath("$.maxParticipants").value(4))
                .andExpect(jsonPath("$.audienceId").doesNotExist());

        mockMvc.perform(delete(CHANNELS + "/{id}", id).with(as(Role.BOT)))
                .andExpect(status().isNoContent());
        mockMvc.perform(delete(AUDIENCES + "/{id}", audienceId).with(as(Role.BOT)))
                .andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("una stanza non può usare il pubblico di un altro membro")
    void channelRejectsForeignAudience() throws Exception {
        int audienceId = createAudience("111");

        mockMvc.perform(post(CHANNELS).with(as(Role.BOT))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"memberDiscordId": "222", "memberUsername": "intruso", "type": "CHILL",
                                 "maxParticipants": 6, "audienceId": %d, "discordChannelId": "556"}
                                """.formatted(audienceId)))
                .andExpect(status().isBadRequest());
    }
}
