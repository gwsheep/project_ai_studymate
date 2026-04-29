package com.studymate.lite.task.repository;

import com.studymate.lite.task.entity.Task;
import com.studymate.lite.task.entity.TaskStatus;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TaskRepository extends JpaRepository<Task, Long> {

    List<Task> findAllByOrderByDueDateAscCreatedAtDesc();

    List<Task> findTop3ByStatusOrderByDueDateAscCreatedAtAsc(TaskStatus status);
}
