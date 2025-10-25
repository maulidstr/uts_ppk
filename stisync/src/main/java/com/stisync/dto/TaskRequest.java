package com.stisync.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class TaskRequest {

    @NotBlank(message = "Title tidak boleh kosong")
    private String title;

    @NotBlank(message = "Description tidak boleh kosong")
    private String description;

    @NotBlank(message = "Deadline tidak boleh kosong")
    private String deadline; // Format: yyyy-MM-dd'T'HH:mm:ss

    @NotBlank(message = "Subject tidak boleh kosong")
    private String subject;

    @NotNull(message = "Max score tidak boleh kosong")
    private Integer maxScore;
}