package com.stisync.service;

import com.stisync.dto.TaskRequest;
import com.stisync.dto.TaskResponse;
import com.stisync.entity.Task;
import com.stisync.entity.User;
import com.stisync.repository.TaskRepository;
import com.stisync.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.beans.factory.annotation.Value;
import com.stisync.entity.Kelas;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TaskService {

    private final TaskRepository taskRepository;
    private final UserRepository userRepository;

    @Value("${upload.path.instructions}")
    private String uploadDir;

    @Transactional
    public TaskResponse createTask(TaskRequest request, String dosenEmail, MultipartFile instructionFile, Kelas kelas) {
        User dosen = userRepository.findByEmail(dosenEmail)
                .orElseThrow(() -> new RuntimeException("Dosen tidak ditemukan"));

        Task task = new Task();
        task.setTitle(request.getTitle());
        task.setDescription(request.getDescription());
        task.setDeadline(parseDeadline(request.getDeadline()));
        task.setSubject(request.getSubject());
        task.setMaxScore(request.getMaxScore());
        task.setCreatedBy(dosen);
        task.setKelas(kelas);

        if (instructionFile != null && !instructionFile.isEmpty()) {
            try {
                String fileName = saveInstructionFile(instructionFile);
                task.setInstructionFileName(instructionFile.getOriginalFilename());
                task.setInstructionFilePath(fileName);
            } catch (IOException e) {
                throw new RuntimeException("Gagal menyimpan file instruksi: " + e.getMessage());
            }
        }

        Task savedTask = taskRepository.save(task);
        return TaskResponse.fromEntity(savedTask);
    }

    @Transactional(readOnly = true)
    public Task getTaskEntityById(Long id) {
        return taskRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Task tidak ditemukan"));
    }

    @Transactional(readOnly = true)
    public List<TaskResponse> getTasksByDosen(String dosenEmail) {
        User dosen = userRepository.findByEmail(dosenEmail)
                .orElseThrow(() -> new RuntimeException("Dosen tidak ditemukan"));

        return taskRepository.findByCreatedBy(dosen).stream()
                .map(TaskResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<TaskResponse> getTasksByKelas(Long kelasId, String dosenEmail) {
        User dosen = userRepository.findByEmail(dosenEmail)
                .orElseThrow(() -> new RuntimeException("Dosen tidak ditemukan"));

        return taskRepository.findAll().stream()
                .filter(task -> task.getKelas() != null)
                .filter(task -> task.getKelas().getId().equals(kelasId))
                .filter(task -> task.getCreatedBy().equals(dosen))
                .map(TaskResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public TaskResponse getTaskById(Long id, String dosenEmail) {
        Task task = getTaskEntityById(id);
        if (!task.getCreatedBy().getEmail().equals(dosenEmail)) {
            throw new RuntimeException("Anda tidak memiliki akses ke task ini");
        }
        return TaskResponse.fromEntity(task);
    }

    @Transactional
    public TaskResponse updateTask(Long id, TaskRequest request, String dosenEmail, MultipartFile instructionFile) {
        Task task = getTaskEntityById(id);

        if (!task.getCreatedBy().getEmail().equals(dosenEmail)) {
            throw new RuntimeException("Anda tidak memiliki akses ke task ini");
        }

        if (request.getTitle() != null) task.setTitle(request.getTitle());
        if (request.getDescription() != null) task.setDescription(request.getDescription());
        if (request.getDeadline() != null) task.setDeadline(parseDeadline(request.getDeadline()));
        if (request.getMaxScore() != null) task.setMaxScore(request.getMaxScore());

        if (instructionFile != null && !instructionFile.isEmpty()) {
            try {
                if (task.getInstructionFilePath() != null) deleteInstructionFile(task.getInstructionFilePath());
                String fileName = saveInstructionFile(instructionFile);
                task.setInstructionFileName(instructionFile.getOriginalFilename());
                task.setInstructionFilePath(fileName);
            } catch (IOException e) {
                throw new RuntimeException("Gagal menyimpan file instruksi: " + e.getMessage());
            }
        }

        return TaskResponse.fromEntity(taskRepository.save(task));
    }

    @Transactional
    public void deleteTask(Long id, String dosenEmail) {
        Task task = getTaskEntityById(id);
        if (!task.getCreatedBy().getEmail().equals(dosenEmail)) {
            throw new RuntimeException("Anda tidak memiliki akses ke task ini");
        }
        if (task.getInstructionFilePath() != null) deleteInstructionFile(task.getInstructionFilePath());
        taskRepository.delete(task);
    }

    @Transactional(readOnly = true)
    public List<TaskResponse> getAvailableTasksByKelas(List<Kelas> kelasList) {
        if (kelasList == null || kelasList.isEmpty()) {
            return new ArrayList<>();
        }

        List<Long> kelasIds = kelasList.stream()
                .map(Kelas::getId)
                .collect(Collectors.toList());


        return taskRepository.findAll().stream()
                .filter(task -> task.getKelas() != null)
                .filter(task -> kelasIds.contains(task.getKelas().getId()))
                .filter(task -> task.getDeadline().isAfter(LocalDateTime.now()))
                .map(TaskResponse::fromEntity)
                .collect(Collectors.toList());
    }

    private String saveInstructionFile(MultipartFile file) throws IOException {
        Path uploadPath = Paths.get(uploadDir);
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }

        String originalFilename = file.getOriginalFilename();
        String extension = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            extension = originalFilename.substring(originalFilename.lastIndexOf("."));
        }
        String uniqueFilename = "instruction_" + UUID.randomUUID() + extension;

        Path filePath = uploadPath.resolve(uniqueFilename);
        Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

        return uniqueFilename;
    }

    private void deleteInstructionFile(String fileName) {
        try {
            Path filePath = Paths.get(uploadDir, fileName);
            Files.deleteIfExists(filePath);
        } catch (IOException e) {
            System.err.println("Gagal menghapus file: " + fileName);
        }
    }

    private LocalDateTime parseDeadline(String deadline) {
        try {
            return LocalDateTime.parse(deadline, DateTimeFormatter.ISO_LOCAL_DATE_TIME);
        } catch (Exception e) {
            throw new RuntimeException("Format deadline tidak valid. Gunakan yyyy-MM-dd'T'HH:mm:ss");
        }
    }
}