package org.example.todoapplication.controller;

import lombok.extern.slf4j.Slf4j;
import org.example.todoapplication.dto.CreateTodoRequest;
import org.example.todoapplication.dto.TodoDTO;
import org.example.todoapplication.dto.UpdateTodoRequest;
import org.example.todoapplication.model.Todo;
import org.example.todoapplication.model.Todo.TodoStatus;
import org.example.todoapplication.service.TodoService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.config.Task;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/todos")
@Slf4j
public class TodoController {
    private final TodoService todoService;

    public TodoController(TodoService todoService) {
        this.todoService = todoService;
    }

    @GetMapping
    public ResponseEntity<List<TodoDTO>> getAllTodo(@RequestParam(required = false) String status) {
        log.info("GET /api/todo called with status: {}", status);

        TodoStatus filterStatus = null;
        if(status != null) {
            try {
                filterStatus = TodoStatus.valueOf(status.toUpperCase());
            }catch(IllegalArgumentException e) {
                log.warn("Invalid status: {}", status);
                return ResponseEntity.badRequest().build();
            }
        }

        List<Todo> todo = todoService.getAllTodos(filterStatus);
        List<TodoDTO> todoDTOs = convertToDTO(todo);
        log.info("Returning {} todos", todoDTOs.size());
        return ResponseEntity.ok(todoDTOs);
    }

    @GetMapping("/{id}")
    public ResponseEntity<TodoDTO> getTodoById(@PathVariable Long id) {
        log.info("GET /api/todos/{} called", id);

        try {
            Todo todo = todoService.getTodoById(id);
            TodoDTO todoDTO = convertToDTO(todo);
            return ResponseEntity.ok(todoDTO);
        } catch (RuntimeException e) {
            log.warn("Todo not found: {}", id);
            throw e;
        }
    }

    @PostMapping
    public ResponseEntity<TodoDTO> createTask(@RequestBody CreateTodoRequest request) {
        log.info("POST /api/todos called with title: {}", request.getTitle());

        // Validate input
        if (request.getTitle() == null || request.getTitle().isBlank()) {
            log.warn("Invalid request: title is empty");
            return ResponseEntity.badRequest().build();
        }

        Todo todo = todoService.createTodo(request.getTitle(), request.getDescription());
        TodoDTO taskDTO = convertToDTO(todo);

        log.info("Todo created with id: {}", todo.getId());
        // 201 CREATED is the correct HTTP status for resource creation
        return ResponseEntity.status(HttpStatus.CREATED).body(taskDTO);
    }

    @PutMapping("/{id}")
    public ResponseEntity<TodoDTO> updateTask(
            @PathVariable Long id,
            @RequestBody UpdateTodoRequest request) {

        log.info("PUT /api/todo/{} called", id);

        Todo todo = todoService.updateTodo(
                id,
                request.getTitle(),
                request.getDescription(),
                request.getStatus()
        );

        TodoDTO todoDTO = convertToDTO(todo);
        return ResponseEntity.ok(todoDTO);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTask(@PathVariable Long id) {
        log.info("DELETE /api/todos/{} called", id);

        todoService.deleteTodo(id);

        return ResponseEntity.noContent().build();
    }


    private TodoDTO convertToDTO(Todo todo) {
        return TodoDTO.builder()
                .id(todo.getId())
                .title(todo.getTitle())
                .description(todo.getDescription())
                .todoStatus(todo.getTodoStatus().toString())
                .createdAt(todo.getCreatedAt())
                .updatedAt(todo.getUpdatedAt())
                .build();
    }

    private List<TodoDTO> convertToDTO(List<Todo> todos) {
        return todos.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
}
