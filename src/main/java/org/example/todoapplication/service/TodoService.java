package org.example.todoapplication.service;

import lombok.extern.slf4j.Slf4j;
import org.example.todoapplication.exception.TodoNotFoundException;
import org.example.todoapplication.model.Todo;
import org.example.todoapplication.model.Todo.TodoStatus;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Service
@Slf4j
public class TodoService {
    private final Map<Long, Todo> todoStore = new ConcurrentHashMap<> ();

    private Long todoIdCounter = 1L;

    public List<Todo> getAllTodos(TodoStatus todoStatus) {
        log.info("Fetching all todos with status filter: {}", todoStatus);

        return todoStore.values().stream()
                .filter(todo -> todoStatus == null || todo.getTodoStatus() == todoStatus)
                .sorted(Comparator.comparing(Todo::getCreatedAt).reversed())
                .collect(Collectors.toList());
    }

    public Todo getTodoById(Long todoId) {
        log.info("Fetching todo with id: {}", todoId);
        return todoStore.values().stream()
                .filter(todo -> todo.getId().equals(todoId))
                .findFirst()
                .orElseThrow(() -> new TodoNotFoundException(todoId));
    }

    public Todo createTodo(String title, String description) {
        log.info("Creating new todo with title: {}, description: {}", title, description);

        Todo todo = Todo.builder()
                .id(todoIdCounter++)
                .title(title)
                .description(description)
                .todoStatus(TodoStatus.TODO)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        todoStore.put(todo.getId(), todo);
        log.info("Todo created with id: {}", todo.getId());
        return todo;
    }

    public Todo updateTodo(Long id, String title, String description, String statusStr) {
        log.info("Updating todo with id: {}, title: {}, description: {}, status: {}", id, title, description, statusStr);

        Todo todo = getTodoById(id);

        if(title != null && !title.isEmpty()) {
            todo.setTitle(title);
        }
        if(description != null && !description.isEmpty()) {
            todo.setDescription(description);
        }
        if(statusStr != null) {
            try {
                todo.setTodoStatus(Todo.TodoStatus.valueOf(statusStr.toUpperCase()));
            }catch(IllegalArgumentException e) {
                log.warn("Invalid status: {}", statusStr);
                throw new IllegalArgumentException("Invalid status: " + statusStr);
            }
        }

        todo.setUpdatedAt(LocalDateTime.now());
        log.info("Todo updated: {}", id);
        return todo;
    }

    public void deleteTodo(Long id) {
        log.info("Deleting task with id: {}", id);
        if(!todoStore.containsKey(id)) {
            throw new TodoNotFoundException(id);
        }
        todoStore.remove(id);
        log.info("Todo deleted with id: {}", id);
    }
}
