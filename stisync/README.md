# STISync - Sistem Manajemen Tugas Kampus

![Build Status](https://img.shields.io/badge/build-passing-brightgreen)
![Java Version](https://img.shields.io/badge/Java-21-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2-green)
![License](https://img.shields.io/badge/license-MIT-blue)

## 📋 Deskripsi Proyek

**STISync** adalah aplikasi backend REST API berbasis Spring Boot yang dirancang untuk memfasilitasi manajemen tugas dan pengumpulan assignment di lingkungan kampus. Sistem ini menghubungkan dosen, mahasiswa, dan admin dalam satu platform terintegrasi.

### 🎯 Fitur Terbaru
Versi terkini menambahkan **manajemen tugas per kelas**, di mana dosen dapat membuat tugas yang terkait dengan kelas tertentu. Mahasiswa hanya dapat melihat dan mengumpulkan tugas untuk kelas yang mereka ikuti, sehingga meningkatkan organisasi dan relevansi konten pembelajaran.

---

## ✨ Fitur Utama

### 1. Manajemen Pengguna
- **Registrasi** pengguna baru (Admin, Dosen, Mahasiswa)
- **Login** dengan autentikasi JWT
- **Profil pengguna**: lihat dan edit data pribadi
- **Ganti password** dengan validasi password lama
- **Hapus akun** (soft delete atau hard delete)

### 2. Manajemen Kelas (Admin)
- **Buat kelas** baru dengan kode dan nama kelas
- **Tambah mahasiswa** ke kelas tertentu
- **Lihat daftar anggota** kelas
- **Hapus mahasiswa** dari kelas

### 3. Manajemen Tugas Per Kelas (FITUR BARU) ⭐
- **Dosen membuat tugas** untuk kelas tertentu dengan field `classId`
- **Upload file instruksi** tugas (PDF, DOCX, dll.)
- **Mahasiswa hanya melihat tugas** untuk kelas yang mereka ikuti
- **Filter tugas berdasarkan kelas** secara otomatis
- **Download instruksi tugas** oleh mahasiswa dan dosen

### 4. Pengumpulan Tugas (Submission)
- **Mahasiswa upload file** submission untuk tugas kelasnya
- **Validasi** bahwa mahasiswa terdaftar di kelas tugas tersebut
- **Track status** submission (submitted, graded)
- **Download submission** oleh dosen

### 5. Penilaian
- **Dosen memberi nilai** (score) untuk submission
- **Feedback** tekstual untuk mahasiswa
- **Update nilai** jika diperlukan

### 6. Autentikasi & Otorisasi
- **JWT-based authentication** dengan token expiration
- **Role-based access control** (ADMIN, DOSEN, MAHASISWA)
- **Secure endpoints** dengan Spring Security

### 7. Dokumentasi API
- **Swagger UI** terintegrasi untuk eksplorasi API
- **Postman Collection** tersedia untuk testing

---

## 🏗️ Arsitektur Sistem

STISync dibangun dengan arsitektur **layered architecture** menggunakan Spring Boot. Aplikasi terdiri dari layer Controller (REST endpoints), Service (business logic), Repository (data access dengan JPA), dan Entity (model database). Autentikasi menggunakan JWT dengan filter custom untuk validasi token. File upload menggunakan sistem penyimpanan lokal dengan naming convention yang unik untuk menghindari konflik.

**Diagram ERD dan Flowchart** tersedia di folder `docs/` untuk referensi lebih detail tentang struktur database dan alur proses bisnis.

---

## 📦 Prasyarat & Requirements

### Software yang Diperlukan
- **Java**: JDK 21 atau lebih tinggi
- **Maven**: 3.9+ (atau gunakan Maven Wrapper `./mvnw`)
- **MySQL**: 8.0+ (rekomendasi 8.0.33)
- **Git**: untuk clone repository

### Environment Variables / Konfigurasi Penting

Berikut adalah konfigurasi penting di `application.properties`:

```properties
# Database Configuration
spring.datasource.url=jdbc:mysql://localhost:3306/stisync_db
spring.datasource.username=root
spring.datasource.password=your_mysql_password

# JPA/Hibernate
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true

# JWT Configuration
jwt.secret=your_jwt_secret_key_min_256_bits
jwt.expiration=86400000

# File Upload Configuration
file.upload-dir=uploads/
spring.servlet.multipart.max-file-size=10MB
spring.servlet.multipart.max-request-size=10MB

# Server Port
server.port=8080
```

## 📁 Struktur Folder Project
```
stisync
├─ stisync
│  ├─ src
│  │  ├─ main
│  │  │  ├─ java
│  │  │  │  └─ com.stisync
│  │  │  │     ├─ config
│  │  │  │     │  └─ OpenApiConfig
│  │  │  │     ├─ controller
│  │  │  │     │  ├─ AuthController
│  │  │  │     │  ├─ KelasController
│  │  │  │     │  ├─ SubmissionController
│  │  │  │     │  ├─ TaskController
│  │  │  │     │  └─ UserController
│  │  │  │     ├─ dto
│  │  │  │     │  ├─ ApiResponse
│  │  │  │     │  ├─ ChangePasswordRequest
│  │  │  │     │  ├─ CreateKelasRequest
│  │  │  │     │  ├─ GradeSubmissionRequest
│  │  │  │     │  ├─ JwtResponse
│  │  │  │     │  ├─ KelasDTO
│  │  │  │     │  ├─ KelasResponse
│  │  │  │     │  ├─ LoginRequest
│  │  │  │     │  ├─ SubmissionDTO
│  │  │  │     │  ├─ TaskDTO
│  │  │  │     │  ├─ TaskRequest
│  │  │  │     │  ├─ TaskResponse
│  │  │  │     │  ├─ UpdateKelasRequest
│  │  │  │     │  ├─ UpdateProfileRequest
│  │  │  │     │  ├─ UserDTO
│  │  │  │     │  └─ UserResponse
│  │  │  │     ├─ entity
│  │  │  │     │  ├─ Kelas
│  │  │  │     │  ├─ KelasMahasiswa
│  │  │  │     │  ├─ Submission
│  │  │  │     │  ├─ Task
│  │  │  │     │  └─ User
│  │  │  │     ├─ repository
│  │  │  │     │  ├─ KelasMahasiswaRepository
│  │  │  │     │  ├─ KelasRepository
│  │  │  │     │  ├─ SubmissionRepository
│  │  │  │     │  ├─ TaskRepository
│  │  │  │     │  └─ UserRepository
│  │  │  │     ├─ security
│  │  │  │     │  ├─ CustomUserDetails
│  │  │  │     │  ├─ CustomUserDetailsService
│  │  │  │     │  ├─ JwtAuthenticationFilter
│  │  │  │     │  ├─ JwtTokenProvider
│  │  │  │     │  └─ SecurityConfig
│  │  │  │     └─ service
│  │  │  │        ├─ KelasService
│  │  │  │        ├─ SubmissionService
│  │  │  │        ├─ TaskService
│  │  │  │        └─ UserService
│  │  │  └─ StisyncApplication
│  │  ├─ resources
│  │  │  ├─ static/
│  │  │  ├─ templates/
│  │  │  └─ application.properties
│  │  └─ test/
├─ target
├─ uploads
│  ├─ instructions/
│  └─ submissions/
├─ pom.xml
└─ README.md

```

---
## 📚 Dokumentasi API

### Swagger UI

Akses dokumentasi interaktif API melalui Swagger UI:
```
http://localhost:8080/swagger-ui/index.html
```


## 🔌 Endpoint API & Contoh Penggunaan

### Ringkasan Endpoint Utama

| Method | Endpoint | Role | Deskripsi |
|--------|----------|------|-----------|
| POST | `/api/auth/register` | Public | Registrasi user baru |
| POST | `/api/auth/login` | Public | Login dan dapatkan JWT token |
| GET | `/api/users/profile` | All | Lihat profil sendiri |
| PUT | `/api/users/profile` | All | Update profil |
| POST | `/api/kelas` | ADMIN | Buat kelas baru |
| POST | `/api/kelas/{classId}/add-student/{studentId}` | ADMIN | Tambah mahasiswa ke kelas |
| GET | `/api/kelas/{classId}/students` | ADMIN | Lihat anggota kelas |
| POST | `/api/tasks` | DOSEN | Buat tugas untuk kelas |
| POST | `/api/tasks/{taskId}/upload` | DOSEN | Upload file instruksi |
| GET | `/api/tasks/available` | MAHASISWA | Lihat tugas kelas sendiri |
| GET | `/api/tasks/{taskId}` | DOSEN, MAHASISWA | Detail tugas |
| GET | `/api/tasks/{taskId}/download` | DOSEN, MAHASISWA | Download instruksi |
| POST | `/api/submissions` | MAHASISWA | Submit tugas |
| GET | `/api/submissions/my-submissions` | MAHASISWA | Lihat submission sendiri |
| GET | `/api/submissions/task/{taskId}` | DOSEN | Lihat semua submission tugas |
| PUT | `/api/submissions/{id}/grade` | DOSEN | Beri nilai & feedback |
| GET | `/api/submissions/{id}/download` | DOSEN | Download file submission |

---

## 📝 Contoh Request & Response Detail

### 1. Registrasi User

**Endpoint:** `POST /api/auth/register`  
**Role:** Public (tidak perlu token)

**Request Body:**
```json
{
  "name": "Dr. Budi Santoso",
  "email": "budi.santoso@university.ac.id",
  "password": "SecurePass123!",
  "role": "DOSEN"
}
```

**Response (201 Created):**
```json
{
  "id": 1,
  "name": "Dr. Budi Santoso",
  "email": "budi.santoso@university.ac.id",
  "role": "DOSEN",
  "message": "User registered successfully"
}
```

---

### 2. Login & Dapatkan Token

**Endpoint:** `POST /api/auth/login`  
**Role:** Public

**Request Body:**
```json
{
  "email": "budi.santoso@university.ac.id",
  "password": "SecurePass123!"
}
```

**Response (200 OK):**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiJidWRpLnNhbnRvc29AdW5pdmVyc2l0eS5hYy5pZCIsInJvbGUiOiJET1NFTiIsImlhdCI6MTYzMjE0MDAwMCwiZXhwIjoxNjMyMjI2NDAwfQ.signature",
  "type": "Bearer",
  "id": 1,
  "email": "budi.santoso@university.ac.id",
  "role": "DOSEN"
}
```

**Catatan:** Simpan `token` untuk digunakan di header `Authorization: Bearer <token>` pada request berikutnya.

---

### 3. Buat Kelas (Admin)

**Endpoint:** `POST /api/kelas`  
**Role:** ADMIN  
**Headers:** `Authorization: Bearer <admin_token>`

**Request Body:**
```json
{
  "kode_kelas": "TI-3A",
  "nama_kelas": "Teknik Informatika 3A",
  "semester": "Ganjil 2024/2025",
  "tahun_ajaran": "2024/2025"
}
```

**Response (201 Created):**
```json
{
  "id": 1,
  "kode_kelas": "TI-3A",
  "nama_kelas": "Teknik Informatika 3A",
  "semester": "Ganjil 2024/2025",
  "tahun_ajaran": "2024/2025",
  "createdAt": "2024-10-25T10:30:00"
}
```

---

### 4. Tambah Mahasiswa ke Kelas (Admin)

**Endpoint:** `POST /api/kelas/{classId}/add-student/{studentId}`  
**Role:** ADMIN  
**Headers:** `Authorization: Bearer <admin_token>`

**Contoh cURL:**
```bash
curl -X POST http://localhost:8080/api/kelas/1/add-student/5 \
  -H "Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
```

**Response (200 OK):**
```json
{
  "message": "Student added to class successfully",
  "classId": 1,
  "studentId": 5,
  "studentName": "Ahmad Rizki"
}
```

---

### 5. ⭐ Buat Tugas untuk Kelas Tertentu (Dosen) - FITUR BARU

**Endpoint:** `POST /api/tasks`  
**Role:** DOSEN  
**Headers:** `Authorization: Bearer <dosen_token>`

**Request Body (JSON):**
```json
{
  "title": "Tugas Akhir Algoritma dan Struktur Data",
  "description": "Implementasi algoritma sorting dan searching menggunakan Java. Mahasiswa diminta membuat program dengan minimal 3 algoritma berbeda dan analisis kompleksitas waktu.",
  "classId": 1,
  "dueDate": "2024-11-15T23:59:59",
  "maxScore": 100
}
```

**Response (201 Created):**
```json
{
  "id": 10,
  "title": "Tugas Akhir Algoritma dan Struktur Data",
  "description": "Implementasi algoritma sorting dan searching menggunakan Java...",
  "classId": 1,
  "className": "Teknik Informatika 3A",
  "dosenId": 1,
  "dosenName": "Dr. Budi Santoso",
  "dueDate": "2024-11-15T23:59:59",
  "maxScore": 100,
  "createdAt": "2024-10-25T14:20:00",
  "hasInstruction": false
}
```

**Penjelasan Penting:**
- Field **`classId`** adalah **WAJIB** dan menentukan kelas mana yang akan menerima tugas ini
- Hanya mahasiswa yang terdaftar di kelas dengan `classId=1` yang dapat melihat dan submit tugas ini
- Dosen yang membuat tugas harus memiliki akses ke kelas tersebut (validasi di backend)

---

### 6. Upload File Instruksi Tugas (Dosen)

**Endpoint:** `POST /api/tasks/{taskId}/upload`  
**Role:** DOSEN  
**Headers:** `Authorization: Bearer <dosen_token>`  
**Content-Type:** `multipart/form-data`

**Contoh cURL:**
```bash
curl -X POST http://localhost:8080/api/tasks/10/upload \
  -H "Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..." \
  -F "file=@/path/to/Instruksi_Tugas_Algoritma.pdf"
```

**Response (200 OK):**
```json
{
  "message": "Instruction file uploaded successfully",
  "taskId": 10,
  "fileName": "instruction_10_a3f5c8d9-4e2a-4b3f-9c1d-7e8f9a0b1c2d.pdf",
  "filePath": "uploads/instructions/instruction_10_a3f5c8d9-4e2a-4b3f-9c1d-7e8f9a0b1c2d.pdf",
  "fileSize": 245760
}
```

---

### 7. Mahasiswa Melihat Tugas Kelasnya

**Endpoint:** `GET /api/tasks/available`  
**Role:** MAHASISWA  
**Headers:** `Authorization: Bearer <mahasiswa_token>`

**Contoh cURL:**
```bash
curl -X GET http://localhost:8080/api/tasks/available \
  -H "Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
```

**Response (200 OK):**
```json
[
  {
    "id": 10,
    "title": "Tugas Akhir Algoritma dan Struktur Data",
    "description": "Implementasi algoritma sorting dan searching...",
    "classId": 1,
    "className": "Teknik Informatika 3A",
    "dosenName": "Dr. Budi Santoso",
    "dueDate": "2024-11-15T23:59:59",
    "maxScore": 100,
    "hasInstruction": true,
    "isSubmitted": false,
    "daysRemaining": 21
  },
  {
    "id": 11,
    "title": "Project Basis Data Lanjutan",
    "description": "Rancang dan implementasi database untuk sistem e-commerce...",
    "classId": 1,
    "className": "Teknik Informatika 3A",
    "dosenName": "Dr. Siti Nurhaliza",
    "dueDate": "2024-11-20T23:59:59",
    "maxScore": 100,
    "hasInstruction": true,
    "isSubmitted": false,
    "daysRemaining": 26
  }
]
```

**Penjelasan:**
- Mahasiswa **hanya melihat tugas** dari kelas yang mereka ikuti (contoh: kelas TI-3A dengan `classId=1`)
- Field `isSubmitted` menunjukkan apakah mahasiswa sudah submit tugas tersebut
- Field `daysRemaining` membantu mahasiswa melihat deadline

---

### 8. Download Instruksi Tugas

**Endpoint:** `GET /api/tasks/{taskId}/download`  
**Role:** DOSEN, MAHASISWA  
**Headers:** `Authorization: Bearer <token>`

**Contoh cURL:**
```bash
curl -X GET http://localhost:8080/api/tasks/10/download \
  -H "Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..." \
  --output Instruksi_Tugas.pdf
```

**Response:** Binary file (PDF/DOCX/ZIP)

---

### 9. Submit Tugas (Mahasiswa)

**Endpoint:** `POST /api/submissions`  
**Role:** MAHASISWA  
**Headers:** `Authorization: Bearer <mahasiswa_token>`  
**Content-Type:** `multipart/form-data`

**Form Data:**
- `taskId`: 10
- `file`: [File submission]
- `notes`: "Saya sudah mengimplementasikan 5 algoritma sorting" (opsional)

**Contoh cURL:**
```bash
curl -X POST http://localhost:8080/api/submissions \
  -H "Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..." \
  -F "taskId=10" \
  -F "file=@/path/to/Submission_AhmadRizki_Algoritma.zip" \
  -F "notes=Saya sudah mengimplementasikan 5 algoritma sorting"
```

**Response (201 Created):**
```json
{
  "id": 45,
  "taskId": 10,
  "taskTitle": "Tugas Akhir Algoritma dan Struktur Data",
  "studentId": 5,
  "studentName": "Ahmad Rizki",
  "fileName": "submission_10_5_f7a9b2c4-3d1e-4f5a-8b6c-9e0d1f2a3b4c.zip",
  "notes": "Saya sudah mengimplementasikan 5 algoritma sorting",
  "submittedAt": "2024-10-25T16:45:00",
  "status": "SUBMITTED",
  "score": null,
  "feedback": null
}
```

**Validasi:**
- Mahasiswa harus terdaftar di kelas yang memiliki tugas dengan `taskId=10`
- Jika tidak terdaftar, akan mendapat error 403 Forbidden

---

### 10. Beri Nilai & Feedback (Dosen)

**Endpoint:** `PUT /api/submissions/{id}/grade`  
**Role:** DOSEN  
**Headers:** `Authorization: Bearer <dosen_token>`

**Request Body:**
```json
{
  "score": 95,
  "feedback": "Implementasi sangat baik! Algoritma quicksort dan merge sort sudah optimal. Analisis kompleksitas waktu juga akurat. Namun, dokumentasi kode bisa lebih detail."
}
```

**Response (200 OK):**
```json
{
  "id": 45,
  "taskId": 10,
  "studentId": 5,
  "studentName": "Ahmad Rizki",
  "score": 95,
  "feedback": "Implementasi sangat baik! Algoritma quicksort dan merge sort sudah optimal...",
  "status": "GRADED",
  "gradedAt": "2024-10-26T09:30:00",
  "gradedBy": "Dr. Budi Santoso"
}
```

---

### 11. Download File Submission (Dosen)

**Endpoint:** `GET /api/submissions/{id}/download`  
**Role:** DOSEN  
**Headers:** `Authorization: Bearer <dosen_token>`

**Contoh cURL:**
```bash
curl -X GET http://localhost:8080/api/submissions/45/download \
  -H "Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..." \
  --output Submission_AhmadRizki.zip
```

**Response:** Binary file (ZIP/PDF/DOCX)

---

## 🔐 Petunjuk Otorisasi & Penggunaan Token

### Cara Mendapatkan Token

1. **Login** menggunakan endpoint `POST /api/auth/login`
2. Simpan **token** dari response (field `token`)
3. Gunakan token di **setiap request** yang memerlukan autentikasi

### Cara Menggunakan Token

**Di cURL:**
```bash
curl -X GET http://localhost:8080/api/tasks/available \
  -H "Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiJtYWhhc2lzd2ExQGVtYWlsLmNvbSIsInJvbGUiOiJNQUhBU0lTV0EiLCJpYXQiOjE2MzIxNDAwMDAsImV4cCI6MTYzMjIyNjQwMH0.signature"
```

**Di Postman:**
1. Buka tab **Authorization**
2. Pilih type: **Bearer Token**
3. Paste token di field **Token**

**Di Code (JavaScript/Fetch):**
```javascript
fetch('http://localhost:8080/api/tasks/available', {
  method: 'GET',
  headers: {
    'Authorization': 'Bearer ' + token,
    'Content-Type': 'application/json'
  }
})
```

### Token Expiration

Token JWT memiliki masa berlaku (default: 24 jam). Jika token expired, Anda akan mendapat response:

```json
{
  "error": "Unauthorized",
  "message": "JWT token has expired",
  "status": 401
}
```

**Solusi:** Login ulang untuk mendapatkan token baru.

---

## 📂 File Upload & Storage

### Lokasi Penyimpanan

File disimpan di direktori `uploads/` dengan struktur:

```
uploads/
├── instructions/          # File instruksi tugas dari dosen
│   ├── instruction_10_a3f5c8d9-4e2a-4b3f-9c1d-7e8f9a0b1c2d.pdf
│   └── instruction_11_b4g6d9e0-5f3b-4c4g-0d2e-8f9g0h1i2j3k.docx
│
└── submissions/           # File submission dari mahasiswa
    ├── submission_10_5_f7a9b2c4-3d1e-4f5a-8b6c-9e0d1f2a3b4c.zip
    └── submission_11_5_g8b0c3d5-4e2f-5g6b-9c7d-0f1g2h3i4j5k.pdf
```

### Format Penamaan File

**Instruksi Tugas:**
```
instruction_<taskId>_<uuid>.<extension>
```
Contoh: `instruction_10_a3f5c8d9-4e2a-4b3f-9c1d-7e8f9a0b1c2d.pdf`

**Submission Mahasiswa:**
```
submission_<taskId>_<studentId>_<uuid>.<extension>
```
Contoh: `submission_10_5_f7a9b2c4-3d1e-4f5a-8b6c-9e0d1f2a3b4c.zip`

### Konfigurasi Batas Ukuran File

Di `application.properties`:

```properties
# Max file size: 10MB
spring.servlet.multipart.max-file-size=10MB
spring.servlet.multipart.max-request-size=10MB
```

**Format file yang didukung:**
- **Instruksi:** PDF, DOCX, PPTX, TXT, ZIP
- **Submission:** ZIP, PDF, DOCX, JAVA, PY, TXT (sesuai kebutuhan)

---

---

## 🧪 Testing & Quality Assurance

### Urutan Pengujian Manual

Berikut adalah skenario pengujian end-to-end untuk fitur baru:

#### Step 1: Registrasi & Login
1. **Registrasi Admin**: `POST /api/auth/register` (role: ADMIN)
2. **Registrasi Dosen**: `POST /api/auth/register` (role: DOSEN)
3. **Registrasi Mahasiswa** (2-3 users): `POST /api/auth/register` (role: MAHASISWA)
4. **Login** masing-masing user dan simpan token

#### Step 2: Setup Kelas (Admin)
1. **Buat kelas**: `POST /api/kelas` (contoh: TI-3A)
2. **Tambah mahasiswa ke kelas**: `POST /api/kelas/1/add-student/5`
3. **Verifikasi anggota**: `GET /api/kelas/1/students`

#### Step 3: Dosen Membuat Tugas untuk Kelas
1. **Buat tugas** dengan `classId`: `POST /api/tasks`
2. **Upload instruksi**: `POST /api/tasks/10/upload`
3. **Verifikasi tugas**: `GET /api/tasks/10`

#### Step 4: Mahasiswa Submit Tugas
1. **Login sebagai mahasiswa** (yang terdaftar di kelas)
2. **Lihat tugas tersedia**: `GET /api/tasks/available` (harus muncul task dari kelasnya)
3. **Download instruksi**: `GET /api/tasks/10/download`
4. **Submit tugas**: `POST /api/submissions`
5. **Cek status submission**: `GET /api/submissions/my-submissions`

#### Step 5: Dosen Beri Nilai
1. **Login sebagai dosen**
2. **Lihat semua submission**: `GET /api/submissions/task/10`
3. **Download submission**: `GET /api/submissions/45/download`
4. **Beri nilai**: `PUT /api/submissions/45/grade`

### Test Cases Penting

| Test Case | Expected Result |
|-----------|-----------------|
| Mahasiswa tidak terdaftar di kelas mencoba lihat tugas kelas tersebut | 403 Forbidden atau tugas tidak muncul di list |
| Mahasiswa submit tugas tanpa terdaftar di kelas | 403 Forbidden |
| Dosen upload instruksi untuk tugas yang bukan miliknya | 403 Forbidden |
| Submit file lebih dari 10MB | 413 Payload Too Large |
| Token expired | 401 Unauthorized |
| Duplicate submission untuk task yang sama | 409 Conflict atau update submission sebelumnya |

### Testing dengan Postman

1. Import collection dari `docs/STISync_Postman_Collection.json`
2. Setup environment variables:
    - `base_url`: `http://localhost:8080`
    - `admin_token`: (isi setelah login admin)
    - `dosen_token`: (isi setelah login dosen)
    - `mahasiswa_token`: (isi setelah login mahasiswa)
3. Jalankan collection dengan **Collection Runner** untuk automated testing


---

## 👨‍💻 Authors & Contact

**STISync Development**

- **Project Lead:** Maulidia Destariani
- **Backend Developer:** Maulidia Destariani
- **Email:** 222313201@stis.ac.id
- **GitHub:** [@maulidstr](https://github.com/maulidstr)


## 📖 Dokumentasi Tambahan

- **API Documentation (Swagger):** [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)

## 🎯 Roadmap & Future Features
- [ ] **Notifikasi Email** untuk deadline tugas
- [ ] **Notifikasi Real-time** dengan WebSocket
- [ ] **Dashboard Analytics** untuk dosen (statistik nilai, submission rate)
- [ ] **Plagiarism Checker** untuk submission code
- [ ] **Export Nilai** ke Excel/PDF
- [ ] **Mobile App** (React Native)
- [ ] **Integration** dengan LMS eksternal (Moodle, Google Classroom)

---

## ⭐ Acknowledgments

Terima kasih kepada:
- **Spring Framework Team** untuk framework yang luar biasa
- **Dosen pembimbing** yang telah memberikan bimbingan

---