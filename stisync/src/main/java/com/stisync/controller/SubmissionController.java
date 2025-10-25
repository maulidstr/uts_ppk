package com.stisync.controller;

import com.stisync.dto.SubmissionDTO;
import com.stisync.dto.ApiResponse;
import com.stisync.dto.GradeSubmissionRequest;
import com.stisync.entity.Submission;
import com.stisync.entity.Task;
import com.stisync.entity.User;
import com.stisync.service.SubmissionService;
import com.stisync.service.TaskService;
import com.stisync.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;


@RestController
@RequestMapping("/api/submissions")
@CrossOrigin(origins = "*", maxAge = 3600)
@Tag(name = "Submission Management", description = "Endpoint untuk pengumpulan dan penilaian tugas")
@SecurityRequirement(name = "bearerAuth")
public class SubmissionController {

    private final SubmissionService submissionService;
    private final TaskService taskService;
    private final UserService userService;

    private final Path submissionDir = Paths.get("uploads/submissions");

    @Autowired
    public SubmissionController(SubmissionService submissionService,
                                TaskService taskService,
                                UserService userService) throws IOException {
        this.submissionService = submissionService;
        this.taskService = taskService;
        this.userService = userService;

        // Buat folder jika belum ada
        if (!Files.exists(submissionDir)) {
            Files.createDirectories(submissionDir);
        }
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('MAHASISWA')")
    @Operation(
            summary = "Submit tugas (Mahasiswa only)",
            description = "Endpoint untuk mahasiswa mengumpulkan tugas. File akan disimpan di server.",
            responses = {
                    @io.swagger.v3.oas.annotations.responses.ApiResponse(
                            responseCode = "201",
                            description = "Tugas berhasil dikumpulkan"
                    ),
                    @io.swagger.v3.oas.annotations.responses.ApiResponse(
                            responseCode = "400",
                            description = "Error saat submit tugas"
                    )
            }
    )
    public ResponseEntity<?> submitTask(
            @RequestParam("taskId") Long taskId,
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "notes", required = false) String notes,
            Authentication authentication) {

        System.out.println("=== SUBMIT TASK DEBUG ===");
        System.out.println("taskId: " + taskId);
        System.out.println("file: " + (file != null ? file.getOriginalFilename() : "NULL"));
        System.out.println("file size: " + (file != null ? file.getSize() : 0));
        System.out.println("notes: " + notes);

        try {
            if (file == null || file.isEmpty()) {
                return ResponseEntity.badRequest()
                        .body(new ApiResponse(false, "File tidak boleh kosong", null));
            }

            Task task = taskService.getTaskEntityById(taskId);
            if (task == null) {
                return ResponseEntity.badRequest()
                        .body(new ApiResponse(false, "Task tidak ditemukan", null));
            }

            User user = userService.getCurrentUser(authentication);
            if (user == null) {
                return ResponseEntity.badRequest()
                        .body(new ApiResponse(false, "User tidak ditemukan", null));
            }

            System.out.println("User: " + user.getEmail() + " submitting task: " + task.getTitle());

            String storedFileName = submissionService.saveSubmissionFile(file, taskId, user.getId());
            String originalFileName = file.getOriginalFilename();

            System.out.println("File saved: " + storedFileName);

            Submission submission = submissionService.createSubmission(
                    task, storedFileName, originalFileName, notes, user
            );

            System.out.println("Submission created with ID: " + submission.getId());

            SubmissionDTO submissionDTO = submissionService.mapToDTO(submission);

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(new ApiResponse(true, "Tugas berhasil dikumpulkan", submissionDTO));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, e.getMessage(), null));
        } catch (Exception e) {
            System.out.println("ERROR: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, "Gagal mengumpulkan tugas: " + e.getMessage(), null));
        }
    }

    @GetMapping("/my")
    @PreAuthorize("hasRole('MAHASISWA')")
    @Operation(
            summary = "Lihat submission saya (Mahasiswa only)",
            description = "Mengambil semua submission milik mahasiswa yang sedang login",
            responses = {
                    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Daftar submission berhasil diambil"),
                    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Error saat mengambil submission")
            }
    )
    public ResponseEntity<?> getMySubmissions(Authentication authentication) {
        try {
            User user = userService.getCurrentUser(authentication);
            List<SubmissionDTO> submissionDTOs = submissionService.getSubmissionsByUser(user)
                    .stream()
                    .map(submissionService::mapToDTO)
                    .collect(Collectors.toList());
            return ResponseEntity.ok(new ApiResponse(true, "Daftar submission berhasil diambil", submissionDTOs));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, e.getMessage()));
        }
    }


    @GetMapping("/task/{taskId}")
    @PreAuthorize("hasRole('DOSEN')")
    @Operation(
            summary = "Lihat semua submission untuk suatu tugas (Dosen only)",
            description = "Mengambil semua submission dari mahasiswa untuk task tertentu yang dibuat dosen",
            responses = {
                    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Daftar submission berhasil diambil"),
                    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Error saat mengambil submission")
            }
    )
    public ResponseEntity<?> getSubmissionsByTask(@PathVariable Long taskId) {
        try {
            List<SubmissionDTO> submissions = submissionService.getSubmissionsByTaskDTO(taskId);
            return ResponseEntity.ok(new ApiResponse(true, "Daftar submission task berhasil diambil", submissions));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, e.getMessage()));
        }
    }

    @PutMapping("/{id}/grade")
    @PreAuthorize("hasRole('DOSEN')")
    @Operation(
            summary = "Beri nilai dan feedback untuk submission (Dosen only)",
            description = "Memberikan nilai dan feedback untuk submission mahasiswa",
            responses = {
                    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Nilai berhasil diberikan"),
                    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Error saat memberi nilai")
            }
    )
    public ResponseEntity<?> gradeSubmission(
            @PathVariable Long id,
            @RequestBody GradeSubmissionRequest request) {
        try {
            Submission gradedSubmissionEntity = submissionService.gradeSubmission(
                    id,
                    request.getGrade(),
                    request.getFeedback()
            );

            SubmissionDTO gradedSubmissionDTO = submissionService.mapToDTO(gradedSubmissionEntity);

            return ResponseEntity.ok(
                    new ApiResponse(true, "Nilai berhasil diberikan", gradedSubmissionDTO)
            );
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, e.getMessage()));
        }
    }
    @GetMapping("/download/{fileName:.+}")
    @PreAuthorize("hasAnyRole('MAHASISWA','DOSEN')")
    @Operation(
            summary = "Download file submission or instruction",
            description = "Mengunduh file submission mahasiswa atau file instruksi dari dosen",
            responses = {
                    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "File berhasil diunduh"),
                    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Tidak memiliki akses"),
                    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "File tidak ditemukan")
            }
    )
    public ResponseEntity<Resource> downloadFile(
            @PathVariable String fileName,
            @RequestParam(required = false) String type,
            Authentication authentication) {

        System.out.println("=== DEBUG DOWNLOAD START ===");
        System.out.println("fileName: " + fileName);
        System.out.println("type: " + type);
        System.out.println("authentication: " + authentication.getName());

        try {
            Resource resource;
            Path filePath;

            User currentUser = userService.getCurrentUser(authentication);
            System.out.println("currentUser: " + currentUser.getEmail() + " | Role: " + currentUser.getRole());

            boolean isDosen = authentication.getAuthorities().stream()
                    .anyMatch(a -> a.getAuthority().equals("ROLE_DOSEN"));
            boolean isMahasiswa = authentication.getAuthorities().stream()
                    .anyMatch(a -> a.getAuthority().equals("ROLE_MAHASISWA"));

            System.out.println("isDosen: " + isDosen + " | isMahasiswa: " + isMahasiswa);

            if (type == null || type.isEmpty()) {
                if (fileName.startsWith("submission_")) {
                    type = "submission";
                } else if (fileName.startsWith("instruction_")) {
                    type = "instruction";
                } else {
                    System.out.println("ERROR: Invalid fileName format");
                    return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
                }
            }

            System.out.println("Final type: " + type);

            if (isDosen && "submission".equals(type)) {
                System.out.println("FLOW: Dosen download submission");
                resource = submissionService.loadSubmissionFile(fileName);
                filePath = Paths.get("uploads/submissions").resolve(fileName).normalize();

            } else if (isMahasiswa && "instruction".equals(type)) {
                System.out.println("FLOW: Mahasiswa download instruction");
                resource = submissionService.loadInstructionFile(fileName);
                filePath = Paths.get("uploads/instructions").resolve(fileName).normalize();

            } else if (isDosen && "instruction".equals(type)) {
                System.out.println("FLOW: Dosen download instruction");
                resource = submissionService.loadInstructionFile(fileName);
                filePath = Paths.get("uploads/instructions").resolve(fileName).normalize();

            } else if (isMahasiswa && "submission".equals(type)) {
                System.out.println("FLOW: Mahasiswa download own submission");
                resource = submissionService.loadSubmissionFileByUser(fileName, currentUser);
                filePath = Paths.get("uploads/submissions").resolve(fileName).normalize();

            } else {
                System.out.println("ERROR: No matching flow. isDosen=" + isDosen + ", isMahasiswa=" + isMahasiswa + ", type=" + type);
                return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
            }

            System.out.println("Resource loaded: " + resource.getFilename());
            System.out.println("File path: " + filePath);

            String contentType = Files.probeContentType(filePath);
            if (contentType == null) {
                contentType = "application/octet-stream";
            }

            System.out.println("Content-Type: " + contentType);
            System.out.println("=== DEBUG DOWNLOAD SUCCESS ===");

            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(contentType))
                    .header(HttpHeaders.CONTENT_DISPOSITION,
                            "attachment; filename=\"" + resource.getFilename() + "\"")
                    .body(resource);

        } catch (Exception e) {
            System.out.println("=== ERROR OCCURRED ===");
            System.out.println("Error Type: " + e.getClass().getName());
            System.out.println("Error Message: " + e.getMessage());
            e.printStackTrace();
            System.out.println("======================");

            if (e.getMessage() != null && e.getMessage().contains("File tidak ditemukan")) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
            } else if (e instanceof AccessDeniedException) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
            }
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}