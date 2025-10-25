package com.stisync.dto;

import com.stisync.entity.Kelas;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class KelasResponse {
    private Long id;
    private String namaKelas;
    private String kode;
    private String deskripsi;
    private String tahunAjaran;
    private String semester;
    private Integer jumlahMahasiswa;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static KelasResponse fromEntity(Kelas kelas) {
        KelasResponse response = new KelasResponse();
        response.setId(kelas.getId());
        response.setNamaKelas(kelas.getNamaKelas());
        response.setKode(kelas.getKode());
        response.setDeskripsi(kelas.getDeskripsi());
        response.setTahunAjaran(kelas.getTahunAjaran());
        response.setSemester(kelas.getSemester());

        if (kelas.getKelasMahasiswas() != null) {
            response.setJumlahMahasiswa(kelas.getKelasMahasiswas().size());
        } else {
            response.setJumlahMahasiswa(0);
        }

        response.setCreatedAt(kelas.getCreatedAt());
        response.setUpdatedAt(kelas.getUpdatedAt());

        return response;
    }
}
