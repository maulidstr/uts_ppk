package com.stisync.service;

import com.stisync.dto.SubmissionDTO;
import com.stisync.dto.TaskDTO;
import com.stisync.dto.KelasDTO;
import com.stisync.entity.Submission;
import com.stisync.entity.Task;
import com.stisync.entity.Kelas;
import com.stisync.entity.User;
import com.stisync.repository.SubmissionRepository;
import com.stisync.repository.TaskRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.io.FileNotFoundException;
import java.net.MalformedURLException;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.util.*;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class SubmissionService {

    @Autowired
    private SubmissionRepository submissionRepository;

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private UserService userService;

    @Value("${upload.path.submissions:uploads/submissions}")
    private String uploadDir;

    private final String submissionUploadDir = "uploads/submissions";
    private final String instructionUploadDir = "uploads/instructions";

    @Transactional
    public Submission createSubmission(Task task, String storedFileName, String originalFileName, String notes, User user) {
        if (!"MAHASISWA".equals(user.getRole())) {
            throw new RuntimeException("Hanya mahasiswa yang dapat mengumpulkan tugas");
        }

        if (submissionRepository.existsByTaskIdAndStudentId(task.getId(), user.getId())) {
            throw new RuntimeException("Anda sudah mengumpulkan tugas ini");
        }

        Submission submission = new Submission();
        submission.setTask(task);
        submission.setStudent(user);
        submission.setFileName(originalFileName);
        submission.setFilePath(storedFileName);
        submission.setSubmissionNotes(notes);
        submission.setIsLate(LocalDateTime.now().isAfter(task.getDeadline()));

        return submissionRepository.save(submission);
    }

    public List<Submission> getSubmissionsByUser(User user) {
        if (!"MAHASISWA".equals(user.getRole())) {
            throw new RuntimeException("Hanya mahasiswa yang dapat mengakses endpoint ini");
        }
        return submissionRepository.findByStudent(user);
    }

    public SubmissionDTO mapToDTO(Submission submission) {
        Task task = submission.getTask();
        Kelas kelas = task.getKelas();

        KelasDTO kelasDTO = KelasDTO.builder()
                .id(kelas.getId())
                .namaKelas(kelas.getNamaKelas())
                .kode(kelas.getKode())
                .deskripsi(kelas.getDeskripsi())
                .tahunAjaran(kelas.getTahunAjaran())
                .semester(kelas.getSemester())
                .build();

        TaskDTO taskDTO = TaskDTO.builder()
                .id(task.getId())
                .title(task.getTitle())
                .description(task.getDescription())
                .subject(task.getSubject())
                .maxScore(task.getMaxScore())
                .kelas(kelasDTO)
                .build();

        return SubmissionDTO.builder()
                .id(submission.getId())
                .fileName(submission.getFileName())
                .filePath(submission.getFilePath())
                .submissionNotes(submission.getSubmissionNotes())
                .grade(submission.getGrade())
                .feedback(submission.getFeedback())
                .isLate(submission.getIsLate())
                .task(taskDTO)
                .build();
    }

    public List<Submission> getSubmissionsByTask(Long taskId) {
        User currentUser = getCurrentAuthenticatedUser();

        if (!"DOSEN".equals(currentUser.getRole())) {
            throw new RuntimeException("Hanya dosen yang dapat mengakses endpoint ini");
        }

        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new RuntimeException("Task tidak ditemukan"));

        if (!task.getCreatedBy().getId().equals(currentUser.getId())) {
            throw new RuntimeException("Anda tidak memiliki akses ke task ini");
        }

        return submissionRepository.findByTaskId(taskId);
    }

    public List<SubmissionDTO> getSubmissionsByTaskDTO(Long taskId) {
        return getSubmissionsByTask(taskId).stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    public Submission gradeSubmission(Long submissionId, Double grade, String feedback) {
        User currentUser = getCurrentAuthenticatedUser();

        if (!"DOSEN".equals(currentUser.getRole())) {
            throw new RuntimeException("Hanya dosen yang dapat memberikan nilai");
        }

        Submission submission = submissionRepository.findById(submissionId)
                .orElseThrow(() -> new RuntimeException("Submission tidak ditemukan"));

        if (!submission.getTask().getCreatedBy().getId().equals(currentUser.getId())) {
            throw new RuntimeException("Anda tidak memiliki akses untuk memberikan nilai");
        }

        if (grade != null) {
            if (submission.getTask().getMaxScore() != null && grade > submission.getTask().getMaxScore()) {
                throw new RuntimeException("Nilai tidak boleh melebihi nilai maksimal: " + submission.getTask().getMaxScore());
            }
            if (grade < 0) throw new RuntimeException("Nilai tidak boleh negatif");
        }

        submission.setGrade(grade);
        submission.setFeedback(feedback);
        submission.setGradedAt(LocalDateTime.now());

        return submissionRepository.save(submission);
    }

    public String saveSubmissionFile(MultipartFile file, Long taskId, Long userId) {
        try {
            Path dirPath = Paths.get(submissionUploadDir);
            if (!Files.exists(dirPath)) {
                Files.createDirectories(dirPath);
            }

            validateFile(file);

            String originalFileName = file.getOriginalFilename();
            String extension = getFileExtension(originalFileName);

            String storedFileName = String.format("submission_%d_%d_%s%s",
                    taskId, userId, UUID.randomUUID(), extension);

            Path targetLocation = dirPath.resolve(storedFileName);
            Files.copy(file.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);

            return storedFileName;
        } catch (IOException e) {
            throw new RuntimeException("Gagal menyimpan file submission: " + e.getMessage());
        }
    }

    public String saveInstructionFile(MultipartFile file, Long taskId) {
        try {
            Path dirPath = Paths.get(instructionUploadDir);
            if (!Files.exists(dirPath)) {
                Files.createDirectories(dirPath);
            }

            validateFile(file);

            String originalFileName = file.getOriginalFilename();
            String extension = getFileExtension(originalFileName);

            String storedFileName = String.format("instruction_%d_%s%s",
                    taskId, UUID.randomUUID(), extension);

            Path targetLocation = dirPath.resolve(storedFileName);
            Files.copy(file.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);

            return storedFileName;
        } catch (IOException e) {
            throw new RuntimeException("Gagal menyimpan file instruksi: " + e.getMessage());
        }
    }

    public Resource loadSubmissionFile(String fileName) {
        try {
            if (fileName.contains("..") || fileName.contains("/") || fileName.contains("\\")) {
                throw new SecurityException("Nama file tidak valid");
            }

            Path filePath = Paths.get(submissionUploadDir).resolve(fileName).normalize();
            Resource resource = new UrlResource(filePath.toUri());

            if (resource.exists() && resource.isReadable()) {
                return resource;
            } else {
                throw new FileNotFoundException("File tidak ditemukan: " + fileName);
            }
        } catch (MalformedURLException e) {
            throw new RuntimeException("Gagal memuat file: " + e.getMessage());
        } catch (FileNotFoundException e) {
            throw new RuntimeException(e.getMessage());
        }
    }

    public Resource loadInstructionFile(String fileName) {
        try {
            if (fileName.contains("..") || fileName.contains("/") || fileName.contains("\\")) {
                throw new SecurityException("Nama file tidak valid");
            }

            Path filePath = Paths.get(instructionUploadDir).resolve(fileName).normalize();
            Resource resource = new UrlResource(filePath.toUri());

            if (resource.exists() && resource.isReadable()) {
                return resource;
            } else {
                throw new FileNotFoundException("File instruksi tidak ditemukan: " + fileName);
            }
        } catch (MalformedURLException e) {
            throw new RuntimeException("Gagal memuat file instruksi: " + e.getMessage());
        } catch (FileNotFoundException e) {
            throw new RuntimeException(e.getMessage());
        }
    }

    public Resource loadSubmissionFileByUser(String fileName, User user) {
        Submission submission = submissionRepository.findByFilePath(fileName)
                .orElseThrow(() -> new RuntimeException("File tidak ditemukan"));
        if (!submission.getStudent().getId().equals(user.getId())) {
            throw new AccessDeniedException("Anda tidak memiliki akses ke file ini");
        }

        return loadSubmissionFile(fileName);
    }

    public void deleteFile(String fileName, String fileType) {
        try {
            String uploadDirPath = fileType.equals("instruction") ? instructionUploadDir : submissionUploadDir;
            Path filePath = Paths.get(uploadDirPath).resolve(fileName).normalize();

            if (Files.exists(filePath)) {
                Files.delete(filePath);
            }
        } catch (IOException e) {
            throw new RuntimeException("Gagal menghapus file: " + e.getMessage());
        }
    }

    private String getFileExtension(String fileName) {
        if (fileName != null && fileName.contains(".")) {
            return fileName.substring(fileName.lastIndexOf("."));
        }
        return "";
    }

    private void validateFile(MultipartFile file) {
        if (file.isEmpty()) {
            throw new IllegalArgumentException("File tidak boleh kosong");
        }

        long maxFileSize = 10 * 1024 * 1024; // 10MB
        if (file.getSize() > maxFileSize) {
            throw new IllegalArgumentException("Ukuran file maksimal 10MB");
        }

        String originalFileName = file.getOriginalFilename();
        if (originalFileName != null) {
            String extension = getFileExtension(originalFileName).toLowerCase();
            List<String> allowedExtensions = Arrays.asList(
                    ".pdf", ".doc", ".docx", ".txt", ".zip", ".rar",
                    ".jpg", ".jpeg", ".png", ".ppt", ".pptx", ".xls", ".xlsx"
            );

            if (!allowedExtensions.contains(extension)) {
                throw new IllegalArgumentException("Tipe file tidak diizinkan: " + extension);
            }
        }
    }

    private User getCurrentAuthenticatedUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return userService.getCurrentUser(authentication);
    }
}