package com.stisync.repository;

import com.stisync.entity.Task;
import com.stisync.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import com.stisync.entity.Kelas;
import java.util.Optional;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {
    List<Task> findByKelasIn(List<Kelas> kelasList);
    List<Task> findByKelas(Kelas kelas);
    List<Task> findByCreatedBy(User createdBy);
    List<Task> findByCreatedById(Long createdById);
    List<Task> findBySubject(String subject);
    List<Task> findByDeadlineAfter(LocalDateTime dateTime);
    List<Task> findByDeadlineBefore(LocalDateTime dateTime);
    Optional<Task> findByInstructionFileName(String instructionFileName);

}