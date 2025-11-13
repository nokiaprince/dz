package com.skillbox.tasktracker.repository;

import com.skillbox.tasktracker.domain.User;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;

public interface UserRepository extends ReactiveMongoRepository<User, String> {
}
