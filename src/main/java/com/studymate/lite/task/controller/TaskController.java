package com.studymate.lite.task.controller;

import com.studymate.lite.task.dto.TaskCreateRequest;
import com.studymate.lite.task.service.TaskService;
import jakarta.validation.Valid;
import java.time.LocalDate;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @GetMapping("/")
    public String dashboard(Model model) {
        if (!model.containsAttribute("taskForm")) {
            TaskCreateRequest request = new TaskCreateRequest();
            request.setDueDate(LocalDate.now());
            model.addAttribute("taskForm", request);
        }

        model.addAttribute("todayTop3", taskService.getTopPendingTasks());
        model.addAttribute("tasks", taskService.getAllTasks());
        return "dashboard";
    }

    @PostMapping("/tasks")
    public String createTask(
            @Valid @ModelAttribute("taskForm") TaskCreateRequest request,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("todayTop3", taskService.getTopPendingTasks());
            model.addAttribute("tasks", taskService.getAllTasks());
            return "dashboard";
        }

        taskService.createTask(request);
        redirectAttributes.addFlashAttribute("message", "학습 과제가 등록되었습니다.");
        return "redirect:/";
    }

    @PostMapping("/tasks/{taskId}/complete")
    public String completeTask(@PathVariable Long taskId, RedirectAttributes redirectAttributes) {
        taskService.markDone(taskId);
        redirectAttributes.addFlashAttribute("message", "학습 과제를 완료 처리했습니다.");
        return "redirect:/";
    }
}
