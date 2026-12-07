package com.example.demo.controller;

import com.example.demo.model.Task;
import com.example.demo.model.TaskPriority;
import com.example.demo.model.TaskStatus;
import com.example.demo.service.TaskService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @ModelAttribute("priorities")
    public TaskPriority[] priorities() {
        return TaskPriority.values();
    }

    @ModelAttribute("statuses")
    public TaskStatus[] statuses() {
        return TaskStatus.values();
    }

    @GetMapping("/")
    public String index(
            @RequestParam(required = false) TaskStatus status,
            @RequestParam(required = false) String q,
            Model model
    ) {
        if (!model.containsAttribute("taskForm")) {
            model.addAttribute("taskForm", new Task());
        }
        populateDashboard(model, status, q);
        return "index";
    }

    @PostMapping("/tasks")
    public String createTask(
            @Valid @ModelAttribute("taskForm") Task taskForm,
            BindingResult bindingResult,
            @RequestParam(required = false) TaskStatus filterStatus,
            @RequestParam(required = false) String q,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            populateDashboard(model, filterStatus, q);
            return "index";
        }
        taskService.save(taskForm);
        redirectAttributes.addFlashAttribute("successMessage", "Task created.");
        return "redirect:/";
    }

    @GetMapping("/tasks/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        Task task = taskService.getTask(id);
        model.addAttribute("taskForm", task);
        return "edit";
    }

    @PostMapping("/tasks/{id}")
    public String updateTask(
            @PathVariable Long id,
            @Valid @ModelAttribute("taskForm") Task taskForm,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            taskForm.setId(id);
            return "edit";
        }
        taskService.update(id, taskForm);
        redirectAttributes.addFlashAttribute("successMessage", "Task updated.");
        return "redirect:/";
    }

    @PostMapping("/tasks/{id}/status")
    public String cycleStatus(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        Task updated = taskService.cycleStatus(id);
        redirectAttributes.addFlashAttribute(
                "successMessage",
                "Moved \"" + updated.getTitle() + "\" to " + updated.getStatus().getLabel() + "."
        );
        return "redirect:/";
    }

    @PostMapping("/tasks/{id}/delete")
    public String deleteTask(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        taskService.delete(id);
        redirectAttributes.addFlashAttribute("successMessage", "Task deleted.");
        return "redirect:/";
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public String handleNotFound(IllegalArgumentException ex, RedirectAttributes redirectAttributes) {
        redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        return "redirect:/";
    }

    private void populateDashboard(Model model, TaskStatus status, String q) {
        model.addAttribute("tasks", taskService.findTasks(status, q));
        model.addAttribute("summary", taskService.getSummary());
        model.addAttribute("selectedStatus", status);
        model.addAttribute("query", q == null ? "" : q);
    }
}
