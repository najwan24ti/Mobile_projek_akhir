package com.example.najwan_2tif.palmsys.supabase

import com.example.najwan_2tif.palmsys.auth.Pengguna
import org.json.JSONArray
import org.json.JSONObject
import java.security.MessageDigest

/**
 * Service untuk tabel **users**.
 * - daftar() : Register → INSERT ke tabel users
 * - masuk()  : Login    → memanggil fungsi database masuk() (rpc), yang mencocokkan akun + sandi
 *
 * Kata sandi tidak pernah dikirim apa adanya: diubah dulu jadi hash SHA-256.
 */
object UserService {

    suspend fun daftar(nama: String, akun: String, lokasi: String, luasKebun: Double, sandi: String) {
        val data = JSONObject()
            .put("nama", nama)
            .put("akun", akun)
            .put("lokasi", lokasi)
            .put("luas_kebun", luasKebun)
            .put("password_hash", hash(sandi))
        SupabaseClient.post("users", data, SupabaseClient.TANPA_BALASAN)
    }

    /** Kembalikan data pengguna kalau akun & sandi cocok, atau null kalau salah. */
    suspend fun masuk(akun: String, sandi: String): Pengguna? {
        val data = JSONObject().put("p_akun", akun).put("p_hash", hash(sandi))
        val hasil = JSONArray(SupabaseClient.post("rpc/masuk", data))
        val json = hasil.optJSONObject(0) ?: return null
        return Pengguna(
            id = json.getLong("id"),
            nama = json.optString("nama"),
            akun = json.optString("akun"),
            lokasi = json.optString("lokasi"),
            luasKebun = json.optDouble("luas_kebun", 0.0)
        )
    }

    fun hash(sandi: String): String =
        MessageDigest.getInstance("SHA-256").digest(sandi.toByteArray())
            .joinToString("") { "%02x".format(it) }
}
