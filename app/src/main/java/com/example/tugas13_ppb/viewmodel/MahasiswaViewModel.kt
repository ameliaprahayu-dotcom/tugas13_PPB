package com.example.tugas13_ppb.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tugas13_ppb.network.ApiClient
import com.example.tugas13_ppb.network.Mahasiswa
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.net.UnknownHostException

class MahasiswaViewModel : ViewModel() {

    var isLoading by mutableStateOf(false)
        private set

    var listMahasiswa by mutableStateOf<List<Mahasiswa>>(emptyList())
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    init {
        fetchMahasiswa()
    }

    fun fetchMahasiswa() {
        viewModelScope.launch(Dispatchers.IO) {
            isLoading = true
            errorMessage = null
            try {
                val response = ApiClient.apiService.getAllMahasiswa()
                if (response.isSuccessful) {
                    listMahasiswa = response.body() ?: emptyList()
                } else {
                    errorMessage = "Error Code ${response.code()}: ${response.message()}"
                }
            } catch (e: UnknownHostException) {
                errorMessage = "Tidak ada koneksi internet (UnknownHostException). Silakan periksa jaringan Anda."
            } catch (e: Exception) {
                errorMessage = "Terjadi kesalahan: ${e.localizedMessage ?: "Unknown Error"}"
            } finally {
                isLoading = false
            }
        }
    }

    fun simpanMahasiswaBaru(mahasiswa: Mahasiswa, onSuccess: () -> Unit = {}) {
        viewModelScope.launch(Dispatchers.IO) {
            isLoading = true
            errorMessage = null
            try {
                val response = ApiClient.apiService.tambahMahasiswa(mahasiswa)
                if (response.isSuccessful) {
                    fetchMahasiswa()
                    onSuccess()
                } else {
                    errorMessage = "Gagal menambah data (HTTP ${response.code()}): ${response.message()}"
                    isLoading = false
                }
            } catch (e: UnknownHostException) {
                errorMessage = "Tidak ada koneksi internet (UnknownHostException)."
                isLoading = false
            } catch (e: Exception) {
                errorMessage = "Gagal menambah data: ${e.localizedMessage ?: "Unknown Error"}"
                isLoading = false
            }
        }
    }

    fun updateMahasiswa(id: String, mahasiswa: Mahasiswa, onSuccess: () -> Unit = {}) {
        viewModelScope.launch(Dispatchers.IO) {
            isLoading = true
            errorMessage = null
            try {
                val response = ApiClient.apiService.updateMahasiswa(id, mahasiswa)
                if (response.isSuccessful) {
                    fetchMahasiswa()
                    onSuccess()
                } else {
                    errorMessage = "Gagal memperbarui data (HTTP ${response.code()}): ${response.message()}"
                    isLoading = false
                }
            } catch (e: UnknownHostException) {
                errorMessage = "Tidak ada koneksi internet (UnknownHostException)."
                isLoading = false
            } catch (e: Exception) {
                errorMessage = "Gagal memperbarui data: ${e.localizedMessage ?: "Unknown Error"}"
                isLoading = false
            }
        }
    }

    fun hapusMahasiswa(id: String) {
        viewModelScope.launch(Dispatchers.IO) {
            isLoading = true
            errorMessage = null
            try {
                val response = ApiClient.apiService.hapusMahasiswa(id)
                if (response.isSuccessful) {
                    fetchMahasiswa()
                } else {
                    errorMessage = "Gagal menghapus data (HTTP ${response.code()}): ${response.message()}"
                    isLoading = false
                }
            } catch (e: UnknownHostException) {
                errorMessage = "Tidak ada koneksi internet (UnknownHostException)."
                isLoading = false
            } catch (e: Exception) {
                errorMessage = "Gagal menghapus data: ${e.localizedMessage ?: "Unknown Error"}"
                isLoading = false
            }
        }
    }
}
