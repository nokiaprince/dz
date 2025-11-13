package com.skillbox.tasktracker.web;

import com.skillbox.tasktracker.domain.Task;
import com.skillbox.tasktracker.mapper.TaskMapper;
import com.skillbox.tasktracker.service.TaskService;
import com.skillbox.tasktracker.web.dto.TaskDto;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/tasks")
public class TaskController {

    private final TaskService taskService;
    private final TaskMapper taskMapper;

    public TaskController(TaskService taskService, TaskMapper taskMapper) {
        this.taskService = taskService;
        this.taskMapper = taskMapper;
    }

    @GetMapping
    public Flux<TaskDto> findAll() {
        return taskService.findAllEnriched().map(taskMapper::toDto);
    }

    @GetMapping("/{id}")
    public Mono<ResponseEntity<TaskDto>> findById(@PathVariable String id) {
        return taskService.findByIdEnriched(id)
                .map(taskMapper::toDto)
                .map(ResponseEntity::ok)
                .defaultIfEmpty(ResponseEntity.notFound().build());
    }

    @PostMapping
    public Mono<ResponseEntity<TaskDto>> create(@Valid @RequestBody TaskDto req) {
        Task toCreate = taskMapper.toEntity(req);
        return taskService.create(toCreate)
                .map(taskMapper::toDto)
                .map(dto -> ResponseEntity.status(HttpStatus.CREATED).body(dto));
    }

    @PutMapping("/{id}")
    public Mono<ResponseEntity<TaskDto>> update(@PathVariable String id, @Valid @RequestBody TaskDto req) {
        Task patch = taskMapper.toEntity(req);
        return taskService.update(id, patch)
                .map(taskMapper::toDto)
                .map(ResponseEntity::ok)
                .defaultIfEmpty(ResponseEntity.notFound().build());
    }

    @PostMapping("/{id}/observers/{userId}")
    public Mono<ResponseEntity<TaskDto>> addObserver(@PathVariable String id, @PathVariable String userId) {
        return taskService.addObserver(id, userId)
                .map(taskMapper::toDto)
                .map(ResponseEntity::ok)
                .defaultIfEmpty(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public Mono<ResponseEntity<Void>> delete(@PathVariable String id) {
        return taskService.deleteById(id).thenReturn(ResponseEntity.noContent().build());
    }
}
