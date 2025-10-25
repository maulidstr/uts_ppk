package com.stisync.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.Builder;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SubmissionDTO {
    private Long id;
    private String fileName;
    private String filePath;
    private String submissionNotes;
    private Double grade;
    private String feedback;
    private Boolean isLate;
    private TaskDTO task;
}
