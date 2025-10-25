package com.stisync.dto;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class GradeSubmissionRequest {

    @NotNull(message = "Nilai tidak boleh kosong")
    @DecimalMin(value = "0.0", message = "Nilai minimal 0")
    @DecimalMax(value = "100.0", message = "Nilai maksimal 100")
    private Double grade;

    private String feedback;
}