package com.studymate.lite.task.support;

import com.studymate.lite.task.dto.TaskView;
import com.studymate.lite.task.entity.Task;
import org.springframework.stereotype.Component;

@Component
public class TaskMapper {

    public TaskView toView(Task task) {
        return new TaskView(
                task.getId(),
                task.getTitle(),
                task.getCategory(),
                task.getStatus(),
                task.getDueDate(),
                task.getCreatedAt()
        );
    }
}
