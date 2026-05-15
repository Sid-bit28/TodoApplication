package org.example.todoapplication.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class TodoDTO {
    private Long id;
    private String title;
    private String description;
    private String todoStatus;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
