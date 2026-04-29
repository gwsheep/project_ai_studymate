package com.studymate.lite.task.service;

import com.studymate.lite.common.exception.TaskNotFoundException;
import com.studymate.lite.task.dto.TaskCreateRequest;
import com.studymate.lite.task.dto.TaskView;
import com.studymate.lite.task.entity.Task;
import com.studymate.lite.task.entity.TaskStatus;
import com.studymate.lite.task.repository.TaskRepository;
import com.studymate.lite.task.support.TaskMapper;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class TaskService {

    private final TaskRepository taskRepository;
    private final TaskMapper taskMapper;

    public TaskService(TaskRepository taskRepository, TaskMapper taskMapper) {
        this.taskRepository = taskRepository;
        this.taskMapper = taskMapper;
    }

    public List<TaskView> getAllTasks() {
        return taskRepository.findAllByOrderByDueDateAscCreatedAtDesc()
                .stream()
                .map(taskMapper::toView)
                .toList();
    }

    public List<TaskView> getTopPendingTasks() {
        return taskRepository.findTop3ByStatusOrderByDueDateAscCreatedAtAsc(TaskStatus.TODO)
                .stream()
                .map(taskMapper::toView)
                .toList();
    }

    @Transactional
    public void createTask(TaskCreateRequest request) {
        taskRepository.save(toTask(request));
    }

    @Transactional
    public void markDone(Long taskId) {
        Task task = findTask(taskId);

        if (task.getStatus() == TaskStatus.TODO) {
            task.markDone();
        }
    }

    private Task toTask(TaskCreateRequest request) {
        return Task.create(
                request.getTitle().trim(),
                request.getCategory().trim(),
                request.getDueDate()
        );
    }

    private Task findTask(Long taskId) {
        return taskRepository.findById(taskId)
                .orElseThrow(() -> new TaskNotFoundException(taskId));
    }
}
