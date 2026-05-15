package org.example.todoapplication.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Todo {
    private Long id;
    private String title;
    private String description;
    private TodoStatus todoStatus;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public enum TodoStatus {
        TODO,
        IN_PROGRESS,
        COMPLETED
    }
}
