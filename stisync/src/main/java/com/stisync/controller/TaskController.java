package com.stisync.controller;

import com.stisync.dto.ApiResponse;
import com.stisync.dto.TaskRequest;
import com.stisync.dto.TaskResponse;
import com.stisync.entity.Kelas;
import com.stisync.entity.User;
import com.stisync.service.TaskService;
import com.stisync.service.UserService;
import com.stisync.repository.KelasRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/tasks")
@RequiredArgsConstructor
@Tag(
        name = "Task Management",
        description = "Endpoint untuk membuat, mengedit, menghapus, dan menampilkan tugas. " +
                "Dosen dapat mengelola tugas, mahasiswa dapat melihat daftar tugas."
)
@SecurityRequirement(name = "bearerAuth")
public class TaskController {

    private final TaskService taskService;
    private final KelasRepository kelasRepository;
    private final UserService userService;

    @Operation(
            summary = "Buat tugas baru (Dosen only)",
            description = "Dosen dapat membuat tugas baru dengan upload file instruksi opsional. " +
                    "File disimpan di folder uploads/instructions/."
    )
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('DOSEN')")
    public ResponseEntity<ApiResponse<TaskResponse>> createTask(
            @RequestParam("title") String title,
            @RequestParam("description") String description,
            @RequestParam("deadline") String deadline,
            @RequestParam("subject") String subject,
            @RequestParam("maxScore") Integer maxScore,
            @RequestParam("kelasId") Long kelasId,
            @RequestParam(value = "instructionFile", required = false) MultipartFile instructionFile,
            Authentication authentication) {

        try {
            TaskRequest request = new TaskRequest();
            request.setTitle(title);
            request.setDescription(description);
            request.setDeadline(deadline);
            request.setSubject(subject);
            request.setMaxScore(maxScore);

            Kelas kelas = kelasRepository.findById(kelasId)
                    .orElseThrow(() -> new RuntimeException("Kelas tidak ditemukan"));

            String email = authentication.getName();
            TaskResponse task = taskService.createTask(request, email, instructionFile, kelas);

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(new ApiResponse<>(true, "Task berhasil dibuat", task));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse<>(false, e.getMessage(), null));
        }
    }

    @Operation(
            summary = "Ambil semua tugas milik dosen (Dosen only)",
            description = "Menampilkan daftar semua tugas yang dibuat oleh dosen yang sedang login."
    )
    @GetMapping
    @PreAuthorize("hasRole('DOSEN')")
    public ResponseEntity<ApiResponse<List<TaskResponse>>> getMyTasks(Authentication authentication) {
        try {
            String email = authentication.getName();
            List<TaskResponse> tasks = taskService.getTasksByDosen(email);
            return ResponseEntity.ok(new ApiResponse<>(true, "Daftar task berhasil diambil", tasks));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse<>(false, e.getMessage(), null));
        }
    }

    @Operation(
            summary = "Lihat detail tugas berdasarkan ID (Dosen only)",
            description = "Mengambil detail lengkap dari satu tugas berdasarkan ID, termasuk deskripsi dan file instruksi."
    )
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('DOSEN')")
    public ResponseEntity<ApiResponse<TaskResponse>> getTaskById(
            @Parameter(description = "ID tugas yang ingin dilihat", required = true)
            @PathVariable Long id,
            Authentication authentication) {
        try {
            String email = authentication.getName();
            TaskResponse task = taskService.getTaskById(id, email);
            return ResponseEntity.ok(new ApiResponse<>(true, "Detail task berhasil diambil", task));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse<>(false, e.getMessage(), null));
        }
    }

    @Operation(
            summary = "Update tugas (Dosen only)",
            description = "Update info tugas termasuk file instruksi baru opsional. File lama diganti jika diupload."
    )
    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('DOSEN')")
    public ResponseEntity<ApiResponse<TaskResponse>> updateTask(
            @PathVariable Long id,
            @RequestParam(value = "title", required = false) String title,
            @RequestParam(value = "description", required = false) String description,
            @RequestParam(value = "deadline", required = false) String deadline,
            @RequestParam(value = "maxScore", required = false) Integer maxScore,
            @RequestParam(value = "instructionFile", required = false) MultipartFile instructionFile,
            Authentication authentication) {
        try {
            TaskRequest request = new TaskRequest();
            request.setTitle(title);
            request.setDescription(description);
            request.setDeadline(deadline);
            request.setMaxScore(maxScore);

            String email = authentication.getName();
            TaskResponse task = taskService.updateTask(id, request, email, instructionFile);

            return ResponseEntity.ok(new ApiResponse<>(true, "Task berhasil diupdate", task));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse<>(false, e.getMessage(), null));
        }
    }

    @Operation(
            summary = "Hapus tugas (Dosen only)",
            description = "Menghapus tugas berdasarkan ID. Hanya dosen pembuat yang bisa menghapus."
    )
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('DOSEN')")
    public ResponseEntity<ApiResponse<Void>> deleteTask(
            @PathVariable Long id,
            Authentication authentication) {
        try {
            String email = authentication.getName();
            taskService.deleteTask(id, email);
            return ResponseEntity.ok(new ApiResponse<>(true, "Task berhasil dihapus", null));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse<>(false, e.getMessage(), null));
        }
    }

    @Operation(
            summary = "Lihat daftar tugas yang tersedia (Mahasiswa only)",
            description = "Menampilkan daftar tugas aktif untuk mahasiswa berdasarkan kelas yang diikuti."
    )
    @GetMapping("/available")
    @PreAuthorize("hasRole('MAHASISWA')")
    public ResponseEntity<ApiResponse<List<TaskResponse>>> getAvailableTasks(Authentication authentication) {
        System.out.println("Username: " + authentication.getName());
        System.out.println("Authorities: " + authentication.getAuthorities());

        try {
            User mahasiswa = userService.getCurrentUser(authentication);
            List<Kelas> kelasList = mahasiswa.getKelasList();
            List<TaskResponse> tasks = taskService.getAvailableTasksByKelas(kelasList);

            return ResponseEntity.ok(new ApiResponse<>(true, "Daftar task tersedia berhasil diambil", tasks));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse<>(false, e.getMessage(), null));
        }
    }

    @Operation(
            summary = "Lihat tugas berdasarkan kelas (Dosen only)",
            description = "Menampilkan daftar tugas untuk kelas tertentu yang dibuat oleh dosen."
    )
    @GetMapping("/kelas/{kelasId}")
    @PreAuthorize("hasRole('DOSEN')")
    public ResponseEntity<ApiResponse<List<TaskResponse>>> getTasksByKelas(
            @Parameter(description = "ID kelas", required = true)
            @PathVariable Long kelasId,
            Authentication authentication) {
        try {
            String email = authentication.getName();
            List<TaskResponse> tasks = taskService.getTasksByKelas(kelasId, email);
            return ResponseEntity.ok(new ApiResponse<>(true, "Daftar task kelas berhasil diambil", tasks));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse<>(false, e.getMessage(), null));
        }
    }
}
