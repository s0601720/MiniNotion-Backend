package de.htw_berlin.mininotion;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class DeadlineControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private DeadlineRepository repository;

    @BeforeEach
    void cleanUp() {
        repository.deleteAll();
    }

    private void create(String title, String dueDate) throws Exception {
        mockMvc.perform(post("/api/deadlines").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"" + title + "\",\"dueDate\":\"" + dueDate + "\"}"))
                .andExpect(status().isOk());
    }

    @Test
    void getReturnsDeadlinesSortedByDate() throws Exception {
        create("Klausur", "2027-01-25");
        create("WebTech", "2027-01-17");
        mockMvc.perform(get("/api/deadlines"))
                .andExpect(jsonPath("$[0].title").value("WebTech"))
                .andExpect(jsonPath("$[0].dueDate").value("2027-01-17"))
                .andExpect(jsonPath("$[1].title").value("Klausur"));
    }

    @Test
    void deleteRemovesDeadline() throws Exception {
        create("WebTech", "2027-01-17");
        Long id = repository.findAll().get(0).getId();
        mockMvc.perform(delete("/api/deadlines/" + id))
                .andExpect(status().isNoContent());
        assertEquals(0, repository.count());
    }
}
