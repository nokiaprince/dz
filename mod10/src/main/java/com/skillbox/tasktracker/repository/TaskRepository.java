package com.skillbox.tasktracker.repository;

import com.skillbox.tasktracker.domain.Task;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;

public interface TaskRepository extends ReactiveMongoRepository<Task, String> {
}
