package com.stisync.controller;

import com.stisync.dto.*;
import com.stisync.service.KelasService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/kelas")
@RequiredArgsConstructor
@Tag(
        name = "Kelas Management",
        description = "Endpoint untuk mengelola data kelas, termasuk pembuatan, pembaruan, penghapusan, dan manajemen mahasiswa dalam kelas."
)
public class KelasController {

    private final KelasService kelasService;

    @Operation(
            summary = "Membuat kelas baru",
            description = "Endpoint ini digunakan oleh admin untuk menambahkan kelas baru ke dalam sistem."
    )
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<KelasResponse>> createKelas(
            @Valid @RequestBody CreateKelasRequest request) {
        try {
            KelasResponse kelas = kelasService.createKelas(request);
            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body(new ApiResponse<>(true, "Kelas berhasil dibuat", kelas));
        } catch (Exception e) {
            return ResponseEntity
                    .badRequest()
                    .body(new ApiResponse<>(false, e.getMessage(), null));
        }
    }

    @Operation(
            summary = "Menampilkan semua kelas",
            description = "Mengambil daftar seluruh kelas yang terdaftar dalam sistem. Hanya dapat diakses oleh admin."
    )
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<KelasResponse>>> getAllKelas() {
        try {
            List<KelasResponse> kelasList = kelasService.getAllKelas();
            return ResponseEntity.ok(
                    new ApiResponse<>(true, "Daftar kelas berhasil diambil", kelasList));
        } catch (Exception e) {
            return ResponseEntity
                    .badRequest()
                    .body(new ApiResponse<>(false, e.getMessage(), null));
        }
    }

    @Operation(
            summary = "Menampilkan detail kelas berdasarkan ID",
            description = "Mengambil informasi detail dari sebuah kelas tertentu berdasarkan ID-nya."
    )
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<KelasResponse>> getKelasById(@PathVariable Long id) {
        try {
            KelasResponse kelas = kelasService.getKelasById(id);
            return ResponseEntity.ok(
                    new ApiResponse<>(true, "Detail kelas berhasil diambil", kelas));
        } catch (Exception e) {
            return ResponseEntity
                    .badRequest()
                    .body(new ApiResponse<>(false, e.getMessage(), null));
        }
    }

    @Operation(
            summary = "Memperbarui data kelas",
            description = "Memperbarui informasi kelas yang sudah ada berdasarkan ID-nya. Hanya admin yang dapat melakukan perubahan."
    )
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<KelasResponse>> updateKelas(
            @PathVariable Long id,
            @Valid @RequestBody CreateKelasRequest request) {
        try {
            KelasResponse kelas = kelasService.updateKelas(id, request);
            return ResponseEntity.ok(
                    new ApiResponse<>(true, "Kelas berhasil diupdate", kelas));
        } catch (Exception e) {
            return ResponseEntity
                    .badRequest()
                    .body(new ApiResponse<>(false, e.getMessage(), null));
        }
    }

    @Operation(
            summary = "Menambahkan mahasiswa ke dalam kelas",
            description = "Admin dapat menambahkan mahasiswa tertentu ke dalam kelas yang dipilih berdasarkan ID mahasiswa dan ID kelas."
    )
    @PostMapping("/{kelasId}/mahasiswa/{mahasiswaId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<KelasResponse>> addMahasiswaToKelas(
            @PathVariable Long kelasId,
            @PathVariable Long mahasiswaId) {
        try {
            KelasResponse kelas = kelasService.addMahasiswaToKelas(kelasId, mahasiswaId);
            return ResponseEntity.ok(
                    new ApiResponse<>(true, "Mahasiswa berhasil ditambahkan ke kelas", kelas));
        } catch (Exception e) {
            return ResponseEntity
                    .badRequest()
                    .body(new ApiResponse<>(false, e.getMessage(), null));
        }
    }

    @Operation(
            summary = "Menampilkan daftar mahasiswa dalam kelas",
            description = "Mengambil seluruh mahasiswa yang terdaftar di dalam kelas tertentu berdasarkan ID kelas."
    )
    @GetMapping("/{kelasId}/mahasiswa")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<UserResponse>>> getMahasiswaInKelas(
            @PathVariable Long kelasId) {
        try {
            List<UserResponse> mahasiswas = kelasService.getMahasiswaInKelas(kelasId);
            return ResponseEntity.ok(
                    new ApiResponse<>(true, "Daftar mahasiswa berhasil diambil", mahasiswas));
        } catch (Exception e) {
            return ResponseEntity
                    .badRequest()
                    .body(new ApiResponse<>(false, e.getMessage(), null));
        }
    }

    @Operation(
            summary = "Menghapus kelas berdasarkan ID",
            description = "Menghapus data kelas dari sistem beserta keterkaitan mahasiswa di dalamnya. Hanya admin yang dapat menghapus."
    )
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteKelas(@PathVariable Long id) {
        try {
            kelasService.deleteKelas(id);
            return ResponseEntity.ok(
                    new ApiResponse<>(true, "Kelas berhasil dihapus", null));
        } catch (Exception e) {
            return ResponseEntity
                    .badRequest()
                    .body(new ApiResponse<>(false, e.getMessage(), null));
        }
    }
}
