# Tugas Pemrograman Perangkat Bergerak: Aplikasi CRUD Mahasiswa

**Mata Kuliah:** Pemrograman Perangkat Bergerak  
**Program Studi:** Teknik Informatika / Sistem Informasi  
**Identitas Mahasiswa:**
- **Nama:** [NAMA_MAHASISWA]
- **NIM:** [NIM_MAHASISWA]
- **Kelas:** [KELAS_MAHASISWA]

---

## 1. Deskripsi Aplikasi & Tujuan Pembelajaran

Aplikasi **CRUD Data Mahasiswa** ini dibuat untuk memenuhi tugas mata kuliah Pemrograman Perangkat Bergerak. Aplikasi ini menyediakan fungsionalitas manajemen data mahasiswa secara realtime melalui REST API (MockAPI) dengan operasi Create, Read, Update, dan Delete (CRUD).

### Tujuan Pembelajaran:
1. **JSON Parsing & Serialisasi:** Memahami penggunaan library **Retrofit2** dan **Gson** untuk melakukan deserialisasi data JSON dari server menjadi objek Data Class Kotlin.
2. **Asynchronous Request dengan Kotlin Coroutines & Retrofit:** Mengimplementasikan pemanggilan API secara asinkron tanpa memblokir Main Thread UI menggunakan `suspend fun` dan `viewModelScope.launch(Dispatchers.IO)`.
3. **Data Display & UI State Management dengan Jetpack Compose:** Mengelola 3 UI States utama (*Loading*, *Success*, *Error*) menggunakan konsep Declarative UI dengan Material 3 di Jetpack Compose.
4. **Integrasi Media & Network Image Loading:** Memuat foto profil mahasiswa secara dinamis dari URL menggunakan library **Coil Compose**.

---

## 2. Arsitektur Aplikasi & Alur Data

Aplikasi ini menggunakan pola arsitektur **MVVM (Model-View-ViewModel)** dengan pemisahan concern yang jelas:

```
[ MockAPI Endpoint ]
        ▲
        │ (HTTP / JSON Response)
        ▼
[ ApiService / ApiClient ]  <-- Retrofit2 & OkHttp Logging Interceptor
        │
        ▼ (Deserialization via Gson)
[ Mahasiswa Data Model ]
        │
        ▼ (Coroutines Dispatchers.IO)
[ MahasiswaViewModel ]      <-- Asynchronous State Management (isLoading, listMahasiswa, errorMessage)
        │
        ▼ (Recomposition / State Flow)
[ Jetpack Compose UI ]      <-- Material 3 Form & LazyColumn Card Display
```

### Alur Kerja Data:
1. **Network Request:** Interaksi user pada UI memicu fungsi ViewModel yang meluncurkan Coroutine di thread `Dispatchers.IO`.
2. **Gson Deserialization:** Retrofit memproses HTTP Request ke MockAPI dan mengubah payload JSON menjadi objek Kotlin `Mahasiswa`.
3. **UI Dispatching:** State ViewModel (`isLoading`, `listMahasiswa`, `errorMessage`) secara otomatis diperbarui dan memicu rekomposisi (recomposition) pada Jetpack Compose UI.
4. **Rendering UI:** Composable `MahasiswaScreen` memuat UI sesuai state yang aktif (CircularProgressIndicator saat Loading, Card Error + Tombol Coba Lagi saat Error, atau LazyColumn saat Success).

---

## 3. Struktur Folder & Fungsi File Utama

```
tugas13_PPB/
├── app/
│   ├── src/main/
│   │   ├── AndroidManifest.xml          # Mengaktifkan izin INTERNET
│   │   └── java/com/example/tugas13_ppb/
│   │       ├── MainActivity.kt          # Antarmuka Pengguna (Compose M3, Form & List)
│   │       ├── network/
│   │       │   ├── MahasiswaModel.kt    # Data Class Mahasiswa & SerializedName JSON
│   │       │   ├── ApiService.kt        # Retrofit Suspend Interface untuk CRUD
│   │       │   └── ApiClient.kt         # Builder Retrofit, OkHttp Logging & Base URL
│   │       └── viewmodel/
│   │           └── MahasiswaViewModel.kt# State Management & Asynchronous Network Calls
├── gradle/
│   └── libs.versions.toml               # Dependency Version Catalog
├── build.gradle.kts                     # Konfigurasi Gradle Module App
└── README.md                            # Laporan & Dokumentasi Tugas
```

### Penjelasan File Utama:
- **`MahasiswaModel.kt`**: Mendefinisikan struktur data `Mahasiswa` (`id`, `nama`, `nim`, `prodi`, `foto`, `semester`) menggunakan `@SerializedName("name")` untuk pemetaan JSON yang aman.
- **`ApiService.kt`**: Interface yang berisi definisi *endpoint* REST API menggunakan annotation Retrofit (`@GET`, `@POST`, `@PUT`, `@DELETE`) dengan `suspend fun`.
- **`ApiClient.kt`**: Singleton object penyedia instance Retrofit yang telah dikonfigurasi dengan `GsonConverterFactory` dan `HttpLoggingInterceptor` (Level.BODY) serta `BASE_URL` MockAPI.
- **`MahasiswaViewModel.kt`**: ViewModel yang menangani logika bisnis asinkron menggunakan Coroutines, memanipulasi state UI (`isLoading`, `listMahasiswa`, `errorMessage`), dan memanggil API CRUD.
- **`MainActivity.kt`**: Entry point aplikasi yang memuat tampilan utama Jetpack Compose Material 3, terdiri dari Form Input (Tambah/Edit) dan Daftar Mahasiswa (`LazyColumn` dengan `AsyncImage` Coil).

---

## 4. Cara Menjalankan Proyek

1. **Clone / Buka Proyek:**
   Buka folder proyek ini menggunakan **Android Studio (Ladybug / Jellyfish / Studio terbaru)**.

2. **Konfigurasi MockAPI:**
   - Buat akun gratis di [MockAPI.io](https://mockapi.io/).
   - Buat project baru dan tambahkan resource dengan nama `mahasiswa`.
   - Buka file [`ApiClient.kt`](app/src/main/java/com/example/tugas13_ppb/network/ApiClient.kt) dan ganti nilai `BASE_URL` sesuai dengan URL MockAPI Anda:
     ```kotlin
     private const val BASE_URL = "https://<YOUR_MOCKAPI_ID>.mockapi.io/"
     ```

3. **Build & Sync Gradle:**
   Jalankan Sync Gradle untuk mengunduh seluruh dependency yang diperlukan (Retrofit, Gson, OkHttp, Coil, ViewModel Compose).

4. **Jalankan Aplikasi:**
   Pilih Emulator Android (API level 24+) atau Perangkat Fisik (dengan koneksi Internet aktif), lalu tekan tombol **Run (Shift + F10)**.

---

## 5. Hasil Uji Coba (Screenshot)

*Berikut adalah dokumentasi hasil uji coba antarmuka aplikasi pada berbagai skenario state:*

| Skenario UI State | Screenshot | Deskripsi Singkat |
| :--- | :---: | :--- |
| **Loading State** | `![Loading State](docs/screenshots/01_loading_state.png)` | Tampilan `CircularProgressIndicator` di tengah layar saat data sedang dimuat dari server. |
| **Tampilan Data (GET)** | `![GET Success](docs/screenshots/02_get_success.png)` | Daftar mahasiswa yang berhasil didapatkan dari API dan ditampilkan menggunakan `LazyColumn` & `AsyncImage`. |
| **Tambah Data (POST)** | `![POST Mahasiswa](docs/screenshots/03_post_data.png)` | Pengisian form input bagian atas untuk menambahkan mahasiswa baru ke server. |
| **Edit Data (PUT)** | `![PUT Mahasiswa](docs/screenshots/04_put_data.png)` | Mode edit yang mengisi otomatis field form dan memperbarui data mahasiswa terpilih di server. |
| **Hapus Data (DELETE)** | `![DELETE Mahasiswa](docs/screenshots/05_delete_data.png)` | Menghapus item data mahasiswa dari server melalui tombol Hapus pada Card. |
| **Error State** | `![Error State](docs/screenshots/06_error_state.png)` | Penanganan pesan error (misal jaringan terputus) disertai tombol **Coba Lagi** untuk retry request. |

---
*Dibuat untuk tugas mata kuliah Pemrograman Perangkat Bergerak.*
