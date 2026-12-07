package com.example.demo.service;

import com.example.demo.model.Task;
import com.example.demo.model.TaskStatus;
import com.example.demo.repository.TaskRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class TaskService {

    private final TaskRepository taskRepository;

    public TaskService(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    @Transactional(readOnly = true)
    public List<Task> findTasks(TaskStatus status, String query) {
        String pattern = (query == null || query.isBlank())
                ? "%"
                : "%" + query.trim().toLowerCase() + "%";
        if (status == null) {
            return taskRepository.searchAll(pattern);
        }
        return taskRepository.searchByStatus(status, pattern);
    }

    @Transactional(readOnly = true)
    public Task getTask(Long id) {
        return taskRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Task not found: " + id));
    }

    @Transactional(readOnly = true)
    public TaskSummary getSummary() {
        long total = taskRepository.count();
        long todo = taskRepository.countByStatus(TaskStatus.TODO);
        long inProgress = taskRepository.countByStatus(TaskStatus.IN_PROGRESS);
        long done = taskRepository.countByStatus(TaskStatus.DONE);
        return new TaskSummary(total, todo, inProgress, done);
    }

    public Task save(Task task) {
        return taskRepository.save(task);
    }

    public Task update(Long id, Task formTask) {
        Task existing = getTask(id);
        existing.setTitle(formTask.getTitle());
        existing.setDescription(formTask.getDescription());
        existing.setPriority(formTask.getPriority());
        existing.setStatus(formTask.getStatus());
        existing.setDueDate(formTask.getDueDate());
        return taskRepository.save(existing);
    }

    public Task cycleStatus(Long id) {
        Task existing = getTask(id);
        existing.setStatus(existing.getStatus().next());
        return taskRepository.save(existing);
    }

    public void delete(Long id) {
        if (!taskRepository.existsById(id)) {
            throw new IllegalArgumentException("Task not found: " + id);
        }
        taskRepository.deleteById(id);
    }

    public record TaskSummary(long total, long todo, long inProgress, long done) {
    }
}
