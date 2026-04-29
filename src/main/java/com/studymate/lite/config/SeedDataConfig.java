package com.studymate.lite.config;

import com.studymate.lite.task.entity.Task;
import com.studymate.lite.task.repository.TaskRepository;
import java.time.LocalDate;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SeedDataConfig {

    @Bean
    CommandLineRunner seedTasks(TaskRepository taskRepository) {
        return args -> {
            if (taskRepository.count() > 0) {
                return;
            }

            taskRepository.save(Task.create("Spring Boot 복습", "Backend", LocalDate.now()));
            taskRepository.save(Task.create("JPA 연관관계 정리", "Database", LocalDate.now().plusDays(1)));
            taskRepository.save(Task.create("알고리즘 2문제 풀이", "Problem Solving", LocalDate.now().plusDays(2)));
            taskRepository.save(Task.create("테스트 코드 작성 연습", "Testing", LocalDate.now().plusDays(3)));
            taskRepository.save(Task.create("CS 네트워크 개념 복습", "Computer Science", LocalDate.now().minusDays(1)));

            Task completedTask = Task.create("개인 프로젝트 회고 정리", "Project", LocalDate.now().minusDays(2));
            completedTask.markDone();
            taskRepository.save(completedTask);
        };
    }
}
