package com.studymate.lite.task.dto;

import com.studymate.lite.task.entity.TaskStatus;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record TaskView(
        Long id,
        String title,
        String category,
        TaskStatus status,
        LocalDate dueDate,
        LocalDateTime createdAt
) {
}
