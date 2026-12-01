package de.thoelke.projektmanager;

import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import de.thoelke.projektmanager.model.AppUser;
import de.thoelke.projektmanager.model.Mandant;
import de.thoelke.projektmanager.model.Role;
import de.thoelke.projektmanager.repository.MandantRepository;
import de.thoelke.projektmanager.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

/**
 * Integrationstests über alle Schichten (Controller, Service, Repository, H2-Datenbank).
 * Genutzt werden die Demo-Benutzer des DataInitializers (Passwort = Benutzername).
 */
@SpringBootTest
class ProjektmanagerIntegrationTest {

    @Autowired
    private WebApplicationContext context;
    @Autowired
    private MandantRepository mandanten;
    @Autowired
    private UserRepository users;
    @Autowired
    private PasswordEncoder passwordEncoder;

    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
    }

    // ---------- Hilfsmethoden ----------

    private MockHttpServletRequestBuilder as(MockHttpServletRequestBuilder request, String user) {
        return request.with(httpBasic(user, user)).contentType(MediaType.APPLICATION_JSON);
    }

    private long idOf(String json) {
        return ((Number) JsonPath.read(json, "$.id")).longValue();
    }

    private long userId(String username) {
        return users.findByUsername(username).orElseThrow().getId();
    }

    private long createProject(String user, String name) throws Exception {
        String body = mvc.perform(as(post("/api/projects"), user)
                        .content("{\"name\":\"" + name + "\",\"description\":\"Test\"}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return idOf(body);
    }

    private void setMembers(String user, long projectId, long... userIds) throws Exception {
        StringBuilder ids = new StringBuilder();
        for (long id : userIds) {
            ids.append(ids.length() == 0 ? "" : ",").append(id);
        }
        mvc.perform(as(put("/api/projects/" + projectId + "/members"), user)
                        .content("{\"userIds\":[" + ids + "]}"))
                .andExpect(status().isOk());
    }

    private long createTask(String user, long projectId, String title) throws Exception {
        String body = mvc.perform(as(post("/api/projects/" + projectId + "/tasks"), user)
                        .content("{\"title\":\"" + title + "\",\"status\":\"OPEN\"}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return idOf(body);
    }

    // ---------- Anmelden / Abmelden ----------

    @Test
    void anmeldungMitGueltigenZugangsdatenLiefertBenutzer() throws Exception {
        mvc.perform(as(get("/api/me"), "leiter"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("leiter"))
                .andExpect(jsonPath("$.role").value("PROJEKTLEITER"));
    }

    @Test
    void anmeldungMitFalschemPasswortOderOhneZugangsdatenWirdAbgelehnt() throws Exception {
        mvc.perform(get("/api/me").with(httpBasic("leiter", "falsch"))).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/projects")).andExpect(status().isUnauthorized());
    }

    // ---------- Administration ----------

    @Test
    void adminLegtBenutzerAnUndVergibtRollen() throws Exception {
        String body = mvc.perform(as(post("/api/users"), "admin")
                        .content("{\"username\":\"clara\",\"password\":\"geheim\",\"role\":\"MITARBEITER\"}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        mvc.perform(as(put("/api/users/" + idOf(body) + "/role"), "admin").content("{\"role\":\"PROJEKTLEITER\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("PROJEKTLEITER"));

        // neuer Benutzer kann sich anmelden
        mvc.perform(get("/api/me").with(httpBasic("clara", "geheim"))).andExpect(status().isOk());
        // doppelter Benutzername
        mvc.perform(as(post("/api/users"), "admin")
                        .content("{\"username\":\"clara\",\"password\":\"geheim\",\"role\":\"MITARBEITER\"}"))
                .andExpect(status().isConflict());
    }

    @Test
    void nurAdminDarBenutzerAnlegen() throws Exception {
        mvc.perform(as(post("/api/users"), "leiter")
                        .content("{\"username\":\"x\",\"password\":\"geheim\",\"role\":\"ADMIN\"}"))
                .andExpect(status().isForbidden());
        mvc.perform(as(get("/api/users"), "anna")).andExpect(status().isForbidden());
    }

    // ---------- Projekte ----------

    @Test
    void projektleiterLegtProjektAnBearbeitetUndArchiviert() throws Exception {
        long id = createProject("leiter", "Projekt Archiv");

        mvc.perform(as(put("/api/projects/" + id), "leiter").content("{\"name\":\"Umbenannt\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Umbenannt"));
        mvc.perform(as(post("/api/projects/" + id + "/archive"), "leiter"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.archived").value(true));
    }

    @Test
    void mitarbeiterDarKeineProjekteAnlegen() throws Exception {
        mvc.perform(as(post("/api/projects"), "anna").content("{\"name\":\"Nein\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void benutzerSiehtNurProjekteFuerDieErBerechtigtIst() throws Exception {
        long id = createProject("leiter", "Nur fuer Anna");
        setMembers("leiter", id, userId("anna"));

        mvc.perform(as(get("/api/projects"), "anna"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].name", hasItem("Nur fuer Anna")));
        mvc.perform(as(get("/api/projects"), "ben"))
                .andExpect(jsonPath("$[*].name", not(hasItem("Nur fuer Anna"))));
        mvc.perform(as(get("/api/projects/" + id), "ben")).andExpect(status().isNotFound());
        mvc.perform(as(get("/api/projects/" + id + "/tasks"), "ben")).andExpect(status().isNotFound());
    }

    @Test
    void mitarbeiterDarProjektNichtVerwalten() throws Exception {
        long id = createProject("leiter", "Verwaltung");
        setMembers("leiter", id, userId("anna"));

        mvc.perform(as(post("/api/projects/" + id + "/archive"), "anna")).andExpect(status().isForbidden());
        mvc.perform(as(put("/api/projects/" + id + "/members"), "anna").content("{\"userIds\":[]}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void projektleiterOrdnetMehrereMitarbeitendeZu() throws Exception {
        long id = createProject("leiter", "Mehrere Mitarbeitende");
        setMembers("leiter", id, userId("anna"), userId("ben"));

        // Projektleiter selbst bleibt Mitglied -> 3 Mitglieder
        mvc.perform(as(get("/api/projects/" + id), "leiter"))
                .andExpect(jsonPath("$.members.length()").value(3));
    }

    @Test
    void mandantenSindGetrennt() throws Exception {
        long id = createProject("leiter", "Mandant A");

        Mandant other = mandanten.save(new Mandant("Fremde AG"));
        users.save(new AppUser("fremdadmin", passwordEncoder.encode("fremdadmin"), Role.ADMIN, other));

        mvc.perform(as(get("/api/projects/" + id), "fremdadmin")).andExpect(status().isNotFound());
        mvc.perform(as(get("/api/projects"), "fremdadmin"))
                .andExpect(jsonPath("$[*].name", not(hasItem("Mandant A"))));
        // Benutzer eines fremden Mandanten dürfen nicht zugeordnet werden
        mvc.perform(as(put("/api/projects/" + id + "/members"), "leiter")
                        .content("{\"userIds\":[" + userId("fremdadmin") + "]}"))
                .andExpect(status().isBadRequest());
    }

    // ---------- Aufgaben ----------

    @Test
    void mitarbeiterErstelltBearbeitetUndAendertStatusEinerAufgabe() throws Exception {
        long projectId = createProject("leiter", "Aufgaben");
        setMembers("leiter", projectId, userId("anna"));

        long taskId = createTask("anna", projectId, "Erste Aufgabe");
        mvc.perform(as(put("/api/tasks/" + taskId), "anna")
                        .content("{\"title\":\"Geaendert\",\"description\":\"d\",\"status\":\"IN_PROGRESS\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Geaendert"))
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"));
        mvc.perform(as(get("/api/projects/" + projectId + "/tasks"), "anna"))
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void fremdeMitarbeitendeDuerfenAufgabenNichtAendern() throws Exception {
        long projectId = createProject("leiter", "Geschuetzt");
        long taskId = createTask("leiter", projectId, "Aufgabe");

        mvc.perform(as(put("/api/tasks/" + taskId), "ben")
                        .content("{\"title\":\"Hack\",\"status\":\"DONE\"}"))
                .andExpect(status().isNotFound());
        mvc.perform(as(post("/api/projects/" + projectId + "/tasks"), "ben")
                        .content("{\"title\":\"Hack\",\"status\":\"OPEN\"}"))
                .andExpect(status().isNotFound());
    }

    @Test
    void ungueltigeEingabenWerdenAbgelehnt() throws Exception {
        long projectId = createProject("leiter", "Validierung");
        mvc.perform(as(post("/api/projects/" + projectId + "/tasks"), "leiter")
                        .content("{\"title\":\"\",\"status\":\"OPEN\"}"))
                .andExpect(status().isBadRequest());
    }

    // ---------- Fortschritt ----------

    @Test
    void projektFortschrittErgibtSichAusErledigtenAufgaben() throws Exception {
        long projectId = createProject("leiter", "Fortschritt");
        mvc.perform(as(get("/api/projects/" + projectId), "leiter"))
                .andExpect(jsonPath("$.progressPercent").value(0));

        long t1 = createTask("leiter", projectId, "A");
        createTask("leiter", projectId, "B");
        mvc.perform(as(put("/api/tasks/" + t1), "leiter").content("{\"title\":\"A\",\"status\":\"DONE\"}"))
                .andExpect(status().isOk());

        mvc.perform(as(get("/api/projects/" + projectId), "leiter"))
                .andExpect(jsonPath("$.totalTasks").value(2))
                .andExpect(jsonPath("$.doneTasks").value(1))
                .andExpect(jsonPath("$.progressPercent").value(50));
    }
}
