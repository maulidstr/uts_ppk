package com.stisync.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.Builder;

/**
 * DTO untuk entity Kelas
 * Digunakan untuk merespons API tanpa men-serialize entity langsung
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class KelasDTO {
    private Long id;
    private String namaKelas;
    private String kode;
    private String deskripsi;
    private String tahunAjaran;
    private String semester;
}
