package com.skillbox.tasktracker.service;

import com.skillbox.tasktracker.domain.Task;
import com.skillbox.tasktracker.domain.TaskStatus;
import com.skillbox.tasktracker.domain.User;
import com.skillbox.tasktracker.repository.TaskRepository;
import com.skillbox.tasktracker.repository.UserRepository;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Instant;
import java.util.HashSet;
import java.util.Set;

@Service
public class TaskService {

    private final TaskRepository taskRepository;
    private final UserRepository userRepository;

    public TaskService(TaskRepository taskRepository, UserRepository userRepository) {
        this.taskRepository = taskRepository;
        this.userRepository = userRepository;
    }

    public Flux<Task> findAllEnriched() {
        return taskRepository.findAll().flatMap(this::enrichTask);
    }

    public Mono<Task> findByIdEnriched(String id) {
        return taskRepository.findById(id).flatMap(this::enrichTask);
    }

    public Mono<Task> create(Task task) {
        Instant now = Instant.now();
        task.setId(null);
        task.setCreatedAt(now);
        task.setUpdatedAt(now);
        if (task.getStatus() == null) {
            task.setStatus(TaskStatus.TODO);
        }
        if (task.getObserverIds() == null) {
            task.setObserverIds(new HashSet<>());
        }
        return taskRepository.save(task).flatMap(this::enrichTask);
    }

    public Mono<Task> update(String id, Task patch) {
        return taskRepository.findById(id)
                .flatMap(existing -> {
                    if (patch.getName() != null) existing.setName(patch.getName());
                    if (patch.getDescription() != null) existing.setDescription(patch.getDescription());
                    if (patch.getStatus() != null) existing.setStatus(patch.getStatus());
                    if (patch.getAuthorId() != null) existing.setAuthorId(patch.getAuthorId());
                    if (patch.getAssigneeId() != null) existing.setAssigneeId(patch.getAssigneeId());
                    if (patch.getObserverIds() != null) existing.setObserverIds(patch.getObserverIds());
                    existing.setUpdatedAt(Instant.now());
                    return taskRepository.save(existing);
                })
                .flatMap(this::enrichTask);
    }

    public Mono<Void> deleteById(String id) {
        return taskRepository.deleteById(id);
    }

    public Mono<Task> addObserver(String taskId, String userId) {
        return taskRepository.findById(taskId)
                .flatMap(task -> {
                    Set<String> ids = task.getObserverIds();
                    if (ids == null) ids = new HashSet<>();
                    ids.add(userId);
                    task.setObserverIds(ids);
                    task.setUpdatedAt(Instant.now());
                    return taskRepository.save(task);
                })
                .flatMap(this::enrichTask);
    }

    private Mono<Task> enrichTask(Task task) {
        Mono<User> authorMono = (task.getAuthorId() == null)
                ? Mono.empty()
                : userRepository.findById(task.getAuthorId());
        Mono<User> assigneeMono = (task.getAssigneeId() == null)
                ? Mono.empty()
                : userRepository.findById(task.getAssigneeId());
        Flux<User> observersFlux = (task.getObserverIds() == null || task.getObserverIds().isEmpty())
                ? Flux.empty()
                : Flux.fromIterable(task.getObserverIds()).flatMap(userRepository::findById);

        // zip requires non-empty, so default empties
        Mono<User> safeAuthor = authorMono.defaultIfEmpty(null);
        Mono<User> safeAssignee = assigneeMono.defaultIfEmpty(null);
        Mono<Set<User>> observersSet = observersFlux.collect(HashSet::new, Set::add);

        return Mono.zip(safeAuthor, safeAssignee, observersSet)
                .map(tuple -> {
                    task.setAuthor(tuple.getT1());
                    task.setAssignee(tuple.getT2());
                    task.setObservers(tuple.getT3());
                    return task;
                });
    }
}
