package com.stisync.repository;

import com.stisync.entity.Kelas;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface KelasRepository extends JpaRepository<Kelas, Long> {
    Optional<Kelas> findByKode(String kode);
    boolean existsByKode(String kode);

}