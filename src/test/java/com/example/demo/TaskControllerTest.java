package com.example.demo;

import com.example.demo.model.Task;
import com.example.demo.model.TaskPriority;
import com.example.demo.model.TaskStatus;
import com.example.demo.repository.TaskRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class TaskControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TaskRepository taskRepository;

    @BeforeEach
    void setUp() {
        taskRepository.deleteAll();
    }

    @Test
    void homePageRendersTasksAndFilters() throws Exception {
        taskRepository.save(new Task("Build monolith", "Single deployable app", TaskPriority.HIGH, TaskStatus.TODO, LocalDate.now().plusDays(1)));
        taskRepository.save(new Task("Ship release", "Final check", TaskPriority.LOW, TaskStatus.DONE, null));

        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Build monolith")))
                .andExpect(content().string(containsString("Ship release")));

        mockMvc.perform(get("/").param("status", "TODO"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Build monolith")))
                .andExpect(content().string(not(containsString("Ship release"))));

        mockMvc.perform(get("/").param("q", "release"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Ship release")))
                .andExpect(content().string(not(containsString("Build monolith"))));
    }

    @Test
    void editTaskPageAndUpdateWork() throws Exception {
        Task task = taskRepository.save(new Task("Old title", "Old notes", TaskPriority.LOW, TaskStatus.TODO, null));

        mockMvc.perform(get("/tasks/{id}/edit", task.getId()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Old title")));

        mockMvc.perform(post("/tasks/{id}", task.getId())
                        .param("title", "Updated title")
                        .param("description", "Updated notes")
                        .param("priority", "HIGH")
                        .param("status", "IN_PROGRESS"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"));

        Task updated = taskRepository.findById(task.getId()).orElseThrow();
        assertEquals("Updated title", updated.getTitle());
        assertEquals(TaskPriority.HIGH, updated.getPriority());
        assertEquals(TaskStatus.IN_PROGRESS, updated.getStatus());
    }

    @Test
    void createTaskPersistsAndRedirects() throws Exception {
        mockMvc.perform(post("/tasks")
                        .param("title", "Write documentation")
                        .param("description", "Explain how to run locally")
                        .param("priority", "MEDIUM")
                        .param("status", "TODO"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"));

        assertEquals(1, taskRepository.count());
        Task saved = taskRepository.findAll().get(0);
        assertEquals("Write documentation", saved.getTitle());
    }

    @Test
    void createTaskRejectsBlankTitle() throws Exception {
        mockMvc.perform(post("/tasks")
                        .param("title", "   ")
                        .param("priority", "MEDIUM")
                        .param("status", "TODO"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Title is required")));

        assertEquals(0, taskRepository.count());
    }

    @Test
    void cycleStatusAndDeleteWork() throws Exception {
        Task task = taskRepository.save(new Task("Cycle me", "", TaskPriority.LOW, TaskStatus.TODO, null));

        mockMvc.perform(post("/tasks/{id}/status", task.getId()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"));

        assertEquals(TaskStatus.IN_PROGRESS, taskRepository.findById(task.getId()).orElseThrow().getStatus());

        mockMvc.perform(post("/tasks/{id}/delete", task.getId()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"));

        assertFalse(taskRepository.existsById(task.getId()));
    }
}
