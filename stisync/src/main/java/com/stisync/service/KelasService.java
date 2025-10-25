package com.stisync.service;

import com.stisync.dto.CreateKelasRequest;
import com.stisync.dto.KelasResponse;
import com.stisync.dto.UserResponse;
import com.stisync.entity.Kelas;
import com.stisync.entity.User;
import com.stisync.entity.KelasMahasiswa;
import com.stisync.repository.KelasRepository;
import com.stisync.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class KelasService {

    private final KelasRepository kelasRepository;
    private final UserRepository userRepository;

    @Transactional
    public KelasResponse createKelas(CreateKelasRequest request) {
        if (kelasRepository.existsByKode(request.getKode())) {
            throw new RuntimeException("Kode kelas sudah digunakan");
        }

        Kelas kelas = new Kelas();
        kelas.setNamaKelas(request.getNamaKelas());
        kelas.setKode(request.getKode());
        kelas.setDeskripsi(request.getDeskripsi());
        kelas.setTahunAjaran(request.getTahunAjaran());
        kelas.setSemester(request.getSemester());

        Kelas savedKelas = kelasRepository.save(kelas);
        return KelasResponse.fromEntity(savedKelas);
    }

    @Transactional(readOnly = true)
    public List<KelasResponse> getAllKelas() {
        return kelasRepository.findAll().stream()
                .map(KelasResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public KelasResponse getKelasById(Long id) {
        Kelas kelas = kelasRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Kelas tidak ditemukan"));
        return KelasResponse.fromEntity(kelas);
    }

    @Transactional
    public KelasResponse addMahasiswaToKelas(Long kelasId, Long mahasiswaId) {
        Kelas kelas = kelasRepository.findById(kelasId)
                .orElseThrow(() -> new RuntimeException("Kelas tidak ditemukan"));
        User mahasiswa = userRepository.findById(mahasiswaId)
                .orElseThrow(() -> new RuntimeException("Mahasiswa tidak ditemukan"));

        if (!"MAHASISWA".equalsIgnoreCase(mahasiswa.getRole())) {
            throw new RuntimeException("User ini bukan mahasiswa");
        }
        boolean sudahTerdaftar = kelas.getKelasMahasiswas().stream()
                .anyMatch(km -> km.getMahasiswa().getId().equals(mahasiswaId));

        if (sudahTerdaftar) {
            throw new RuntimeException("Mahasiswa sudah terdaftar di kelas ini");
        }
        KelasMahasiswa km = new KelasMahasiswa();
        km.setKelas(kelas);
        km.setMahasiswa(mahasiswa);
        kelas.getKelasMahasiswas().add(km);
        kelasRepository.save(kelas);

        return KelasResponse.fromEntity(kelas);
    }


    @Transactional(readOnly = true)
    public List<UserResponse> getMahasiswaInKelas(Long kelasId) {
        Kelas kelas = kelasRepository.findById(kelasId)
                .orElseThrow(() -> new RuntimeException("Kelas tidak ditemukan"));

        return kelas.getKelasMahasiswas().stream()
                .map(km -> km.getMahasiswa())
                .map(UserResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Transactional
    public void deleteKelas(Long id) {
        Kelas kelas = kelasRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Kelas tidak ditemukan"));

        kelas.getKelasMahasiswas().clear();
        kelasRepository.delete(kelas);
    }


    @Transactional
    public KelasResponse updateKelas(Long id, CreateKelasRequest request) {
        Kelas kelas = kelasRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Kelas tidak ditemukan"));
        if (!kelas.getKode().equals(request.getKode()) &&
                kelasRepository.existsByKode(request.getKode())) {
            throw new RuntimeException("Kode kelas sudah digunakan");
        }

        kelas.setNamaKelas(request.getNamaKelas());
        kelas.setKode(request.getKode());
        kelas.setDeskripsi(request.getDeskripsi());
        kelas.setTahunAjaran(request.getTahunAjaran());
        kelas.setSemester(request.getSemester());

        Kelas savedKelas = kelasRepository.save(kelas);
        return KelasResponse.fromEntity(savedKelas);
    }
}