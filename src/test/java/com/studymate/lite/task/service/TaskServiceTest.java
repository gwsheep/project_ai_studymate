package com.studymate.lite.task.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.studymate.lite.common.exception.TaskNotFoundException;
import com.studymate.lite.task.dto.TaskCreateRequest;
import com.studymate.lite.task.dto.TaskView;
import com.studymate.lite.task.entity.Task;
import com.studymate.lite.task.repository.TaskRepository;
import com.studymate.lite.task.support.TaskMapper;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    @Mock
    private TaskRepository taskRepository;

    private TaskService taskService;

    @BeforeEach
    void setUp() {
        taskService = new TaskService(taskRepository, new TaskMapper());
    }

    @Test
    void getAllTasksReturnsMappedViews() {
        Task firstTask = Task.create("Spring Boot", "Backend", LocalDate.now());
        Task secondTask = Task.create("JPA", "Database", LocalDate.now().plusDays(1));
        when(taskRepository.findAllByOrderByDueDateAscCreatedAtDesc()).thenReturn(List.of(firstTask, secondTask));

        List<TaskView> result = taskService.getAllTasks();

        assertThat(result).hasSize(2);
        assertThat(result.get(0).title()).isEqualTo("Spring Boot");
        assertThat(result.get(0).category()).isEqualTo("Backend");
        assertThat(result.get(1).title()).isEqualTo("JPA");
    }

    @Test
    void createTaskTrimsInputBeforeSaving() {
        TaskCreateRequest request = new TaskCreateRequest();
        request.setTitle("  테스트 코드 작성  ");
        request.setCategory("  Testing  ");
        request.setDueDate(LocalDate.now().plusDays(1));

        taskService.createTask(request);

        ArgumentCaptor<Task> captor = ArgumentCaptor.forClass(Task.class);
        verify(taskRepository).save(captor.capture());
        Task savedTask = captor.getValue();
        assertThat(savedTask.getTitle()).isEqualTo("테스트 코드 작성");
        assertThat(savedTask.getCategory()).isEqualTo("Testing");
        assertThat(savedTask.getDueDate()).isEqualTo(request.getDueDate());
    }

    @Test
    void markDoneMarksTodoTaskAsDone() {
        Task task = Task.create("알고리즘", "PS", LocalDate.now().plusDays(1));
        when(taskRepository.findById(1L)).thenReturn(Optional.of(task));

        taskService.markDone(1L);

        assertThat(task.getStatus().name()).isEqualTo("DONE");
    }

    @Test
    void markDoneDoesNothingWhenTaskAlreadyDone() {
        Task task = Task.create("회고", "Project", LocalDate.now().plusDays(1));
        task.markDone();
        when(taskRepository.findById(1L)).thenReturn(Optional.of(task));

        taskService.markDone(1L);

        assertThat(task.getStatus().name()).isEqualTo("DONE");
        verify(taskRepository, never()).save(any());
    }

    @Test
    void markDoneThrowsTaskNotFoundExceptionWhenTaskIsMissing() {
        when(taskRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> taskService.markDone(999L))
                .isInstanceOf(TaskNotFoundException.class)
                .hasMessage("Task not found: 999");
    }
}
