package com.stisync.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateKelasRequest {

    @NotBlank(message = "Nama kelas tidak boleh kosong")
    private String namaKelas;

    @NotBlank(message = "Kode kelas tidak boleh kosong")
    private String kode;

    private String deskripsi;

    @NotBlank(message = "Tahun ajaran tidak boleh kosong")
    private String tahunAjaran;

    @NotBlank(message = "Semester tidak boleh kosong")
    private String semester;
}

