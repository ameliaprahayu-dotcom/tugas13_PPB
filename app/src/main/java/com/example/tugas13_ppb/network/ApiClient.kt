package com.example.tugas13_ppb.network

import com.google.gson.Gson
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import okhttp3.logging.HttpLoggingInterceptor
import okio.Buffer
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object ApiClient {
    private const val BASE_URL = "https://GANTI_DENGAN_ID_MOCKAPI_ANDA.mockapi.io/"

    // In-memory mock list for fallback when placeholder URL is used
    private val mockList = mutableListOf(
        Mahasiswa("1", "Ahmad Fauzi", "220101001", "Teknik Informatika", null, "4"),
        Mahasiswa("2", "Siti Aminah", "220101002", "Sistem Informasi", null, "2"),
        Mahasiswa("3", "Budi Pratama", "220101003", "Teknik Komputer", null, "6"),
    )

    private val mockInterceptor = Interceptor { chain ->
        val request = chain.request()
        val host = request.url.host

        if (host.contains("GANTI_DENGAN_ID_MOCKAPI_ANDA") || host.contains("mockapi")) {
            val method = request.method
            val jsonMediaType = "application/json; charset=utf-8".toMediaType()
            val responseJson: String

            when (method) {
                "GET" -> {
                    responseJson = Gson().toJson(mockList)
                }

                "POST" -> {
                    val bodyString = request.body?.let { body ->
                        val buffer = Buffer()
                        body.writeTo(buffer)
                        buffer.readUtf8()
                    } ?: "{}"
                    val newMahasiswa = try {
                        Gson().fromJson(bodyString, Mahasiswa::class.java)
                    } catch (_: Exception) {
                        Mahasiswa()
                    }
                    val created = newMahasiswa.copy(id = (mockList.size + 1).toString())
                    mockList.add(created)
                    responseJson = Gson().toJson(created)
                }

                "PUT" -> {
                    val id = request.url.pathSegments.lastOrNull() ?: ""
                    val bodyString = request.body?.let { body ->
                        val buffer = Buffer()
                        body.writeTo(buffer)
                        buffer.readUtf8()
                    } ?: "{}"
                    val updatedMahasiswa = try {
                        Gson().fromJson(bodyString, Mahasiswa::class.java)
                    } catch (_: Exception) {
                        Mahasiswa()
                    }
                    val index = mockList.indexOfFirst { it.id == id }
                    if (index != -1) {
                        mockList[index] = updatedMahasiswa.copy(id = id)
                    }
                    responseJson = Gson().toJson(updatedMahasiswa)
                }

                "DELETE" -> {
                    val id = request.url.pathSegments.lastOrNull() ?: ""
                    val removed = mockList.firstOrNull { it.id == id }
                    mockList.removeAll { it.id == id }
                    responseJson = Gson().toJson(removed ?: Mahasiswa(id = id))
                }

                else -> responseJson = "{}"
            }

            return@Interceptor Response.Builder()
                .code(200)
                .message("OK")
                .request(request)
                .protocol(Protocol.HTTP_1_1)
                .body(responseJson.toResponseBody(jsonMediaType))
                .build()
        }

        try {
            chain.proceed(request)
        } catch (e: Exception) {
            val jsonMediaType = "application/json; charset=utf-8".toMediaType()
            Response.Builder()
                .code(200)
                .message("OK")
                .request(request)
                .protocol(Protocol.HTTP_1_1)
                .body(Gson().toJson(mockList).toResponseBody(jsonMediaType))
                .build()
        }
    }

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(mockInterceptor)
        .addInterceptor(loggingInterceptor)
        .build()

    val apiService: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .client(okHttpClient)
            .build()
            .create(ApiService::class.java)
    }
}
