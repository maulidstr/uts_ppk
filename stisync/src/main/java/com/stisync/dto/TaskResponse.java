package com.stisync.dto;

import com.stisync.entity.Task;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class TaskResponse {
    private Long id;
    private String title;
    private String description;
    private LocalDateTime deadline;
    private String subject;
    private Integer maxScore;
    private String instructionFileName;
    private String instructionFilePath;
    private Long instructionFileSize;
    private LocalDateTime createdAt;
    private UserResponse createdBy;

    public static TaskResponse fromEntity(Task task) {
        TaskResponse response = new TaskResponse();
        response.setId(task.getId());
        response.setTitle(task.getTitle());
        response.setDescription(task.getDescription());
        response.setDeadline(task.getDeadline());
        response.setSubject(task.getSubject());
        response.setMaxScore(task.getMaxScore());
        response.setInstructionFileName(task.getInstructionFileName());
        response.setInstructionFilePath(task.getInstructionFilePath());
        response.setCreatedAt(task.getCreatedAt());

        UserResponse creator = new UserResponse();
        creator.setId(task.getCreatedBy().getId());
        creator.setName(task.getCreatedBy().getName());
        creator.setEmail(task.getCreatedBy().getEmail());
        creator.setRole(task.getCreatedBy().getRole());
        response.setCreatedBy(creator);

        return response;
    }
}