package com.stisync.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CreateKelasRequest {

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