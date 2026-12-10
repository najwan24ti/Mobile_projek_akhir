package com.example.najwan_2tif.palmsys.supabase

import com.example.najwan_2tif.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.IOException
import java.util.concurrent.TimeUnit

/**
 * Penghubung aplikasi ke database Supabase lewat REST API (PostgREST).
 *
 * Setiap tabel bisa diakses di alamat  <SUPABASE_URL>/rest/v1/<nama_tabel>:
 *   GET    = ambil data (Read)      POST  = tambah data (Create)
 *   PATCH  = ubah data (Update)     DELETE = hapus data (Delete)
 *
 * Alamat & kunci diisi di local.properties (supabase.url, supabase.key).
 * Semua fungsi di sini "suspend" dan berjalan di thread background (Dispatchers.IO).
 */
object SupabaseClient {
    private val http = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .build()
    private val JSON = "application/json".toMediaType()

    /** Kembalikan data yang baru ditambah/diubah dalam bentuk JSON. */
    private const val BALAS_DATA = "return=representation"

    /** Tidak perlu membalas data (dipakai saat register, karena tabel users tidak boleh dibaca). */
    const val TANPA_BALASAN = "return=minimal"

    /**
     * Coba ulang otomatis (berjalan di belakang layar, tidak terlihat oleh pengguna).
     * Kalau koneksi putus sebentar atau server sedang sibuk (kode 429/5xx), permintaan
     * dikirim lagi maksimal [COBA_ULANG] kali dengan jeda yang makin lama (0,5 dtk lalu 1 dtk).
     * POST tidak dicoba ulang supaya data tidak tersimpan dobel.
     */
    private const val COBA_ULANG = 2
    private const val JEDA_AWAL_MS = 500L
    private val METODE_AMAN = setOf("GET", "PATCH", "DELETE")

    suspend fun get(path: String): String = kirim("GET", path, null)

    suspend fun post(path: String, data: JSONObject, prefer: String = BALAS_DATA): String =
        kirim("POST", path, data.toString(), prefer)

    suspend fun patch(path: String, data: JSONObject): String = kirim("PATCH", path, data.toString())

    suspend fun delete(path: String): String = kirim("DELETE", path, null)

    private suspend fun kirim(
        metode: String,
        path: String,
        isi: String?,
        prefer: String = BALAS_DATA
    ): String = withContext(Dispatchers.IO) {
        val permintaan = Request.Builder()
            .url("${BuildConfig.SUPABASE_URL}/rest/v1/$path")
            .header("apikey", BuildConfig.SUPABASE_KEY)
            .header("Content-Type", "application/json")
            .header("Prefer", prefer)
            .method(metode, isi?.toRequestBody(JSON))
            .build()

        kirimDenganCobaUlang(permintaan, bolehUlang = metode in METODE_AMAN)
    }

    private suspend fun kirimDenganCobaUlang(permintaan: Request, bolehUlang: Boolean): String {
        var percobaan = 0
        while (true) {
            try {
                return http.newCall(permintaan).execute().use { respon ->
                    val teks = respon.body?.string().orEmpty()
                    if (!respon.isSuccessful) throw SupabaseException(respon.code, pesanError(teks))
                    teks
                }
            } catch (e: Exception) {
                val gagal = when (e) {
                    is SupabaseException -> e
                    is IOException -> SupabaseException(0, "Tidak bisa terhubung ke server. Periksa koneksi internet.")
                    else -> throw e
                }
                if (!bolehUlang || percobaan >= COBA_ULANG || !bisaDicobaLagi(gagal.kode)) throw gagal
                delay(JEDA_AWAL_MS shl percobaan)
                percobaan++
            }
        }
    }

    /** 0 = koneksi putus, 429 = terlalu banyak permintaan, 5xx = server sedang bermasalah. */
    private fun bisaDicobaLagi(kode: Int): Boolean = kode == 0 || kode == 429 || kode >= 500

    /** Supabase membalas error dalam bentuk {"code": "...", "message": "..."}. */
    private fun pesanError(teks: String): String =
        runCatching { JSONObject(teks).optString("message") }.getOrNull()
            ?.takeIf { it.isNotBlank() } ?: "Terjadi kesalahan pada server"
}

/** Error dari Supabase. kode 409 = data kembar (melanggar aturan unique di database). */
class SupabaseException(val kode: Int, pesan: String) : Exception(pesan) {
    val dataKembar: Boolean get() = kode == 409
}
