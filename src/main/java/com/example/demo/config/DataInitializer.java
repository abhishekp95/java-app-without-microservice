package com.example.demo.config;

import com.example.demo.model.Task;
import com.example.demo.model.TaskPriority;
import com.example.demo.model.TaskStatus;
import com.example.demo.repository.TaskRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.LocalDate;
import java.util.List;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner seedTasks(TaskRepository taskRepository) {
        return args -> {
            if (taskRepository.count() == 0) {
                taskRepository.saveAll(List.of(
                        new Task(
                                "Set up project backlog",
                                "Organize initial tasks and milestones inside the monolithic Spring Boot app.",
                                TaskPriority.HIGH,
                                TaskStatus.DONE,
                                LocalDate.now().minusDays(1)
                        ),
                        new Task(
                                "Review Thymeleaf templates",
                                "Verify task creation, status cycling, search, and editing flows in the browser.",
                                TaskPriority.MEDIUM,
                                TaskStatus.IN_PROGRESS,
                                LocalDate.now().plusDays(2)
                        ),
                        new Task(
                                "Write integration tests",
                                "Add MockMvc tests covering the web controller and H2 persistence.",
                                TaskPriority.LOW,
                                TaskStatus.TODO,
                                LocalDate.now().plusDays(5)
                        )
                ));
            }
        };
    }
}
