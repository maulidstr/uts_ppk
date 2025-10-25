package com.stisync.service;

import com.stisync.entity.User;
import com.stisync.dto.UpdateProfileRequest;
import com.stisync.repository.*;
import com.stisync.dto.UserDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Optional;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public UserDTO mapToDTO(User user) {
        if (user == null) {
            return null;
        }

        return UserDTO.builder()
                .id(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .role(user.getRole())
                .nimNip(user.getNimNip())
                .phoneNumber(user.getPhoneNumber())
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .build();
    }

    @Transactional
    public User registerUser(User user) {
        if (userRepository.existsByEmail(user.getEmail())) {
            throw new RuntimeException("Email sudah terdaftar");
        }

        if (user.getPassword().length() < 6) {
            throw new RuntimeException("Password minimal 6 karakter");
        }

        user.setPassword(passwordEncoder.encode(user.getPassword()));

        String role = user.getRole().toUpperCase();
        if (!role.equals("MAHASISWA") && !role.equals("DOSEN") && !role.equals("ADMIN")) {
            throw new RuntimeException("Role tidak valid. Gunakan: MAHASISWA, DOSEN, atau ADMIN");
        }
        user.setRole(role);

        return userRepository.save(user);
    }


    public User getCurrentUser() {
        return getCurrentUserFromAuthentication(null);
    }

    public User getCurrentUser(Authentication authentication) {
        String email = authentication.getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User tidak ditemukan"));
    }

    private User getCurrentUserFromAuthentication(Authentication authentication) {
        String email;
        if (authentication != null) {
            email = authentication.getName();
        } else {
            throw new RuntimeException("Authentication tidak ditemukan");
        }

        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User tidak ditemukan"));
    }

    @Transactional
    public User updateProfile(UpdateProfileRequest request, Authentication authentication) {
        User currentUser = getCurrentUser(authentication);

        if (request.getName() != null && !request.getName().trim().isEmpty()) {
            currentUser.setName(request.getName().trim());
        }

        if (request.getNimNip() != null && !request.getNimNip().trim().isEmpty()) {
            currentUser.setNimNip(request.getNimNip().trim());
        }

        if (request.getPhoneNumber() != null && !request.getPhoneNumber().trim().isEmpty()) {
            currentUser.setPhoneNumber(request.getPhoneNumber().trim());
        }

        return userRepository.save(currentUser);
    }

    @Deprecated
    @Transactional
    public User updateProfile(User user) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        User currentUser = getCurrentUser(authentication);

        if (user.getName() != null && !user.getName().trim().isEmpty()) {
            currentUser.setName(user.getName().trim());
        }

        if (user.getNimNip() != null && !user.getNimNip().trim().isEmpty()) {
            currentUser.setNimNip(user.getNimNip().trim());
        }

        if (user.getPhoneNumber() != null && !user.getPhoneNumber().trim().isEmpty()) {
            currentUser.setPhoneNumber(user.getPhoneNumber().trim());
        }

        return userRepository.save(currentUser);
    }

    @Transactional
    public void changePassword(String oldPassword, String newPassword, Authentication authentication) {
        User currentUser = getCurrentUser(authentication);

        if (currentUser == null) {
            throw new RuntimeException("User tidak ditemukan");
        }

        if (!passwordEncoder.matches(oldPassword, currentUser.getPassword())) {
            throw new RuntimeException("Password lama salah");
        }

        if (newPassword == null || newPassword.length() < 6) {
            throw new RuntimeException("Password baru minimal 6 karakter");
        }

        if (passwordEncoder.matches(newPassword, currentUser.getPassword())) {
            throw new RuntimeException("Password baru tidak boleh sama dengan password lama");
        }

        currentUser.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(currentUser);
    }

    @Transactional
    public void deleteAccount(Authentication authentication) {
        User currentUser = getCurrentUser(authentication);

        if (currentUser == null) {
            throw new RuntimeException("User tidak ditemukan");
        }

        System.out.println("Deleting account for user: " + currentUser.getEmail());
        userRepository.delete(currentUser);
    }
    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }
    public Optional<User> findById(Long id) {
        return userRepository.findById(id);
    }
}
