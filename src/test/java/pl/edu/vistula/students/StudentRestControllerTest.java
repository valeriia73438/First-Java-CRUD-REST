package pl.edu.vistula.students;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:h2:mem:rest-test;DB_CLOSE_DELAY=-1",
    "spring.jpa.hibernate.ddl-auto=create-drop"
})
@AutoConfigureMockMvc
@Transactional
class StudentRestControllerTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper mapper;
    @Autowired StudentService service;

    private static final String BODY = """
        {"firstName":"John","lastName":"Rest","email":"john@example.com","course":"Java"}
        """;

    @Test
    void statisticsTracksStudentCreationAndDeletion() throws Exception {
        String statisticsPath = "/api/students/statistics";
        String initialResponse = mvc.perform(get(statisticsPath))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.totalStudents").isNumber())
            .andExpect(jsonPath("$.contributorStudentId").value("73952"))
            .andReturn().getResponse().getContentAsString();
        long baseline = mapper.readTree(initialResponse).get("totalStudents").asLong();

        String createdResponse = mvc.perform(post("/api/students")
                .contentType(MediaType.APPLICATION_JSON).content(BODY))
            .andExpect(status().isCreated())
            .andReturn().getResponse().getContentAsString();
        long id = mapper.readTree(createdResponse).get("id").asLong();
        mvc.perform(get(statisticsPath)).andExpect(status().isOk())
            .andExpect(jsonPath("$.totalStudents").value(baseline + 1));

        mvc.perform(delete("/api/students/{id}", id)).andExpect(status().isNoContent());
        mvc.perform(get(statisticsPath)).andExpect(status().isOk())
            .andExpect(jsonPath("$.totalStudents").value(baseline));
    }

    @Test
    void crudUsesSharedStorageAndUrlId() throws Exception {
        String response = mvc.perform(post("/api/students").contentType(MediaType.APPLICATION_JSON).content(BODY))
            .andExpect(status().isCreated()).andExpect(header().exists("Location"))
            .andReturn().getResponse().getContentAsString();
        long id = mapper.readTree(response).get("id").asLong();
        assertThat(service.findById(id).getFirstName()).isEqualTo("John");
        mvc.perform(get("/api/students/{id}", id)).andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(id));
        mvc.perform(get("/api/students")).andExpect(status().isOk())
            .andExpect(jsonPath("$[?(@.id == " + id + ")]").exists());
        mvc.perform(put("/api/students/{id}", id).contentType(MediaType.APPLICATION_JSON)
            .content(BODY.replace("John", "Jane").replace("{", "{\"id\":999999,")))
            .andExpect(status().isOk()).andExpect(jsonPath("$.id").value(id))
            .andExpect(jsonPath("$.firstName").value("Jane"));
        assertThat(service.findById(id).getFirstName()).isEqualTo("Jane");
        mvc.perform(delete("/api/students/{id}", id)).andExpect(status().isNoContent())
            .andExpect(content().string(""));
        mvc.perform(get("/api/students/{id}", id)).andExpect(status().isNotFound());
    }

    @Test
    void nameFilterMatchesSubstringIgnoringCase() throws Exception {
        service.save(new Student("John", "Filter", "filter@example.com", "Java"));
        mvc.perform(get("/api/students").param("name", "oHn"))
            .andExpect(status().isOk()).andExpect(jsonPath("$[0].firstName").value("John"));
        mvc.perform(get("/api/students").param("name", "iLtE"))
            .andExpect(status().isOk()).andExpect(jsonPath("$[0].lastName").value("Filter"));
        mvc.perform(get("/api/students").param("name", "NoSuchStudent"))
            .andExpect(status().isOk()).andExpect(content().json("[]"));
    }

    @Test
    void invalidRequestsReturn400AndMissingIds404() throws Exception {
        for (String invalid : new String[]{"{}", "null", "{", "[]", BODY.replace("john@example.com", "invalid"),
            BODY.replace("John", " "), BODY.replace("Java", "J".repeat(101))}) {
            mvc.perform(post("/api/students").contentType(MediaType.APPLICATION_JSON).content(invalid))
                .andExpect(status().isBadRequest());
        }
        mvc.perform(put("/api/students/999999").contentType(MediaType.APPLICATION_JSON).content("{}"))
            .andExpect(status().isBadRequest());
        mvc.perform(put("/api/students/999999").contentType(MediaType.APPLICATION_JSON).content(BODY))
            .andExpect(status().isNotFound());
        mvc.perform(delete("/api/students/999999")).andExpect(status().isNotFound());
        mvc.perform(get("/api/students/not-a-number")).andExpect(status().isBadRequest());
        mvc.perform(post("/api/students").contentType(MediaType.APPLICATION_JSON))
            .andExpect(status().isBadRequest());
    }

    @Test
    void postIgnoresSuppliedIdAndInfoIsPublic() throws Exception {
        Student existing = service.save(new Student("Keep", "Me", "keep@example.com", "Java"));
        mvc.perform(post("/api/students").contentType(MediaType.APPLICATION_JSON)
            .content(BODY.replace("{", "{\"id\":" + existing.getId() + ",")))
            .andExpect(status().isCreated());
        assertThat(service.findById(existing.getId()).getFirstName()).isEqualTo("Keep");
        mvc.perform(get("/api/info")).andExpect(status().isOk())
            .andExpect(jsonPath("$.studentId").value("73438"))
            .andExpect(jsonPath("$.applicationName").value("First Java CRUD REST"))
            .andExpect(jsonPath("$.version").value("2.0.0"));
    }
}
