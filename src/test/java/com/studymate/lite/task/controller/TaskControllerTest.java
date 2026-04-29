package com.studymate.lite.task.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import com.studymate.lite.common.exception.GlobalExceptionHandler;
import com.studymate.lite.common.exception.TaskNotFoundException;
import com.studymate.lite.task.dto.TaskView;
import com.studymate.lite.task.entity.TaskStatus;
import com.studymate.lite.task.service.TaskService;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(TaskController.class)
@Import(GlobalExceptionHandler.class)
class TaskControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private TaskService taskService;

    @Test
    void dashboardReturnsDashboardViewWithModelAttributes() throws Exception {
        when(taskService.getTopPendingTasks()).thenReturn(List.of(sampleTaskView(1L, "Top Task")));
        when(taskService.getAllTasks()).thenReturn(List.of(sampleTaskView(2L, "All Task")));

        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view().name("dashboard"))
                .andExpect(model().attributeExists("taskForm"))
                .andExpect(model().attributeExists("todayTop3"))
                .andExpect(model().attributeExists("tasks"));
    }

    @Test
    void createTaskWithValidRequestRedirectsToRoot() throws Exception {
        mockMvc.perform(post("/tasks")
                        .param("title", "Spring 정리")
                        .param("category", "Backend")
                        .param("dueDate", LocalDate.now().plusDays(1).toString()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"))
                .andExpect(flash().attribute("message", "학습 과제가 등록되었습니다."));

        verify(taskService).createTask(any());
    }

    @Test
    void createTaskWithInvalidRequestReturnsDashboard() throws Exception {
        when(taskService.getTopPendingTasks()).thenReturn(List.of());
        when(taskService.getAllTasks()).thenReturn(List.of());

        mockMvc.perform(post("/tasks")
                        .param("title", "")
                        .param("category", "")
                        .param("dueDate", LocalDate.now().minusDays(1).toString()))
                .andExpect(status().isOk())
                .andExpect(view().name("dashboard"))
                .andExpect(model().attributeHasFieldErrors("taskForm", "title", "category", "dueDate"));

        verify(taskService).getTopPendingTasks();
        verify(taskService).getAllTasks();
        verify(taskService, never()).createTask(any());
    }

    @Test
    void completeTaskRedirectsToRoot() throws Exception {
        mockMvc.perform(post("/tasks/{taskId}/complete", 1L))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"))
                .andExpect(flash().attribute("message", "학습 과제를 완료 처리했습니다."));

        verify(taskService).markDone(1L);
    }

    @Test
    void completeTaskRedirectsWithMessageWhenTaskDoesNotExist() throws Exception {
        doThrow(new TaskNotFoundException(999L)).when(taskService).markDone(999L);

        mockMvc.perform(post("/tasks/{taskId}/complete", 999L))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"))
                .andExpect(flash().attribute("message", "존재하지 않는 학습 과제입니다."));

        verify(taskService).markDone(999L);
    }

    private TaskView sampleTaskView(Long id, String title) {
        return new TaskView(
                id,
                title,
                "Backend",
                TaskStatus.TODO,
                LocalDate.now().plusDays(1),
                LocalDateTime.now()
        );
    }
}
