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
class TodoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TodoRepository repository;

    @BeforeEach
    void cleanUp() {
        repository.deleteAll();
    }

    private Todo saved(String title) {
        Todo todo = new Todo();
        todo.setTitle(title);
        todo.setWeekday("Montag");
        return repository.save(todo);
    }

    @Test
    void postSavesTodoAsNotDone() throws Exception {
        mockMvc.perform(post("/api/todos").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Lernen\",\"weekday\":\"Freitag\",\"done\":false}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.weekday").value("Freitag"))
                .andExpect(jsonPath("$.done").value(false));
        assertEquals(1, repository.count());
    }

    @Test
    void getReturnsAllTodos() throws Exception {
        saved("Lernen");
        saved("Sport");
        mockMvc.perform(get("/api/todos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void putMarksTodoAsDone() throws Exception {
        Long id = saved("Lernen").getId();
        mockMvc.perform(put("/api/todos/" + id).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Lernen\",\"weekday\":\"Montag\",\"done\":true}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.done").value(true));
        assertEquals(true, repository.findById(id).orElseThrow().isDone());
    }

    @Test
    void putOnUnknownIdReturns404() throws Exception {
        mockMvc.perform(put("/api/todos/999999").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"x\",\"weekday\":\"Montag\",\"done\":true}"))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteRemovesOnlyThatTodo() throws Exception {
        Long id = saved("Lernen").getId();
        saved("Sport");
        mockMvc.perform(delete("/api/todos/" + id))
                .andExpect(status().isNoContent());
        assertEquals(1, repository.count());
        assertEquals(false, repository.existsById(id));
    }
}
