package com.skillbox.tasktracker.web;

import com.skillbox.tasktracker.domain.User;
import com.skillbox.tasktracker.mapper.UserMapper;
import com.skillbox.tasktracker.service.UserService;
import com.skillbox.tasktracker.web.dto.UserDto;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/users")
public class UserController {

    private final UserService userService;
    private final UserMapper userMapper;

    public UserController(UserService userService, UserMapper userMapper) {
        this.userService = userService;
        this.userMapper = userMapper;
    }

    @GetMapping
    public Flux<UserDto> findAll() {
        return userService.findAll().map(userMapper::toDto);
    }

    @GetMapping("/{id}")
    public Mono<ResponseEntity<UserDto>> findById(@PathVariable String id) {
        return userService.findById(id)
                .map(userMapper::toDto)
                .map(ResponseEntity::ok)
                .defaultIfEmpty(ResponseEntity.notFound().build());
    }

    @PostMapping
    public Mono<ResponseEntity<UserDto>> create(@Valid @RequestBody UserDto req) {
        User entity = userMapper.toEntity(req);
        entity.setId(null);
        return userService.create(entity)
                .map(userMapper::toDto)
                .map(dto -> ResponseEntity.status(HttpStatus.CREATED).body(dto));
    }

    @PutMapping("/{id}")
    public Mono<ResponseEntity<UserDto>> update(@PathVariable String id, @Valid @RequestBody UserDto req) {
        User patch = userMapper.toEntity(req);
        return userService.update(id, patch)
                .map(userMapper::toDto)
                .map(ResponseEntity::ok)
                .defaultIfEmpty(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public Mono<ResponseEntity<Void>> delete(@PathVariable String id) {
        return userService.deleteById(id).thenReturn(ResponseEntity.noContent().build());
    }
}
