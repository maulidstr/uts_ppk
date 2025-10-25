package com.stisync.repository;

import com.stisync.entity.Submission;
import com.stisync.entity.Task;
import com.stisync.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

@Repository
public interface SubmissionRepository extends JpaRepository<Submission, Long> {
    List<Submission> findByStudent(User student);

    @Query("SELECT s FROM Submission s WHERE s.task.id = :taskId")
    List<Submission> findByTaskId(@Param("taskId") Long taskId);
    List<Submission> findByStudentId(Long studentId);
    Optional<Submission> findByTaskAndStudent(Task task, User student);
    Boolean existsByTaskIdAndStudentId(Long taskId, Long studentId);
    Optional<Submission> findByFilePath(String filePath);
    Optional<Submission> findByFileName(String fileName);

}