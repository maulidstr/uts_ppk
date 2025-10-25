package com.stisync.repository;

import com.stisync.entity.KelasMahasiswa;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface KelasMahasiswaRepository extends JpaRepository<KelasMahasiswa, Long> {
}
