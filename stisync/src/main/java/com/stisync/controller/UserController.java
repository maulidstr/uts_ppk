package com.stisync.controller;

import com.stisync.dto.ApiResponse;
import com.stisync.dto.ChangePasswordRequest;
import com.stisync.dto.UpdateProfileRequest;
import com.stisync.dto.UserDTO;
import com.stisync.entity.User;
import com.stisync.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "*", maxAge = 3600)
@Tag(name = "User Management", description = "Endpoint untuk manajemen profil user")
@SecurityRequirement(name = "bearerAuth")
public class UserController {

    @Autowired
    private UserService userService;

    @GetMapping("/me")
    @Operation(
            summary = "Get profil user yang sedang login",
            description = "Mendapatkan informasi lengkap profil user yang sedang login berdasarkan JWT token"
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "Profil berhasil diambil",
                    content = @Content(schema = @Schema(implementation = ApiResponse.class))
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "401",
                    description = "Unauthorized - Token tidak valid atau expired"
            )
    })
    public ResponseEntity<?> getCurrentUser(Authentication authentication) {
        try {
            User user = userService.getCurrentUser(authentication);
            UserDTO userDTO = userService.mapToDTO(user);  // ← PENTING: Gunakan DTO

            return ResponseEntity.ok(new ApiResponse(true, "Profil user berhasil diambil", userDTO));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, e.getMessage(), null));
        }
    }

    @PutMapping("/me")
    @Operation(
            summary = "Update profil user yang sedang login",
            description = "Mengupdate informasi profil user yang sedang login. Field yang dapat diupdate: name, nimNip, phoneNumber"
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "Profil berhasil diupdate"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "400",
                    description = "Input tidak valid"
            )
    })
    public ResponseEntity<?> updateProfile(
            @RequestBody UpdateProfileRequest request,
            Authentication authentication) {
        try {
            User updatedUser = userService.updateProfile(request, authentication);
            UserDTO userDTO = userService.mapToDTO(updatedUser);  // ← PENTING: Gunakan DTO

            return ResponseEntity.ok(new ApiResponse(true, "Profil berhasil diupdate", userDTO));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, e.getMessage(), null));
        }
    }

    @PutMapping("/change-password")
    @Operation(
            summary = "Ganti password user",
            description = "User dapat mengganti password dengan memberikan password lama dan password baru. Password lama akan diverifikasi terlebih dahulu."
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "Password berhasil diubah"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "400",
                    description = "Password lama salah atau input tidak valid"
            )
    })
    public ResponseEntity<?> changePassword(
            @Valid @RequestBody ChangePasswordRequest request,
            Authentication authentication) {
        try {
            userService.changePassword(
                    request.getOldPassword(),
                    request.getNewPassword(),
                    authentication
            );
            return ResponseEntity.ok(new ApiResponse(true, "Password berhasil diubah", null));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, e.getMessage(), null));
        }
    }

    @DeleteMapping("/me")
    @Operation(
            summary = "Hapus akun user",
            description = "Menghapus akun user yang sedang login dari sistem secara permanen. Aksi ini tidak dapat dibatalkan."
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "Akun berhasil dihapus"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "400",
                    description = "Gagal menghapus akun"
            )
    })
    public ResponseEntity<?> deleteAccount(Authentication authentication) {
        try {
            userService.deleteAccount(authentication);
            return ResponseEntity.ok(new ApiResponse(true, "Akun berhasil dihapus", null));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, e.getMessage(), null));
        }
    }
}